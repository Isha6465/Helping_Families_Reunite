package com.example.handicapedfinderapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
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

class PublicDashboardActivity : AppCompatActivity() {
    
    private val missingPersonsList = mutableListOf<SightingReport>()
    private lateinit var adapter: MissingPersonAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_public)

        val btnLogout = findViewById<ImageView>(R.id.btnLogout)
        val btnAddSighting = findViewById<Button>(R.id.btnAddSighting)
        val btnFilter = findViewById<ImageView>(R.id.btnFilter)

        
        val rvMissingPersons = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvMissingPersons)
        rvMissingPersons.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        
        // Init adapter
        adapter = MissingPersonAdapter(missingPersonsList, isAdmin = false, showStatus = false, allowContact = true)
        rvMissingPersons.adapter = adapter

        btnLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        btnAddSighting.setOnClickListener {
            startActivity(Intent(this, AddSightingActivity::class.java))
        }

        btnFilter.setOnClickListener {
            showCityFilterDialog()
        }
        
        // AdMob Integration
        MobileAds.initialize(this) {}
        val adView = findViewById<AdView>(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)
        
        loadApprovedReports()
    }

    override fun onResume() {
        super.onResume()
        // We call loadReports in onCreate, but onResume is safer for updates
        // To avoid double listener, we can just rely on the listener from onCreate if we keep it alive,
        // OR clear and attach here. For simplicity, we attach in onCreate and let it live.
        // But if user adds report and comes back, we want fresh data.
        // ValueEventListener keeps listening, so new data comes automatically!
    }
    
    private fun showCityFilterDialog() {
        val inputEditTextField = android.widget.EditText(this)
        inputEditTextField.hint = "Enter City Name"
        
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Filter by City")
            .setMessage("Enter the city name to search for reports:")
            .setView(inputEditTextField)
            .setPositiveButton("Search") { _, _ ->
                val cityName = inputEditTextField.text.toString().trim()
                if (cityName.isNotEmpty()) {
                    loadApprovedReports(cityName)
                } else {
                    loadApprovedReports(null) // Load all if empty
                }
            }
            .setNegativeButton("Clear Filter") { dialog, _ ->
                loadApprovedReports(null) // Clear filter
                dialog.dismiss()
            }
            .create()
        dialog.show()
    }

    private fun loadApprovedReports(cityFilter: String? = null) {
        val ref = FirebaseDatabase.getInstance().getReference("reports")
        
        // If filter is applied, we want to try and filter, but Firebase RTDB limitation:
        // We can only orderByChild on one key. We need reports that are APPROVED AND match CITY.
        // Complex queries are hard in RTDB. Best safe approach without changing index rules dramatically:
        // Query by STATUS="APPROVED" (which we already do), and filter CLIENT-SIDE for city.
        // OR: Query by City, and filter by Status client-side.
        
        // Let's stick to existing "status" = "APPROVED" query to ensure we only show approved ones,
        // then filter the list in memory. This is safer for existing rules.
        
        val query = ref.orderByChild("status").equalTo("APPROVED")
        
        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                missingPersonsList.clear()
                for (child in snapshot.children) {
                    val report = child.getValue(SightingReport::class.java)
                    if (report != null) {
                        // CLIENT SIDE FILTER
                        if (cityFilter != null) {
                            if (report.city.equals(cityFilter, ignoreCase = true)) {
                                report.id = child.key ?: ""
                                missingPersonsList.add(report)
                            }
                        } else {
                            // No filter, add all approved
                            report.id = child.key ?: ""
                            missingPersonsList.add(report)
                        }
                    }
                }
                missingPersonsList.reverse() // Newest first
                adapter.notifyDataSetChanged()
                
                if (cityFilter != null && missingPersonsList.isEmpty()) {
                    Toast.makeText(this@PublicDashboardActivity, "No reports found for $cityFilter", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@PublicDashboardActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

