package com.example.handicapedfinderapp

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ReportDetailsActivity : AppCompatActivity() {
    
    private var currentReport: SightingReport? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report_details)
        
        val reportId = intent.getStringExtra("REPORT_ID") ?: return
        
        // Load Report from Firebase
        val ref = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("reports").child(reportId)
        ref.addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
             override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                 val report = snapshot.getValue(SightingReport::class.java)
                 if (report != null) {
                     report.id = snapshot.key ?: ""
                     currentReport = report
                     updateUI(report)
                 }
             }
             override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                 android.widget.Toast.makeText(this@ReportDetailsActivity, "Error loading report", android.widget.Toast.LENGTH_SHORT).show()
             }
        })
    }
    
    private fun updateUI(report: SightingReport) {
        val tvName = findViewById<TextView>(R.id.tvName)
        val tvDetails = findViewById<TextView>(R.id.tvDetails)
        val tvLastSeen = findViewById<TextView>(R.id.tvLastSeen)
        val headerImage = findViewById<android.widget.ImageView>(R.id.headerImage)
        headerImage.setImageResource(report.imageResId) // Real apps use Glide/Picasso with URL, but ignoring Storage as per rules

        val tvDescription = findViewById<TextView>(R.id.tvDescription)

        tvName.text = report.name
        tvDetails.text = "Age: ${report.age}  •  Gender: ${report.gender}\nCity: ${report.city}"
        tvLastSeen.text = "Last Seen: ${report.location}"
        tvDescription.text = report.description
        val btnContact = findViewById<android.widget.Button>(R.id.btnContact)
        
        val allowContact = intent.getBooleanExtra("ALLOW_CONTACT", true)
        if (!allowContact) {
            btnContact.visibility = android.view.View.GONE
        }
        
        btnContact.setOnClickListener {
             if (report.contactNumber.isNotEmpty()) {
                 val intent = android.content.Intent(android.content.Intent.ACTION_DIAL)
                 intent.data = android.net.Uri.parse("tel:${report.contactNumber}")
                 startActivity(intent)
             } else {
                 android.widget.Toast.makeText(this, "No contact number available", android.widget.Toast.LENGTH_SHORT).show()
             }
        }
        
        val btnViewPoster = findViewById<android.widget.Button>(R.id.btnViewPoster)
        btnViewPoster.setOnClickListener {
            // Pass ID to Poster Activity
            val posterIntent = android.content.Intent(this, PosterPreviewActivity::class.java)
            posterIntent.putExtra("REPORT_ID", report.id)
            startActivity(posterIntent)
        }
    }
}
