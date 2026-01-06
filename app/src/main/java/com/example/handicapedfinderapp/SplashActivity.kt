package com.example.handicapedfinderapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            checkUserSession()
        }, 1500) // Reduced to 1.5s for faster feel
    }

    private fun checkUserSession() {
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (user != null) {
            // User is logged in, fetch role
            val ref = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("users").child(user.uid)
            ref.addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    val role = snapshot.child("role").getValue(String::class.java)
                    
                    if (role == "ADMIN") {
                        startActivity(Intent(this@SplashActivity, AdminDashboardActivity::class.java))
                    } else if (role == "FAMILY") {
                         startActivity(Intent(this@SplashActivity, FamilyDashboardActivity::class.java))
                    } else {
                         // Default to Public or Login if unknown
                         // If public accounts aren't "logged in" usually, maybe go to Login. 
                         // But if they are, go to PublicDashboard. 
                         // Safest fallback is Login if role is weird.
                         startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                    }
                    finish()
                }

                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    // Fail safe to Login
                    startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                    finish()
                }
            })
        } else {
            // No user, go to Login
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
