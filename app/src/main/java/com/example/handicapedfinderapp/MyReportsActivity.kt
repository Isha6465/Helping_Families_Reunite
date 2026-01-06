package com.example.handicapedfinderapp

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MyReportsActivity : AppCompatActivity() {
    
    private val myReportsList = mutableListOf<SightingReport>()
    private lateinit var adapter: MissingPersonAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_reports)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val rvMyReports = findViewById<RecyclerView>(R.id.rvMyReports)

        btnBack.setOnClickListener {
            finish()
        }

        rvMyReports.layoutManager = LinearLayoutManager(this)
        adapter = MissingPersonAdapter(myReportsList, isAdmin = false, showStatus = true, allowContact = false)
        rvMyReports.adapter = adapter
        
        loadMyReports()
    }

    private fun loadMyReports() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show()
            return
        }
        
        val ref = FirebaseDatabase.getInstance().getReference("reports")
        val query = ref.orderByChild("userId").equalTo(user.uid)
        
        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                myReportsList.clear()
                for (child in snapshot.children) {
                    val report = child.getValue(SightingReport::class.java)
                    if (report != null) {
                       report.id = child.key ?: ""
                       myReportsList.add(report)
                    }
                }
                myReportsList.reverse()
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                 Toast.makeText(this@MyReportsActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

