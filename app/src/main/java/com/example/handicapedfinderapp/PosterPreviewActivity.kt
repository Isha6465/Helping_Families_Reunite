package com.example.handicapedfinderapp

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class PosterPreviewActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_poster_preview)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressed() }
        
        val reportId = intent.getStringExtra("REPORT_ID")
        
        if (reportId.isNullOrEmpty()) {
            android.widget.Toast.makeText(this, "Error: No Report ID passed", android.widget.Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // Fetch Report from Firebase
        val ref = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("reports").child(reportId)
        ref.addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
             override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                 val report = snapshot.getValue(SightingReport::class.java)
                 if (report != null) {
                     setupPosterUI(report)
                 } else {
                     android.widget.Toast.makeText(this@PosterPreviewActivity, "Report not found", android.widget.Toast.LENGTH_SHORT).show()
                 }
             }
             override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                 android.widget.Toast.makeText(this@PosterPreviewActivity, "Error: ${error.message}", android.widget.Toast.LENGTH_SHORT).show()
             }
        })
    }
    
    private fun setupPosterUI(report: SightingReport) {
        val imgPoster = findViewById<ImageView>(R.id.imgPoster)
        val tvName = findViewById<TextView>(R.id.tvPosterName)
        val tvDetails = findViewById<TextView>(R.id.tvPosterDetails)
        val tvGender = findViewById<TextView>(R.id.tvGender)
        val tvDesc = findViewById<TextView>(R.id.tvPosterDesc)

        imgPoster.setImageResource(report.imageResId)
        tvName.text = "MISSING: ${report.name}"
        tvDetails.text = "Age: ${report.age} • Last Seen: ${report.location}\nContact: ${report.contactNumber}"
        
        val tvCity = findViewById<TextView>(R.id.tvPosterCity)
        tvCity.text = "City: ${report.city}"
        tvGender.text = "Gender: ${report.gender}"
        tvDesc.text = report.description
        
        val btnShare = findViewById<Button>(R.id.btnSharePoster)
        btnShare.setOnClickListener {
            try {
                // Capture the CardView containing poster info
                // Structure: ScrollView -> LinearLayout -> InnerLayout -> CardView
                // Used finding by traversal relative to a known view (tvPosterName) 
                val contentCard = findViewById<TextView>(R.id.tvPosterName).parent.parent as android.view.View
                
                val bitmap = getBitmapFromView(contentCard)
                
                // Save Bitmap to Cache
                val imagesFolder = java.io.File(cacheDir, "images")
                imagesFolder.mkdirs()
                val file = java.io.File(imagesFolder, "shared_poster.png")
                
                val stream = java.io.FileOutputStream(file)
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, stream)
                stream.flush()
                stream.close()
                
                // Get URI via FileProvider
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    this,
                    "${applicationContext.packageName}.fileprovider",
                    file
                )
                
                // Share Intent
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND)
                intent.putExtra(android.content.Intent.EXTRA_STREAM, uri)
                intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                intent.type = "image/png"
                startActivity(android.content.Intent.createChooser(intent, "Share Poster via"))
                
            } catch (e: Exception) {
                e.printStackTrace()
                android.widget.Toast.makeText(this, "Error sharing poster: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getBitmapFromView(view: android.view.View): android.graphics.Bitmap {
        val bitmap = android.graphics.Bitmap.createBitmap(
            view.width, 
            view.height, 
            android.graphics.Bitmap.Config.ARGB_8888
        )
        val canvas = android.graphics.Canvas(bitmap)
        val bgDrawable = view.background
        if (bgDrawable != null) {
            bgDrawable.draw(canvas)
        } else {
            canvas.drawColor(android.graphics.Color.WHITE)
        }
        view.draw(canvas)
        return bitmap
    }
}
