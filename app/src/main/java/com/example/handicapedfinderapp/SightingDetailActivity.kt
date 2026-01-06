package com.example.handicapedfinderapp

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SightingDetailActivity : AppCompatActivity() {
    private var currentSightingId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sighting_detail)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        // Get data
        val sightingId = intent.getStringExtra("SIGHTING_ID")
        currentSightingId = sightingId
        
        if (sightingId != null) {
            val ref = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("sightings").child(sightingId)
            
            ref.addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    val sighting = snapshot.getValue(Sighting::class.java)
                    if (sighting != null) {
                        displaySighting(sighting)
                    } else {
                        Toast.makeText(this@SightingDetailActivity, "Sighting not found", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    Toast.makeText(this@SightingDetailActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
        } else {
             Toast.makeText(this, "Error: No Sighting ID", Toast.LENGTH_SHORT).show()
             finish()
        }

        // Actions
        findViewById<Button>(R.id.btnApprove).setOnClickListener {
             if (currentSightingId != null) {
                 com.google.firebase.database.FirebaseDatabase.getInstance().getReference("sightings")
                     .child(currentSightingId!!).child("status").setValue("APPROVED")
                     .addOnSuccessListener {
                         Toast.makeText(this, "Sighting Approved", Toast.LENGTH_SHORT).show()
                         
                         // Send Broadcast Notification
                         val fcm = FcmNotificationsSender(
                             "/topics/families",
                             "New Sighting Alert",
                             "A new approved sighting has been added. Please check if it matches your case."
                         )
                         fcm.sendNotifications()
                         Toast.makeText(this, "Notification Broadcast Sent", Toast.LENGTH_SHORT).show()
                         
                         finish()
                     }
             }
        }

        findViewById<Button>(R.id.btnReject).setOnClickListener {
            if (currentSightingId != null) {
                 com.google.firebase.database.FirebaseDatabase.getInstance().getReference("sightings")
                     .child(currentSightingId!!).child("status").setValue("REJECTED")
                     .addOnSuccessListener {
                         Toast.makeText(this, "Sighting Rejected", Toast.LENGTH_SHORT).show()
                         finish()
                     }
            }
        }
    }
    
    private fun displaySighting(sighting: Sighting) {
        findViewById<TextView>(R.id.tvDetailName).text = "Reporter: ${sighting.reporterName}"
        findViewById<TextView>(R.id.tvDetailLocation).text = "Location: ${sighting.location}"
        findViewById<TextView>(R.id.tvDetailTime).text = "Time: ${sighting.timestamp}"
        findViewById<TextView>(R.id.tvDetailStatus).text = "Status: ${sighting.status}"
        findViewById<TextView>(R.id.tvDetailDescription).text = "Message: ${sighting.message}\nContact: ${sighting.reporterContact}"
    }
}
