package com.example.handicapedfinderapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class FamilyDashboardActivity : AppCompatActivity() {
    
    private val reportList = mutableListOf<SightingReport>()
    private lateinit var adapter: MissingPersonAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_family)

        val btnLogout = findViewById<ImageView>(R.id.btnLogout)
        val cardAddReport = findViewById<View>(R.id.cardAddReport)
        
        val rvMyReports = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvMyReports) // Probably ID is rvMissingPersons in layout, but let's stick to find logic
        rvMyReports.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        
        adapter = MissingPersonAdapter(reportList, isAdmin = false, allowContact = false, showStatus = true)
        rvMyReports.adapter = adapter

        btnLogout.setOnClickListener {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        cardAddReport.setOnClickListener {
            startActivity(Intent(this, AddReportActivity::class.java))
        }

        val cardViewSightings = findViewById<View>(R.id.cardViewSightings)
        cardViewSightings.setOnClickListener {
            startActivity(Intent(this, FamilySightingsActivity::class.java))
        }
        
        // Subscribe to Smart Notification Broadcast
        com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("families")
            .addOnCompleteListener { task ->
                // Subscription successful
            }
            
        // Save FCM Token for specific user targeting
        com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            if (user != null) {
                FirebaseDatabase.getInstance().getReference("users")
                    .child(user.uid).child("fcmToken").setValue(token)
            }
        }
        
        // AdMob Integration
        MobileAds.initialize(this) {}
        val adView = findViewById<AdView>(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)
        
        loadApprovedReports()
    }

    private fun loadApprovedReports() {
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (user == null) return

        val ref = FirebaseDatabase.getInstance().getReference("reports")
        // FIX: user requested filtering by userId, not status
        val query = ref.orderByChild("userId").equalTo(user.uid)
        
        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                reportList.clear()
                for (child in snapshot.children) {
                    val report = child.getValue(SightingReport::class.java)
                    if (report != null) {
                        report.id = child.key ?: ""
                        reportList.add(report)
                    }
                }
                reportList.reverse()
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@FamilyDashboardActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

