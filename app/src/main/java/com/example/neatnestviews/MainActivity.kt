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

    private val adminEmail = "26je0186@iitism.ac.in"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        // Check logged-in user
        val currentUser = auth.currentUser

        if (currentUser != null) {
            openNextScreen()
            return
        }

        setContentView(R.layout.activity_main)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnSignUp = findViewById<Button>(R.id.btnSignUp)

        // LOGIN
        btnLogin.setOnClickListener {

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                showMessage("Enter email and password")
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    openNextScreen()
                }
                .addOnFailureListener { error ->
                    showMessage(
                        error.message ?: "Login failed"
                    )
                }
        }

        // SIGN UP
        btnSignUp.setOnClickListener {

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.length < 6) {
                showMessage("Enter email and 6+ character password")
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    openNextScreen()
                }
                .addOnFailureListener { error ->
                    showMessage(
                        error.message ?: "Sign up failed"
                    )
                }
        }
    }

    // OPEN ADMIN OR USER HOME
    private fun openNextScreen() {

        val email = auth.currentUser?.email?.trim()

        if (email.equals(adminEmail, ignoreCase = true)) {

            startActivity(
                Intent(this, AdminActivity::class.java)
            )

        } else {

            startActivity(
                Intent(this, HomeActivity::class.java)
            )
        }

        finish()
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}