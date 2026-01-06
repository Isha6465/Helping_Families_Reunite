package com.example.handicapedfinderapp

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar

class AddSightingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_sighting)

        val btnSubmitSighting = findViewById<Button>(R.id.btnSubmitSighting)
        
        val etLocation = findViewById<TextInputEditText>(R.id.etSightingLocation)
        val etTime = findViewById<TextInputEditText>(R.id.etTime)
        val etNotes = findViewById<TextInputEditText>(R.id.etNotes)
        val btnBack = findViewById<android.widget.ImageView>(R.id.btnBack)

        // Date & Time Picker Logic
        etTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val timeCalendar = Calendar.getInstance()
                val hour = timeCalendar.get(Calendar.HOUR_OF_DAY)
                val minute = timeCalendar.get(Calendar.MINUTE)

                TimePickerDialog(this, { _, selectedHour, selectedMinute ->
                    val dateString = "$selectedDay/${selectedMonth + 1}/$selectedYear $selectedHour:$selectedMinute"
                    etTime.setText(dateString)
                }, hour, minute, false).show()

            }, year, month, day).show()
        }

        btnBack.setOnClickListener {
            finish()
        }
        
        val etName = findViewById<TextInputEditText>(R.id.etReporterName)
        val etContact = findViewById<TextInputEditText>(R.id.etReporterContact)

        btnSubmitSighting.setOnClickListener {
            val name = etName.text.toString().trim()
            val contact = etContact.text.toString().trim()
            val location = etLocation.text.toString().trim()
            val time = etTime.text.toString().trim()
            val notes = etNotes.text.toString().trim()
            
            var isValid = true
            
            if (name.isEmpty()) {
                etName.error = "Name is required"
                isValid = false
            }
            if (contact.isEmpty()) {
                etContact.error = "Contact is required"
                isValid = false
            } else if (contact.length != 11 || !contact.all { it.isDigit() }) {
                etContact.error = "Enter valid 11-digit Pakistan mobile number"
                isValid = false
            }
            if (location.isEmpty()) {
                etLocation.error = "Location is required"
                isValid = false
            }
            
            if (time.isEmpty()) {
                etTime.error = "Time is required"
                isValid = false
            }
            
            if (!isValid) return@setOnClickListener
            
            Toast.makeText(this, "Submitting Sighting...", Toast.LENGTH_SHORT).show()
            btnSubmitSighting.isEnabled = false
            
            val ref = FirebaseDatabase.getInstance().getReference("sightings")
            val sightingId = ref.push().key ?: return@setOnClickListener
            
            // Save Sighting to Firebase
            val sightingMap = hashMapOf(
                "sightingId" to sightingId,
                "reporterName" to name,
                "reporterContact" to contact,
                "location" to location,
                "timestamp" to time,
                "message" to notes,
                "status" to "PENDING"
            )
            
            ref.child(sightingId).setValue(sightingMap)
                .addOnSuccessListener {
                    Toast.makeText(this, "Sighting Reported! Thank you.", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    btnSubmitSighting.isEnabled = true
                }
        }
    }
}

