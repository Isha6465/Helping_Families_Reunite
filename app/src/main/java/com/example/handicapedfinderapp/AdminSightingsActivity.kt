package com.example.handicapedfinderapp

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AdminSightingsActivity : AppCompatActivity() {
    
    private val sightingsList = mutableListOf<Sighting>()
    private lateinit var adapter: SightingsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_sightings)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        val rvSightings = findViewById<RecyclerView>(R.id.rvSightings)
        rvSightings.layoutManager = LinearLayoutManager(this)

        adapter = SightingsAdapter(sightingsList) { sighting ->
            val intent = android.content.Intent(this, SightingDetailActivity::class.java)
            intent.putExtra("SIGHTING_ID", sighting.id)
            startActivity(intent)
        }
        rvSightings.adapter = adapter
        
        loadSightings()
    }
    
    private fun loadSightings() {
        val ref = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("sightings")
        
        ref.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                sightingsList.clear()
                for (child in snapshot.children) {
                    val sighting = child.getValue(Sighting::class.java)
                    if (sighting != null) {
                        // Ensure ID is set from key if missing, though we save it in value too
                        if (sighting.id.isEmpty()) sighting.id = child.key ?: ""
                        sightingsList.add(sighting)
                    }
                }
                sightingsList.reverse() // Newest first
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                android.widget.Toast.makeText(this@AdminSightingsActivity, "Error: ${error.message}", android.widget.Toast.LENGTH_SHORT).show()
            }
        })
    }
}
