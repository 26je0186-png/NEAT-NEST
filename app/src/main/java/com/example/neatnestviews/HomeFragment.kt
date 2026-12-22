package com.example.neatnestviews

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var selectedCategory: String? = null
    private lateinit var serviceList: ListView
    private lateinit var tvTitle: TextView
    private var currentItems: List<String> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvTitle = view.findViewById(R.id.tvTitle)
        serviceList = view.findViewById(R.id.serviceList)

        val categoryNames = ServiceData.categories.keys.toList()

        fun setList(items: List<String>) {
            currentItems = items
            serviceList.adapter = ServiceAdapter(items)
        }

        fun showCategories() {
            selectedCategory = null
            tvTitle.text = "Cleaning Services"
            setList(categoryNames)
        }

        fun showServices(category: String) {
            selectedCategory = category
            tvTitle.text = category
            setList(listOf("Back to categories") +
                    ServiceData.categories[category].orEmpty())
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

    private inner class ServiceAdapter(
        private val items: List<String>
    ) : ArrayAdapter<String>(
        requireContext(),
        R.layout.item_service,
        R.id.tvServiceName,
        items
    ) {

        override fun getView(
            position: Int,
            convertView: View?,
            parent: ViewGroup
        ): View {
            val itemView = convertView ?: LayoutInflater.from(context)
                .inflate(R.layout.item_service, parent, false)

            val name = items[position]

            itemView.findViewById<TextView>(
                R.id.tvServiceName
            ).text = name

            itemView.findViewById<TextView>(
                R.id.tvServiceIcon
            ).text = when {
                name.contains("Back", true) -> "⬅️"
                name.contains("Kitchen", true) -> "🍽️"
                name.contains("Bathroom", true) -> "🚿"
                name.contains("Sofa", true) -> "🛋️"
                name.contains("Mattress", true) -> "🛏️"
                name.contains("Appliance", true) -> "🧹"
                name.contains("Water", true) -> "💧"
                name.contains("Floor", true) -> "🧽"
                name.contains("Special", true) -> "✨"
                name.contains("Home", true) -> "🏠"
                else -> "🧼"
            }

            return itemView
        }
    }
}