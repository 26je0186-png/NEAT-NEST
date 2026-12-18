package com.example.neatnestviews

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val bookingIds = mutableListOf<String>()
    private lateinit var adminList: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        adminList = findViewById(R.id.adminList)
        val btnLogout = findViewById<Button>(R.id.btnAdminLogout)

        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        adminList.setOnItemClickListener { _, _, position, _ ->
            val options = arrayOf("confirmed", "completed", "cancelled")
            AlertDialog.Builder(this)
                .setTitle("Update status")
                .setItems(options) { _, which ->
                    db.collection("bookings").document(bookingIds[position])
                        .update("status", options[which])
                        .addOnSuccessListener { loadBookings() }
                }
                .show()
        }

        loadBookings()
    }

    private fun loadBookings() {
        db.collection("bookings").get()
            .addOnSuccessListener { result ->
                bookingIds.clear()
                val items = result.documents.map { doc ->
                    bookingIds.add(doc.id)
                    "${doc.getString("email")}\n" +
                            "${doc.getString("service")}\n" +
                            "${doc.getString("date")}  ${doc.getString("time")}\n" +
                            "${doc.getString("address")}\n" +
                            "Status: ${doc.getString("status")}"
                }
                adminList.adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_list_item_1,
                    items
                )
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message ?: "Could not load", Toast.LENGTH_LONG).show()
            }
    }
}