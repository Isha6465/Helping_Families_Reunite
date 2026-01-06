package com.example.handicapedfinderapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val btnReset = findViewById<Button>(R.id.btnReset)
        val btnBack = findViewById<Button>(R.id.btnBack)
        val etEmail = findViewById<EditText>(R.id.etEmail)

        btnReset.setOnClickListener {
             val email = etEmail.text.toString().trim()
             
             if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                 etEmail.error = "Enter valid email"
                 return@setOnClickListener
             }

             // Firebase Password Reset
             Toast.makeText(this, "Sending email...", Toast.LENGTH_SHORT).show()
             btnReset.isEnabled = false
             
             FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                 .addOnCompleteListener { task ->
                     if (task.isSuccessful) {
                         Toast.makeText(this, "Password reset link sent to your email.", Toast.LENGTH_LONG).show()
                         finish()
                     } else {
                         Toast.makeText(this, "Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                         btnReset.isEnabled = true
                     }
                 }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}

