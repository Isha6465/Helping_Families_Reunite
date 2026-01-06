package com.example.handicapedfinderapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val btnSignIn = findViewById<Button>(R.id.btnSignIn)
        val btnLoginGuest = findViewById<Button>(R.id.btnLoginGuest)
        val tvSignUp = findViewById<TextView>(R.id.tvSignUp)

        // 1) SIGN IN BUTTON
        btnSignIn.setOnClickListener {
             startActivity(Intent(this, SignInActivity::class.java))
        }
        
        // 2) CONTINUE AS GUEST
        btnLoginGuest.setOnClickListener {
             startActivity(Intent(this, PublicDashboardActivity::class.java))
        }

        // 3) SIGN UP
        tvSignUp.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
