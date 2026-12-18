package com.example.neatnestviews

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class BookingActivity : AppCompatActivity() {

    private var selectedDate = ""
    private var selectedTime = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        val service = intent.getStringExtra("service") ?: ""

        val tvService = findViewById<TextView>(R.id.tvService)
        val btnDate = findViewById<Button>(R.id.btnDate)
        val btnTime = findViewById<Button>(R.id.btnTime)
        val etAddress = findViewById<EditText>(R.id.etAddress)
        val btnConfirm = findViewById<Button>(R.id.btnConfirm)

        tvService.text = service

        btnDate.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    selectedDate = "$day/${month + 1}/$year"
                    btnDate.text = selectedDate
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        btnTime.setOnClickListener {
            val c = Calendar.getInstance()
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    selectedTime = String.format("%02d:%02d", hour, minute)
                    btnTime.text = selectedTime
                },
                c.get(Calendar.HOUR_OF_DAY),
                c.get(Calendar.MINUTE),
                false
            ).show()
        }

        btnConfirm.setOnClickListener {
            val address = etAddress.text.toString().trim()

            if (selectedDate.isEmpty() || selectedTime.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Select date, time and enter address", Toast.LENGTH_SHORT).show()
            } else {
                val user = FirebaseAuth.getInstance().currentUser
                val booking = hashMapOf(
                    "userId" to user?.uid,
                    "email" to user?.email,
                    "service" to service,
                    "date" to selectedDate,
                    "time" to selectedTime,
                    "address" to address,
                    "status" to "pending"
                )

                FirebaseFirestore.getInstance().collection("bookings")
                    .add(booking)
                    .addOnSuccessListener { docRef ->
                        Toast.makeText(this, "Booking confirmed", Toast.LENGTH_SHORT).show()
                        startActivity(
                            Intent(this, PaymentActivity2::class.java)
                                .putExtra("bookingId", docRef.id)
                                .putExtra("service", service)
                        )
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, it.message ?: "Booking failed", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }
}