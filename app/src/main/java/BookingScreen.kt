package com.example.neatnest

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

// ---------------- WEEK 3: Booking form with slot check ----------------

// One unique id for "this service, on this date, at this time"
fun slotIdFor(serviceId: String, date: String, time: String): String {
    return (serviceId + "_" + date + "_" + time)
        .replace("/", "-")
        .replace(" ", "")
        .replace(":", "")
}

@Composable
fun BookingScreen(service: ServiceItem, onBack: () -> Unit) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val user = FirebaseAuth.getInstance().currentUser
    val timeSlots = listOf("9:00 AM", "11:00 AM", "1:00 PM", "3:00 PM", "5:00 PM")

    var date by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var bookedSlots by remember { mutableStateOf(setOf<String>()) }

    // Live listener: slots booked by anyone for this service show up at once
    DisposableEffect(service.id) {
        val listener = db.collection("BookedSlots")
            .whereEqualTo("ServiceId", service.id)
            .addSnapshotListener { snapshot, e ->
                if (e == null && snapshot != null) {
                    bookedSlots = snapshot.documents.map { it.id }.toSet()
                }
            }
        onDispose { listener.remove() }
    }

    fun pickDate() {
        val cal = Calendar.getInstance()
        val dialog = DatePickerDialog(
            context,
            { _, y, m, d ->
                date = "%02d/%02d/%04d".format(d, m + 1, y)
                selectedTime = ""
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.minDate = cal.timeInMillis - 1000
        dialog.show()
    }

    fun book() {
        if (date.isEmpty()) {
            message = "Please choose a date"
            return
        }
        if (selectedTime.isEmpty()) {
            message = "Please choose a time slot"
            return
        }
        if (address.trim().length < 10) {
            message = "Enter your full address (at least 10 characters)"
            return
        }
        if (phone.length != 10) {
            message = "Enter a 10-digit phone number"
            return
        }
        if (user == null) {
            message = "Please log in again"
            return
        }

        saving = true
        message = ""
        val slotRef = db.collection("BookedSlots")
            .document(slotIdFor(service.id, date, selectedTime))
        val bookingRef = db.collection("Bookings").document()

        // Transaction: check the slot and save the booking in ONE step,
        // so two users can never book the same slot.
        db.runTransaction { transaction ->
            if (transaction.get(slotRef).exists()) {
                false
            } else {
                transaction.set(
                    slotRef,
                    mapOf(
                        "ServiceId" to service.id,
                        "Date" to date,
                        "Time" to selectedTime,
                        "UserId" to user.uid
                    )
                )
                transaction.set(
                    bookingRef,
                    mapOf(
                        "UserId" to user.uid,
                        "Email" to (user.email ?: ""),
                        "ServiceId" to service.id,
                        "ServiceName" to service.name,
                        "Price" to service.price,
                        "Date" to date,
                        "Time" to selectedTime,
                        "Address" to address.trim(),
                        "Phone" to phone,
                        "Status" to "pending",
                        "CreatedAt" to System.currentTimeMillis()
                    )
                )
                true
            }
        }.addOnSuccessListener { saved ->
            saving = false
            if (saved) {
                Toast.makeText(context, "Booking saved as pending", Toast.LENGTH_LONG).show()
                onBack()
            } else {
                message = "This slot is already booked. Please pick another time."
            }
        }.addOnFailureListener { e ->
            saving = false
            message = e.message ?: "Booking failed. Try again."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text(text = "Book " + service.name, style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "\u20B9${service.price}   " + service.duration,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { pickDate() },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (date.isEmpty()) "Choose date" else "Date: " + date) }
        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Choose time slot", style = MaterialTheme.typography.titleMedium)
        if (date.isEmpty()) {
            Text(
                text = "Choose a date first to see free slots",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow {
            items(timeSlots) { time ->
                val booked = date.isNotEmpty() &&
                    bookedSlots.contains(slotIdFor(service.id, date, time))
                CategoryChip(
                    label = if (booked) time + " (booked)" else time,
                    selected = time == selectedTime,
                    onClick = {
                        if (date.isEmpty()) {
                            message = "Please choose a date first"
                        } else if (booked) {
                            message = "That slot is already booked"
                        } else {
                            selectedTime = time
                            message = ""
                        }
                    }
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Full home address") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { text ->
                if (text.length < 11 && text.all { ch -> ch.isDigit() }) phone = text
            },
            label = { Text("Phone number (10 digits)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { book() },
            enabled = !saving,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (saving) "Booking..." else "Confirm booking") }

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = message, color = MaterialTheme.colorScheme.error)
        }
    }
}
