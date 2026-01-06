package com.example.handicapedfinderapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class FamilySightingDetailActivity : AppCompatActivity() {
    private var currentSightingId: String? = null
    private var reporterContact: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_family_sighting_detail) 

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
                        reporterContact = sighting.reporterContact
                    } else {
                        Toast.makeText(this@FamilySightingDetailActivity, "Sighting not found", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    Toast.makeText(this@FamilySightingDetailActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
        } else {
             Toast.makeText(this, "Error: No Sighting ID", Toast.LENGTH_SHORT).show()
             finish()
        }

        // Actions
        findViewById<Button>(R.id.btnContactReporter).setOnClickListener {
            if (!reporterContact.isNullOrEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL)
                intent.data = Uri.parse("tel:$reporterContact")
                startActivity(intent)
            } else {
                Toast.makeText(this, "Contact number invalid or missing", Toast.LENGTH_SHORT).show()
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
