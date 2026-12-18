package com.example.neatnestviews

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        if (auth.currentUser != null) {
            openNextScreen()
            return
        }

        setContentView(R.layout.activity_main)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnSignUp = findViewById<Button>(R.id.btnSignUp)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                showMessage("Enter email and password")
            } else {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener { openNextScreen() }
                    .addOnFailureListener { showMessage(it.message ?: "Login failed") }
            }
        }

        btnSignUp.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.length < 6) {
                showMessage("Enter email and 6+ character password")
            } else {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener { openNextScreen() }
                    .addOnFailureListener { showMessage(it.message ?: "Sign up failed") }
            }
        }
    }

    private fun openNextScreen() {
        val email = auth.currentUser?.email
        val target = if (email == "admin@neatnest.com") {
            AdminActivity::class.java
        } else {
            HomeActivity::class.java
        }
        startActivity(Intent(this, target))
        finish()
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}