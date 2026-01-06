package com.example.handicapedfinderapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class AdminReportsActivity : AppCompatActivity() {
    
    private lateinit var adapter: MissingPersonAdapter
    private val reportsList = mutableListOf<SightingReport>()
    private val validReportsList = mutableListOf<SightingReport>() // Filtered list

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_reports)

        val rvAdminReports = findViewById<RecyclerView>(R.id.rvAdminReports) 
        rvAdminReports.layoutManager = LinearLayoutManager(this)
        
        // Initialize Adapter with empty list first
        adapter = MissingPersonAdapter(validReportsList, isAdmin = true, showStatus = true, allowContact = true) { report, action ->
            val ref = FirebaseDatabase.getInstance().getReference("reports").child(report.id)
            
            if (action == "APPROVE") {
                ref.child("status").setValue("APPROVED")
                   .addOnSuccessListener { Toast.makeText(this, "Report Approved", Toast.LENGTH_SHORT).show() }
                   .addOnFailureListener { Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show() }
            } else if (action == "REJECT") {
                ref.child("status").setValue("REJECTED")
                   .addOnSuccessListener { Toast.makeText(this, "Report Rejected", Toast.LENGTH_SHORT).show() }
            }
        }
        rvAdminReports.adapter = adapter
        
        loadReports()
    }

    private fun loadReports() {
        val ref = FirebaseDatabase.getInstance().getReference("reports")
        
        // Fetch ALL reports ordered by status (or just fetch all)
        // We need to show PENDING and APPROVED
        val query = ref.orderByChild("status")
        
        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                validReportsList.clear()
                
                for (child in snapshot.children) {
                    val report = child.getValue(SightingReport::class.java)
                    if (report != null) {
                        // Ensure Key
                        report.id = child.key ?: "" 
                        
                        // Show PENDING and APPROVED. Hide REJECTED (unless Admin wants to see history? User didn't specify, but safer to match previous clean view)
                        if (report.status != "REJECTED") {
                             validReportsList.add(report)
                        }
                    }
                }
                
                // Show newest first (optional, but good UX)
                validReportsList.reverse()
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@AdminReportsActivity, "Failed to load reports: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

