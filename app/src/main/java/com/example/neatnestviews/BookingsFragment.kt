package com.example.neatnestviews

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class BookingsFragment : Fragment(R.layout.fragment_bookings) {

    private val ids = mutableListOf<String>()
    private val statuses = mutableListOf<String>()
    private lateinit var bookingList: ListView
    private lateinit var tvEmpty: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bookingList = view.findViewById(R.id.bookingList)
        tvEmpty = view.findViewById(R.id.tvEmpty)

        bookingList.setOnItemClickListener { _, _, position, _ ->
            if (statuses[position] == "pending") {
                AlertDialog.Builder(requireContext())
                    .setTitle("Cancel booking?")
                    .setMessage("Do you want to cancel this booking?")
                    .setPositiveButton("Yes, cancel") { _, _ ->
                        FirebaseFirestore.getInstance()
                            .collection("bookings")
                            .document(ids[position])
                            .update("status", "cancelled")
                            .addOnSuccessListener { loadBookings() }
                            .addOnFailureListener {
                                Toast.makeText(
                                    requireContext(),
                                    it.message ?: "Could not cancel",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    }
                    .setNegativeButton("No", null)
                    .show()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Only pending bookings can be cancelled",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        loadBookings()
    }

    private fun loadBookings() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance().collection("bookings")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->
                if (!isAdded) return@addOnSuccessListener

                ids.clear()
                statuses.clear()

                val items = result.documents.map { doc ->
                    ids.add(doc.id)
                    statuses.add(doc.getString("status") ?: "")

                    "${doc.getString("service")}\n" +
                            "${doc.getString("date")} ${doc.getString("time")}\n" +
                            "${doc.getString("address")}\n" +
                            "Status: ${doc.getString("status")}"
                }

                tvEmpty.visibility =
                    if (items.isEmpty()) View.VISIBLE else View.GONE

                bookingList.adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_list_item_1,
                    items
                )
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
}