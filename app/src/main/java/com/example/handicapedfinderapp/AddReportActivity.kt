package com.example.handicapedfinderapp

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AddReportActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_report)
        
        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etAge = findViewById<TextInputEditText>(R.id.etAge)
        val etLocation = findViewById<TextInputEditText>(R.id.etLocation)
        val etDesc = findViewById<TextInputEditText>(R.id.etDesc)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)
        val btnBack = findViewById<android.view.View>(R.id.btnBack)
        
        btnBack.setOnClickListener { finish() }
        
        val btnPickTime = findViewById<Button>(R.id.btnPickTime)
        var selectedTime = ""
        
        btnPickTime.setOnClickListener {
            val calendar = java.util.Calendar.getInstance()
            val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
            val minute = calendar.get(java.util.Calendar.MINUTE)
            
            val timePickerDialog = android.app.TimePickerDialog(this, { _, selectedHour, selectedMinute ->
                selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute)
                btnPickTime.text = "Selected Time: $selectedTime"
            }, hour, minute, false)
            
            timePickerDialog.show()
        }
        
        val cardUploadPhoto = findViewById<androidx.cardview.widget.CardView>(R.id.cardUploadPhoto)
        val spinnerRelation = findViewById<android.widget.Spinner>(R.id.spinnerRelation)
        val relations = arrayOf("Father", "Mother", "Brother", "Sister", "Guardian", "Other")
        val adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, relations)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRelation.adapter = adapter
        

        
        val spinnerGender = findViewById<android.widget.Spinner>(R.id.spinnerGender)
        val genderTypes = arrayOf("Male", "Female", "Other")
        val genderAdapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, genderTypes)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGender.adapter = genderAdapter
        
        cardUploadPhoto.setOnClickListener {
             Toast.makeText(this, "Dummy image selected", Toast.LENGTH_SHORT).show()
        }
        
        btnSubmit.setOnClickListener {
            val name = etName.text.toString().trim()
            val ageStr = etAge.text.toString().trim()
            val location = etLocation.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            val selectedRelation = spinnerRelation.selectedItem.toString()

            val selectedGender = spinnerGender.selectedItem.toString()
            val contact = findViewById<TextInputEditText>(R.id.etContact).text.toString().trim()
            val city = findViewById<TextInputEditText>(R.id.etCity).text.toString().trim()

            if (name.isEmpty() || ageStr.isEmpty() || location.isEmpty() || contact.isEmpty() || city.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (contact.length != 11 || !contact.all { it.isDigit() }) {
                Toast.makeText(this, "Enter valid 11-digit number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val finalLocation = if (selectedTime.isNotEmpty()) "$location at $selectedTime" else location
            
            // Randomly pick a dummy image since Storage is disabled
            val dummyImages = listOf(R.drawable.dummy1, R.drawable.dummy2, R.drawable.dummy3)
            val randomImage = dummyImages.random()
            
            // Authentication check
            val user = FirebaseAuth.getInstance().currentUser
            if (user == null) {
                Toast.makeText(this, "You must be logged in!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            btnSubmit.isEnabled = false
            Toast.makeText(this, "Submitting Report...", Toast.LENGTH_SHORT).show()

            // Firebase RTDB Push
            val reportsRef = FirebaseDatabase.getInstance().getReference("reports")
            val reportId = reportsRef.push().key ?: return@setOnClickListener
            
            val reportMap = hashMapOf(
                "reportId" to reportId,
                "userId" to user.uid,
                "name" to name,
                "age" to (ageStr.toIntOrNull() ?: 0),
                "location" to finalLocation,
                "description" to desc,
                "relation" to selectedRelation,
                "gender" to selectedGender,
                "contactNumber" to contact,
                "imageResId" to randomImage, // Saving INT ID for local drawable
                "status" to "PENDING",
                "city" to city,
                "timestamp" to System.currentTimeMillis()
            )
            
            reportsRef.child(reportId).setValue(reportMap)
                .addOnSuccessListener {
                    Toast.makeText(this, "Report Submitted for Approval!", Toast.LENGTH_LONG).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Submission Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    btnSubmit.isEnabled = true
                }
        }
    }
}

