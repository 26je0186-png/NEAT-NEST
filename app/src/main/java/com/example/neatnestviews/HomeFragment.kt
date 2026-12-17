package com.example.neatnestviews

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var selectedCategory: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val serviceList = view.findViewById<ListView>(R.id.serviceList)
        val categoryNames = ServiceData.categories.keys.toList()
        var currentItems: List<String> = categoryNames

        fun setList(items: List<String>) {
            currentItems = items
            serviceList.adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_list_item_1,
                items
            )
        }

        fun showCategories() {
            selectedCategory = null
            tvTitle.text = "Cleaning Services"
            setList(categoryNames)
        }

        fun showServices(category: String) {
            selectedCategory = category
            tvTitle.text = category
            setList(listOf("< Back to categories") + ServiceData.categories[category].orEmpty())
        }

        showCategories()

        serviceList.setOnItemClickListener { _, _, position, _ ->
            if (selectedCategory == null) {
                showServices(currentItems[position])
            } else if (position == 0) {
                showCategories()
            } else {
                startActivity(
                    Intent(requireContext(), BookingActivity::class.java)
                        .putExtra("service", currentItems[position])
                )
            }
        }
    }
}