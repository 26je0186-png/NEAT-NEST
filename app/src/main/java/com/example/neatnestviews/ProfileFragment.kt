package com.example.neatnestviews

import android.content.Intent
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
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
        val user = auth.currentUser ?: return
        val uid = user.uid
        val db = FirebaseFirestore.getInstance()

        val tvEmail = view.findViewById<TextView>(R.id.tvEmail)
        val etName = view.findViewById<EditText>(R.id.etName)
        val etPhone = view.findViewById<EditText>(R.id.etPhone)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        etPhone.inputType = InputType.TYPE_CLASS_NUMBER
        etPhone.filters = arrayOf(InputFilter.LengthFilter(10))

        tvEmail.text = user.email ?: "No email available"

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (!isAdded) return@addOnSuccessListener
                etName.setText(doc.getString("name") ?: "")
                etPhone.setText(doc.getString("phone") ?: "")
            }

        btnSave.setOnClickListener {

            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Enter your name"
                return@setOnClickListener
            }

            if (phone.length != 10 || phone.any { it !in '0'..'9' }) {
                etPhone.error = "Enter exactly 10 digits"
                Toast.makeText(
                    requireContext(),
                    "Phone number must contain exactly 10 digits",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            btnSave.isEnabled = false

            db.collection("users").document(uid)
                .set(
                    mapOf(
                        "name" to name,
                        "phone" to phone,
                        "email" to user.email
                    )
                )
                .addOnSuccessListener {
                    if (isAdded) {
                        btnSave.isEnabled = true
                        Toast.makeText(
                            requireContext(),
                            "Details saved successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .addOnFailureListener {
                    if (isAdded) {
                        btnSave.isEnabled = true
                        Toast.makeText(
                            requireContext(),
                            it.message ?: "Could not save",
                            Toast.LENGTH_LONG
                        ).show()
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