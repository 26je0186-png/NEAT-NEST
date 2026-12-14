package com.example.neatnestviews

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        try {
            val etEmail = findViewById<android.widget.EditText>(R.id.etEmail)
            val etPassword = findViewById<android.widget.EditText>(R.id.etPassword)
            val btnLogin = findViewById<android.widget.Button>(R.id.btnLogin)

            btnLogin?.setOnClickListener {
                val email = etEmail?.text?.toString()?.trim().orEmpty()
                val password = etPassword?.text?.toString()?.trim().orEmpty()

                if (email.isEmpty() || password.isEmpty()) {
                    android.widget.Toast.makeText(this, "Enter email and password", android.widget.Toast.LENGTH_SHORT).show()
                } else {
                    android.widget.Toast.makeText(this, "Login ready for $email", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            android.widget.Toast.makeText(this, "Error: ${e.localizedMessage}", android.widget.Toast.LENGTH_LONG).show()
        }
    }
}