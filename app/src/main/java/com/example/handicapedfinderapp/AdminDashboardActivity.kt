package com.example.handicapedfinderapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

class AdminDashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_admin)

        val btnAdminLogout = findViewById<ImageView>(R.id.btnAdminLogout)
        val btnAdminViewReports = findViewById<Button>(R.id.btnAdminViewReports)
        val tvTotalCases = findViewById<android.widget.TextView>(R.id.tvTotalCases)
        val tvFoundCases = findViewById<android.widget.TextView>(R.id.tvFoundCases)
        
        btnAdminLogout.setOnClickListener {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish() 
        }

        btnAdminViewReports.setOnClickListener {
            startActivity(Intent(this, AdminReportsActivity::class.java))
        }

        val btnViewSightings = findViewById<Button>(R.id.btnViewSightings)
        btnViewSightings.setOnClickListener {
            startActivity(Intent(this, AdminSightingsActivity::class.java))
        }
        
        // Fetch Counts
        val database = com.google.firebase.database.FirebaseDatabase.getInstance()
        
        // Approved Cases (Reports where status == "APPROVED")
        database.getReference("reports").addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                var approvedCount = 0
                for (child in snapshot.children) {
                    val status = child.child("status").getValue(String::class.java)
                    if (status == "APPROVED") {
                        approvedCount++
                    }
                }
                tvTotalCases.text = approvedCount.toString()
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })
        
        // Approved Sightings (Sightings where status == "APPROVED")
        database.getReference("sightings").addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                var approvedCount = 0
                for (child in snapshot.children) {
                    val status = child.child("status").getValue(String::class.java)
                    if (status == "APPROVED") {
                        approvedCount++
                    }
                }
                tvFoundCases.text = approvedCount.toString()
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })

        // AdMob Integration
        MobileAds.initialize(this) {}
        val adView = findViewById<AdView>(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)
    }
}
