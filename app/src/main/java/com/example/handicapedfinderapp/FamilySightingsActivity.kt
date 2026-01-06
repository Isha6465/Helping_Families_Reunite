package com.example.handicapedfinderapp

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class FamilySightingsActivity : AppCompatActivity() {
    
    private val sightingsList = mutableListOf<Sighting>()
    private lateinit var adapter: SightingsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_sightings) // Reusing layout as it has RV and Back button

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }
        
        // Optional: Change title if possible, or just accept "Sightings"
        // val tvTitle = findViewById<TextView>(R.id.tvTitle)
        // tvTitle.text = "Approved Sightings"

        val rvSightings = findViewById<RecyclerView>(R.id.rvSightings)
        rvSightings.layoutManager = LinearLayoutManager(this)

        adapter = SightingsAdapter(sightingsList) { sighting ->
            val intent = android.content.Intent(this, FamilySightingDetailActivity::class.java)
            intent.putExtra("SIGHTING_ID", sighting.id)
            startActivity(intent)
        }
        rvSightings.adapter = adapter
        
        loadApprovedSightings()
    }
    
    private fun loadApprovedSightings() {
        val ref = FirebaseDatabase.getInstance().getReference("sightings")
        // We can query by child "status" equalTo "APPROVED"
        val query = ref.orderByChild("status").equalTo("APPROVED")
        
        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                sightingsList.clear()
                for (child in snapshot.children) {
                    val sighting = child.getValue(Sighting::class.java)
                    if (sighting != null) {
                        if (sighting.id.isEmpty()) sighting.id = child.key ?: ""
                        sightingsList.add(sighting)
                    }
                }
                sightingsList.reverse() 
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                android.widget.Toast.makeText(this@FamilySightingsActivity, "Error: ${error.message}", android.widget.Toast.LENGTH_SHORT).show()
            }
        })
    }
}
