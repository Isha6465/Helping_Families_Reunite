package com.example.handicapedfinderapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()

        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val cbTerms = findViewById<android.widget.CheckBox>(R.id.cbTerms)
        
        // Initial state: Disabled
        btnRegister.isEnabled = false

        // Checkbox listener
        cbTerms.setOnCheckedChangeListener { _, isChecked ->
            btnRegister.isEnabled = isChecked
        }

        // Spannable Text for Links
        val fullText = "I agree to Terms and Conditions and Privacy Policy"
        val spannableString = android.text.SpannableString(fullText)

        val termsClick = object : android.text.style.ClickableSpan() {
            override fun onClick(widget: android.view.View) {
                startActivity(Intent(this@RegisterActivity, TermsConditionsActivity::class.java))
            }
            override fun updateDrawState(ds: android.text.TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = true
                ds.color = resources.getColor(R.color.primary, theme)
                ds.isFakeBoldText = true
            }
        }

        val privacyClick = object : android.text.style.ClickableSpan() {
            override fun onClick(widget: android.view.View) {
                startActivity(Intent(this@RegisterActivity, PrivacyPolicyActivity::class.java))
            }
            override fun updateDrawState(ds: android.text.TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = true
                ds.color = resources.getColor(R.color.primary, theme)
                ds.isFakeBoldText = true
            }
        }

        // Apply spans
        // "Terms and Conditions" starts at 11, length 20 -> end 31
        spannableString.setSpan(termsClick, 11, 31, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        
        // "Privacy Policy" starts at 36, length 14 -> end 50
        spannableString.setSpan(privacyClick, 36, 50, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        cbTerms.text = spannableString
        cbTerms.movementMethod = android.text.method.LinkMovementMethod.getInstance()
        
        val etFullName = findViewById<TextInputEditText>(R.id.etFullName)
        val etPhone = findViewById<TextInputEditText>(R.id.etPhone)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)

        btnRegister.setOnClickListener {
            val name = etFullName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            var isValid = true

            if (name.isEmpty()) {
                etFullName.error = "Name is required"
                isValid = false
            }

            if (phone.isEmpty()) {
                etPhone.error = "Phone is required"
                isValid = false
            }

            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Invalid Email Address"
                isValid = false
            }

            if (password.length < 6) {
                etPassword.error = "Password must be at least 6 chars"
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            // Show loading state (simple toast for now as per minimal UI rules)
            Toast.makeText(this, "Creating Account...", Toast.LENGTH_SHORT).show()
            btnRegister.isEnabled = false // Prevent double click

            // 1. Create User in Firebase Auth
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        // Sign in success, update UI with the signed-in user's information
                        val user = auth.currentUser
                        val uid = user?.uid

                        if (uid != null) {
                            // 2. Save User Data to Realtime Database
                            val userMap = hashMapOf(
                                "name" to name,
                                "email" to email,
                                "contactNumber" to phone, // Saved for reports
                                "role" to "FAMILY", // Default role
                                "status" to "ACTIVE"
                            )

                            val database = FirebaseDatabase.getInstance()
                            val myRef = database.getReference("users").child(uid)

                            myRef.setValue(userMap)
                                .addOnSuccessListener {
                                    Toast.makeText(this, "Registered Successfully!", Toast.LENGTH_SHORT).show()
                                    
                                    // Redirect to Login (Landing) or Auto-login
                                    // User asked to go to LoginActivity to then login with role
                                    val intent = Intent(this, LoginActivity::class.java)
                                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(intent)
                                    finish()
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(this, "Failed to save profile: ${e.message}", Toast.LENGTH_SHORT).show()
                                    btnRegister.isEnabled = true
                                }
                        }
                    } else {
                        // If sign in fails, display a message to the user.
                        Toast.makeText(baseContext, "Registration Failed: ${task.exception?.message}",
                            Toast.LENGTH_SHORT).show()
                        btnRegister.isEnabled = true
                    }
                }
        }

        btnLogin.setOnClickListener {
            finish() // Go back to login
        }
    }
}

