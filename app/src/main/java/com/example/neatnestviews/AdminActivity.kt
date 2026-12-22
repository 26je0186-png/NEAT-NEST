package com.example.neatnestviews

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import java.util.Locale

class AdminActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    private val allBookingIds = mutableListOf<String>()
    private val displayedBookingIds = mutableListOf<String>()
    private val allBookingItems = mutableListOf<String>()
    private val allBookingStatuses = mutableListOf<String>()
    private val slotIds = mutableListOf<String>()

    private lateinit var adminList: ListView
    private lateinit var slotsList: ListView
    private lateinit var spinnerBookingFilter: Spinner
    private lateinit var tvBookingCounts: TextView
    private lateinit var tvSlotsCount: TextView

    private val filters = listOf(
        "All", "pending", "paid",
        "confirmed", "completed", "cancelled"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        adminList = findViewById(R.id.adminList)
        slotsList = findViewById(R.id.slotsList)
        spinnerBookingFilter = findViewById(R.id.spinnerBookingFilter)
        tvBookingCounts = findViewById(R.id.tvBookingCounts)
        tvSlotsCount = findViewById(R.id.tvSlotsCount)

        findViewById<Button>(R.id.btnAdminLogout).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnAddSlot).setOnClickListener {
            openDatePicker()
        }

        val filterAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            filters
        )
        filterAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        spinnerBookingFilter.adapter = filterAdapter

        spinnerBookingFilter.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {}

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    showFilteredBookings()
                }
            }

        adminList.setOnItemClickListener { _, _, position, _ ->
            val bookingId = displayedBookingIds[position]

            val options = arrayOf("confirmed", "completed", "cancelled")

            AlertDialog.Builder(this)
                .setTitle("Update booking status")
                .setItems(options) { _, which ->
                    db.collection("bookings")
                        .document(bookingId)
                        .update("status", options[which])
                        .addOnSuccessListener {
                            Toast.makeText(
                                this, "Status updated",
                                Toast.LENGTH_SHORT
                            ).show()
                            loadBookings()
                        }
                        .addOnFailureListener {
                            Toast.makeText(
                                this, it.message,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
                .show()
        }

        slotsList.setOnItemClickListener { _, _, position, _ ->
            val slotId = slotIds[position]

            AlertDialog.Builder(this)
                .setTitle("Delete Slot")
                .setMessage("Do you want to delete this available slot?")
                .setPositiveButton("Delete") { _, _ ->
                    deleteSlot(slotId)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        loadBookings()
        loadSlots()
    }

    private fun openDatePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->
                val date = String.format(
                    Locale.getDefault(),
                    "%04d-%02d-%02d",
                    year, month + 1, day
                )
                openTimePicker(date)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun openTimePicker(date: String) {
        val calendar = Calendar.getInstance()

        TimePickerDialog(
            this,
            { _, hour, minute ->
                val time = String.format(
                    Locale.getDefault(), "%02d:%02d",
                    hour, minute
                )
                saveSlot(date, time)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun saveSlot(date: String, time: String) {

        val selectedDateTime = "$date $time"
        val now = Calendar.getInstance()
        val selected = Calendar.getInstance()

        try {
            val parts = date.split("-")
            val timeParts = time.split(":")

            selected.set(
                parts[0].toInt(),
                parts[1].toInt() - 1,
                parts[2].toInt(),
                timeParts[0].toInt(),
                timeParts[1].toInt(),
                0
            )
        } catch (e: Exception) {
            Toast.makeText(this, "Invalid date or time", Toast.LENGTH_SHORT).show()
            return
        }

        if (selected.timeInMillis <= now.timeInMillis) {
            Toast.makeText(
                this,
                "Please select a future date and time",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        db.collection("slots")
            .whereEqualTo("date", date)
            .whereEqualTo("time", time)
            .get()
            .addOnSuccessListener { result ->

                if (!result.isEmpty) {
                    Toast.makeText(
                        this,
                        "This slot already exists!",
                        Toast.LENGTH_LONG
                    ).show()
                    return@addOnSuccessListener
                }

                val slot = hashMapOf(
                    "date" to date,
                    "time" to time,
                    "status" to "available"
                )

                db.collection("slots")
                    .add(slot)
                    .addOnSuccessListener {
                        Toast.makeText(
                            this,
                            "Slot added successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadSlots()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
            }
    }

    private fun loadSlots() {
        db.collection("slots")
            .whereEqualTo("status", "available")
            .get()
            .addOnSuccessListener { result ->

                slotIds.clear()

                val items = result.documents.map { doc ->
                    slotIds.add(doc.id)
                    "${doc.getString("date")} | ${doc.getString("time")}"
                }

                tvSlotsCount.text = "Available Slots (${items.size})"

                slotsList.adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_list_item_1,
                    items
                )
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
            }
    }

    private fun deleteSlot(slotId: String) {
        db.collection("slots")
            .document(slotId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(
                    this, "Slot deleted successfully",
                    Toast.LENGTH_SHORT
                ).show()
                loadSlots()
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
            }
    }

    private fun loadBookings() {
        db.collection("bookings")
            .get()
            .addOnSuccessListener { result ->

                allBookingIds.clear()
                allBookingItems.clear()
                allBookingStatuses.clear()

                var pending = 0
                var paid = 0
                var confirmed = 0
                var completed = 0
                var cancelled = 0

                for (doc in result.documents) {
                    val status = doc.getString("status") ?: "unknown"

                    when (status) {
                        "pending" -> pending++
                        "paid" -> paid++
                        "confirmed" -> confirmed++
                        "completed" -> completed++
                        "cancelled" -> cancelled++
                    }

                    val item =
                        "${doc.getString("email")}\n" +
                                "${doc.getString("service")}\n" +
                                "${doc.getString("date")} ${doc.getString("time")}\n" +
                                "${doc.getString("address")}\n" +
                                "Status: $status"

                    allBookingIds.add(doc.id)
                    allBookingItems.add(item)
                    allBookingStatuses.add(status)
                }

                tvBookingCounts.text =
                    "Total: ${result.size()} | Pending: $pending | Paid: $paid\n" +
                            "Confirmed: $confirmed | Completed: $completed | Cancelled: $cancelled"

                showFilteredBookings()
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
            }
    }

    private fun showFilteredBookings() {
        val selected =
            spinnerBookingFilter.selectedItem?.toString() ?: "All"

        val filteredItems = mutableListOf<String>()
        displayedBookingIds.clear()

        for (i in allBookingItems.indices) {
            if (selected == "All" || allBookingStatuses[i] == selected) {
                filteredItems.add(allBookingItems[i])
                displayedBookingIds.add(allBookingIds[i])
            }
        }

        adminList.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            filteredItems
        )
    }
}