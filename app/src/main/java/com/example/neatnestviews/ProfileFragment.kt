package com.example.neatnestviews

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        val tvEmail = view.findViewById<TextView>(R.id.tvEmail)
        val etName = view.findViewById<EditText>(R.id.etName)
        val etPhone = view.findViewById<EditText>(R.id.etPhone)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        tvEmail.text = auth.currentUser?.email

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (!isAdded) return@addOnSuccessListener
                etName.setText(doc.getString("name") ?: "")
                etPhone.setText(doc.getString("phone") ?: "")
            }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()

            if (name.isEmpty() || phone.length < 10) {
                Toast.makeText(
                    requireContext(),
                    "Enter name and a 10-digit phone number",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                db.collection("users").document(uid)
                    .set(
                        mapOf(
                            "name" to name,
                            "phone" to phone,
                            "email" to auth.currentUser?.email
                        )
                    )
                    .addOnSuccessListener {
                        if (isAdded) {
                            Toast.makeText(
                                requireContext(),
                                "Details saved",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .addOnFailureListener {
                        if (isAdded) {
                            Toast.makeText(
                                requireContext(),
                                it.message ?: "Could not save",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
            }
        }

        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(requireContext(), MainActivity::class.java))
            requireActivity().finish()
        }
    }
}