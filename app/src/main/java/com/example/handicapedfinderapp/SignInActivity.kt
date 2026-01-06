package com.example.handicapedfinderapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SignInActivity : AppCompatActivity() {
    
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)
        
        auth = FirebaseAuth.getInstance()
        
        // This is passed from LoginActivity buttons, but we should prioritize the DB role
        val expectedRole = intent.getStringExtra("ROLE") ?: "PUBLIC"
        
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnSignInAction)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)

        tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
        
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            
            // Input Validation
            if (email.isEmpty()) {
                etEmail.error = "Email required"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                etPassword.error = "Password required"
                return@setOnClickListener
            }

            Toast.makeText(this, "Logging in...", Toast.LENGTH_SHORT).show()
            btnLogin.isEnabled = false

            // Firebase Authentication
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        val uid = user?.uid
                        
                        // Special Admin Setup (First Time Fix)
                        if (email == "admin@gmail.com" && uid != null) {
                            checkAndCreateAdmin(uid)
                        } else if (uid != null) {
                            checkRoleAndRedirect(uid)
                        } else {
                             // Should not happen
                             btnLogin.isEnabled = true
                        }
                    } else {
                        Toast.makeText(this, "Login Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                        btnLogin.isEnabled = true
                    }
                }
        }
    }

    private fun checkAndCreateAdmin(uid: String) {
        val dbRef = FirebaseDatabase.getInstance().getReference("users").child(uid)
        dbRef.get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                // Admin exists, just check role
                checkRoleAndRedirect(uid)
            } else {
                // First time Admin login, create profile
                val adminMap = hashMapOf(
                    "name" to "Admin User",
                    "email" to "admin@gmail.com",
                    "role" to "ADMIN",
                    "status" to "ACTIVE"
                )
                dbRef.setValue(adminMap).addOnSuccessListener {
                    Toast.makeText(this, "Admin Profile Created", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, AdminDashboardActivity::class.java))
                    finish() // Close login
                }
            }
        }.addOnFailureListener {
            Toast.makeText(this, "DB Error: ${it.message}", Toast.LENGTH_SHORT).show()
            findViewById<Button>(R.id.btnSignInAction).isEnabled = true
        }
    }

    private fun checkRoleAndRedirect(uid: String) {
        val dbRef = FirebaseDatabase.getInstance().getReference("users").child(uid)
        dbRef.get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                val role = snapshot.child("role").getValue(String::class.java) ?: "PUBLIC"
                val status = snapshot.child("status").getValue(String::class.java) ?: "ACTIVE"
                
                if (status == "Banned" || status == "Inactive") {
                     Toast.makeText(this, "Account is $status. Contact Admin.", Toast.LENGTH_LONG).show()
                     FirebaseAuth.getInstance().signOut()
                     findViewById<Button>(R.id.btnSignInAction).isEnabled = true
                     return@addOnSuccessListener
                }

                val targetActivity = when (role) {
                    "ADMIN" -> AdminDashboardActivity::class.java
                    "FAMILY" -> FamilyDashboardActivity::class.java
                    else -> PublicDashboardActivity::class.java
                }
                
                Toast.makeText(this, "Welcome, $role!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, targetActivity)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "User profile not found in database.", Toast.LENGTH_SHORT).show()
                findViewById<Button>(R.id.btnSignInAction).isEnabled = true
            }
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Failed to fetch role: ${e.message}", Toast.LENGTH_SHORT).show()
            findViewById<Button>(R.id.btnSignInAction).isEnabled = true
        }
    }
}

