package com.example.neatnestviews

import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class PaymentActivity2 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment2)

        val bookingId = intent.getStringExtra("bookingId") ?: ""
        val service = intent.getStringExtra("service") ?: ""

        val tvPayService = findViewById<TextView>(R.id.tvPayService)
        val rbUpi = findViewById<RadioButton>(R.id.rbUpi)
        val btnPay = findViewById<Button>(R.id.btnPay)

        tvPayService.text = service

        btnPay.setOnClickListener {
            val method = if (rbUpi.isChecked) "UPI" else "Cash"

            FirebaseFirestore.getInstance().collection("bookings")
                .document(bookingId)
                .update(mapOf("status" to "paid", "paymentMethod" to method))
                .addOnSuccessListener {
                    Toast.makeText(this, "Payment successful", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, it.message ?: "Payment failed", Toast.LENGTH_LONG).show()
                }
        }
    }
}