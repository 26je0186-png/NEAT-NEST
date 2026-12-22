package com.example.neatnestviews

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class BookingActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    private val slotIds = mutableListOf<String>()
    private val slotDetails = mutableListOf<String>()

    private lateinit var spinnerSlots: Spinner
    private lateinit var btnConfirm: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        val service = intent.getStringExtra("service") ?: ""

        val tvService = findViewById<TextView>(R.id.tvService)
        spinnerSlots = findViewById(R.id.spinnerSlots)
        val etAddress = findViewById<EditText>(R.id.etAddress)
        btnConfirm = findViewById(R.id.btnConfirm)

        tvService.text = service

        loadAvailableSlots()

        btnConfirm.setOnClickListener {
            val address = etAddress.text.toString().trim()

            if (slotIds.isEmpty()) {
                Toast.makeText(this, "No available slots", Toast.LENGTH_SHORT).show()
            } else if (address.isEmpty()) {
                etAddress.error = "Enter address"
            } else {
                bookSelectedSlot(service, address)
            }
        }
    }

    private fun loadAvailableSlots() {
        db.collection("slots")
            .whereEqualTo("status", "available")
            .get()
            .addOnSuccessListener { result ->

                slotIds.clear()
                slotDetails.clear()

                for (doc in result.documents) {
                    val date = doc.getString("date") ?: ""
                    val time = doc.getString("time") ?: ""

                    slotIds.add(doc.id)
                    slotDetails.add("$date  |  $time")
                }

                val adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_spinner_item,
                    slotDetails
                )

                adapter.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item
                )

                spinnerSlots.adapter = adapter

                if (slotIds.isEmpty()) {
                    Toast.makeText(
                        this,
                        "No available slots. Please try later.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
            }
    }

    private fun bookSelectedSlot(service: String, address: String) {

        val user = FirebaseAuth.getInstance().currentUser

        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
            return
        }

        val position = spinnerSlots.selectedItemPosition

        if (position < 0 || position >= slotIds.size) {
            Toast.makeText(this, "Please select a slot", Toast.LENGTH_SHORT).show()
            return
        }

        val slotId = slotIds[position]
        val bookingRef = db.collection("bookings").document()
        val slotRef = db.collection("slots").document(slotId)

        btnConfirm.isEnabled = false

        db.runTransaction { transaction ->

            val slotSnapshot = transaction.get(slotRef)

            if (slotSnapshot.getString("status") != "available") {
                throw Exception("This slot is no longer available")
            }

            val date = slotSnapshot.getString("date") ?: ""
            val time = slotSnapshot.getString("time") ?: ""

            val booking = hashMapOf(
                "userId" to user.uid,
                "email" to user.email,
                "service" to service,
                "date" to date,
                "time" to time,
                "address" to address,
                "status" to "pending",
                "slotId" to slotId
            )

            transaction.set(bookingRef, booking)

            transaction.update(
                slotRef,
                mapOf(
                    "status" to "booked",
                    "bookingId" to bookingRef.id
                )
            )

            null
        }
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Booking confirmed",
                    Toast.LENGTH_SHORT
                ).show()

                startActivity(
                    Intent(this, PaymentActivity2::class.java)
                        .putExtra("bookingId", bookingRef.id)
                        .putExtra("service", service)
                )

                finish()
            }
            .addOnFailureListener {
                btnConfirm.isEnabled = true
                Toast.makeText(
                    this,
                    it.message ?: "Booking failed",
                    Toast.LENGTH_LONG
                ).show()
                loadAvailableSlots()
            }
    }
}