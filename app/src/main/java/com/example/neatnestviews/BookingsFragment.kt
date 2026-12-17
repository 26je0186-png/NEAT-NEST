package com.example.neatnestviews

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

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val bookingList = view.findViewById<ListView>(R.id.bookingList)
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmpty)
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance().collection("bookings")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->
                if (!isAdded) return@addOnSuccessListener

                val items = result.documents.map { doc ->
                    "${doc.getString("service")}\n" +
                            "${doc.getString("date")}  ${doc.getString("time")}\n" +
                            "${doc.getString("address")}\n" +
                            "Status: ${doc.getString("status")}"
                }

                if (items.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                }

                bookingList.adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_list_item_1,
                    items
                )
            }
            .addOnFailureListener {
                if (isAdded) {
                    Toast.makeText(requireContext(), it.message ?: "Could not load", Toast.LENGTH_LONG).show()
                }
            }
    }
}