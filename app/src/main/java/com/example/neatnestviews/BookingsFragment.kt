package com.example.neatnestviews

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class BookingsFragment : Fragment(R.layout.fragment_bookings) {

    private val db = FirebaseFirestore.getInstance()

    private val ids = mutableListOf<String>()
    private val statuses = mutableListOf<String>()
    private val slotIds = mutableListOf<String>()
    private val bookingItems = mutableListOf<BookingItem>()

    private lateinit var bookingList: ListView
    private lateinit var tvEmpty: TextView

    data class BookingItem(
        val service: String,
        val dateTime: String,
        val address: String,
        val status: String,
        val date: String
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bookingList = view.findViewById(R.id.bookingList)
        tvEmpty = view.findViewById(R.id.tvEmpty)

        bookingList.setOnItemClickListener { _, _, position, _ ->

            if (statuses[position] == "pending" ||
                statuses[position] == "paid"
            ) {
                AlertDialog.Builder(requireContext())
                    .setTitle("Cancel booking?")
                    .setMessage("Do you want to cancel this booking?")
                    .setPositiveButton("Yes, cancel") { _, _ ->
                        cancelBooking(position)
                    }
                    .setNegativeButton("No", null)
                    .show()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Only pending or paid bookings can be cancelled",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        loadBookings()
    }

    private fun cancelBooking(position: Int) {

        val bookingId = ids[position]
        val slotId = slotIds[position]

        val bookingRef = db.collection("bookings").document(bookingId)

        db.runTransaction { transaction ->

            val bookingSnapshot = transaction.get(bookingRef)
            val currentStatus = bookingSnapshot.getString("status")

            if (currentStatus != "pending" && currentStatus != "paid") {
                throw Exception("Booking cannot be cancelled")
            }

            val slotRef = if (slotId.isNotEmpty()) {
                db.collection("slots").document(slotId)
            } else null

            val slotSnapshot = slotRef?.let {
                transaction.get(it)
            }

            transaction.update(bookingRef, "status", "cancelled")

            if (slotRef != null &&
                slotSnapshot != null &&
                slotSnapshot.exists() &&
                slotSnapshot.getString("status") == "booked" &&
                slotSnapshot.getString("bookingId") == bookingId
            ) {
                transaction.update(
                    slotRef,
                    mapOf(
                        "status" to "available",
                        "bookingId" to ""
                    )
                )
            }

            null
        }
            .addOnSuccessListener {
                if (isAdded) {
                    Toast.makeText(
                        requireContext(),
                        "Booking cancelled successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadBookings()
                }
            }
            .addOnFailureListener {
                if (isAdded) {
                    Toast.makeText(
                        requireContext(),
                        it.message ?: "Cancellation failed",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun loadBookings() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        db.collection("bookings")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->

                if (!isAdded) return@addOnSuccessListener

                ids.clear()
                statuses.clear()
                slotIds.clear()
                bookingItems.clear()

                val sortedDocuments = result.documents.sortedByDescending {
                    it.getString("date") ?: ""
                }

                for (doc in sortedDocuments) {

                    val status = doc.getString("status") ?: "unknown"
                    val date = doc.getString("date") ?: ""

                    ids.add(doc.id)
                    statuses.add(status)
                    slotIds.add(doc.getString("slotId") ?: "")

                    bookingItems.add(
                        BookingItem(
                            service = doc.getString("service") ?: "Service",
                            dateTime = "$date ${doc.getString("time") ?: ""}",
                            address = doc.getString("address") ?: "",
                            status = status,
                            date = date
                        )
                    )
                }

                tvEmpty.visibility =
                    if (bookingItems.isEmpty()) View.VISIBLE else View.GONE

                bookingList.adapter = BookingAdapter()
            }
            .addOnFailureListener {
                if (isAdded) {
                    Toast.makeText(
                        requireContext(),
                        it.message ?: "Could not load bookings",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private inner class BookingAdapter : BaseAdapter() {

        override fun getCount() = bookingItems.size

        override fun getItem(position: Int) = bookingItems[position]

        override fun getItemId(position: Int) = position.toLong()

        override fun getView(
            position: Int,
            convertView: View?,
            parent: ViewGroup
        ): View {

            val view = convertView ?: LayoutInflater.from(requireContext())
                .inflate(R.layout.item_booking, parent, false)

            val item = bookingItems[position]

            view.findViewById<TextView>(R.id.tvService).text = item.service
            view.findViewById<TextView>(R.id.tvDateTime).text = item.dateTime
            view.findViewById<TextView>(R.id.tvAddress).text =
                "Address: ${item.address}"

            val statusView = view.findViewById<TextView>(R.id.tvStatus)

            statusView.text = "Status: ${item.status}"

            statusView.setTextColor(
                when (item.status) {
                    "paid" -> Color.rgb(21, 128, 61)
                    "confirmed" -> Color.rgb(37, 99, 235)
                    "completed" -> Color.rgb(22, 101, 52)
                    "cancelled" -> Color.rgb(220, 38, 38)
                    "pending" -> Color.rgb(217, 119, 6)
                    else -> Color.DKGRAY
                }
            )

            return view
        }
    }
}