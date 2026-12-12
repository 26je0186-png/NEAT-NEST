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

// One cleaning service, stored in the Firestore "Services" collection
data class ServiceItem(
    val id: String,
    val name: String,
    val category: String,
    val price: Long,
    val duration: String,
    val description: String
)

// Order in which categories appear in the app
val categoryOrder = listOf(
    "Full Home", "Kitchen", "Bathroom", "Rooms", "Sofa & Carpet",
    "Mattress", "Appliances", "Pest Control", "Outdoor"
)

// All services the app offers (9 categories, 41 services)
val serviceCatalog = listOf(
    // Full Home
    ServiceItem("home_regular", "Regular Home Cleaning", "Full Home", 799, "2 hr", "Dusting, sweeping and mopping of all rooms"),
    ServiceItem("bhk1_deep", "1 BHK Deep Cleaning", "Full Home", 2499, "4 hr", "Every room, kitchen and bathroom, top to bottom"),
    ServiceItem("bhk2_deep", "2 BHK Deep Cleaning", "Full Home", 3499, "5 hr", "Every room, kitchen and bathroom, top to bottom"),
    ServiceItem("bhk3_deep", "3 BHK Deep Cleaning", "Full Home", 4499, "6 hr", "Every room, kitchen and bathroom, top to bottom"),
    ServiceItem("move_in_out", "Move-in / Move-out Cleaning", "Full Home", 2999, "5 hr", "Empty house cleaning before or after shifting"),
    // Kitchen
    ServiceItem("kitchen", "Kitchen Cleaning", "Kitchen", 599, "2 hr", "Slab, sink, tiles and outside of cabinets"),
    ServiceItem("kitchen_deep", "Kitchen Deep Cleaning", "Kitchen", 1499, "3 hr", "Inside cabinets, grease removal, tiles and sink"),
    ServiceItem("chimney", "Chimney Cleaning", "Kitchen", 899, "1 hr", "Filter and hood degreasing"),
    ServiceItem("fridge", "Fridge Cleaning", "Kitchen", 449, "45 mins", "Inside shelves, trays and door seals"),
    ServiceItem("microwave", "Microwave & Oven Cleaning", "Kitchen", 299, "30 mins", "Inside and outside, stain removal"),
    ServiceItem("stove", "Gas Stove & Slab Cleaning", "Kitchen", 249, "30 mins", "Burners, stove top and slab"),
    // Bathroom
    ServiceItem("bathroom", "Bathroom Cleaning", "Bathroom", 499, "1 hr", "Floor, toilet, sink and mirror"),
    ServiceItem("bathroom_deep", "Bathroom Deep Cleaning", "Bathroom", 799, "1 hr 30 mins", "Tiles, grout, fittings and exhaust fan"),
    ServiceItem("toilet_deep", "Toilet Deep Cleaning", "Bathroom", 399, "45 mins", "Stain and scale removal from toilet bowl"),
    ServiceItem("hard_water", "Hard Water Stain Removal", "Bathroom", 599, "1 hr", "Taps, shower and tiles"),
    ServiceItem("shower_glass", "Shower Glass Cleaning", "Bathroom", 299, "30 mins", "Glass partition and frame"),
    // Rooms
    ServiceItem("room", "Room Cleaning", "Rooms", 499, "1 hr", "Dusting, sweeping and mopping of one room"),
    ServiceItem("bedroom_deep", "Bedroom Deep Cleaning", "Rooms", 899, "2 hr", "Under the bed, wardrobe outside, walls and floor"),
    ServiceItem("fan_light", "Fan & Light Cleaning", "Rooms", 299, "30 mins", "Ceiling fans, tube lights and switchboards"),
    ServiceItem("window_glass", "Window & Glass Cleaning", "Rooms", 549, "1 hr", "Window panes, grills and frames"),
    ServiceItem("cobweb", "Ceiling & Cobweb Removal", "Rooms", 349, "45 mins", "Ceiling corners and high walls"),
    // Sofa & Carpet
    ServiceItem("sofa_3", "3-Seater Sofa Cleaning", "Sofa & Carpet", 699, "1 hr", "Vacuum and shampoo of fabric sofa"),
    ServiceItem("sofa_5", "5-Seater Sofa Cleaning", "Sofa & Carpet", 999, "1 hr 30 mins", "Vacuum and shampoo of fabric sofa"),
    ServiceItem("carpet", "Carpet Shampooing", "Sofa & Carpet", 699, "1 hr", "Deep shampoo and dust removal"),
    ServiceItem("dining_chairs", "Dining Chairs Cleaning", "Sofa & Carpet", 349, "45 mins", "Up to 6 chairs, fabric or wood"),
    ServiceItem("curtains", "Curtain Cleaning", "Sofa & Carpet", 499, "1 hr", "Dry vacuum of hanging curtains"),
    // Mattress
    ServiceItem("mattress_single", "Single Mattress Cleaning", "Mattress", 499, "45 mins", "Vacuum, stain removal and sanitising"),
    ServiceItem("mattress_double", "Double Mattress Cleaning", "Mattress", 799, "1 hr", "Vacuum, stain removal and sanitising"),
    ServiceItem("pillows", "Pillow & Cushion Cleaning", "Mattress", 199, "30 mins", "Up to 6 pillows or cushions"),
    // Appliances
    ServiceItem("ac_split", "Split AC Cleaning", "Appliances", 699, "1 hr", "Filter, coil and indoor unit jet wash"),
    ServiceItem("ac_window", "Window AC Cleaning", "Appliances", 599, "1 hr", "Filter and coil cleaning"),
    ServiceItem("washing_machine", "Washing Machine Cleaning", "Appliances", 549, "1 hr", "Drum descaling and filter cleaning"),
    ServiceItem("water_purifier", "Water Purifier Cleaning", "Appliances", 299, "30 mins", "Outer body and storage tank"),
    ServiceItem("geyser", "Geyser Descaling", "Appliances", 399, "45 mins", "Scale removal for better heating"),
    // Pest Control
    ServiceItem("cockroach", "Cockroach & Ant Control", "Pest Control", 899, "1 hr", "Gel treatment in kitchen and bathrooms"),
    ServiceItem("bed_bugs", "Bed Bug Control", "Pest Control", 1299, "1 hr 30 mins", "Spray treatment for beds and sofas"),
    ServiceItem("termite", "Termite Control", "Pest Control", 1999, "2 hr", "Drill-and-fill treatment for woodwork"),
    // Outdoor
    ServiceItem("balcony", "Balcony Cleaning", "Outdoor", 399, "45 mins", "Floor, railing and glass"),
    ServiceItem("terrace", "Terrace Cleaning", "Outdoor", 699, "1 hr 30 mins", "Sweeping, moss and stain removal"),
    ServiceItem("water_tank", "Water Tank Cleaning", "Outdoor", 999, "1 hr 30 mins", "Draining, scrubbing and disinfecting"),
    ServiceItem("car_interior", "Car Interior Cleaning", "Outdoor", 999, "1 hr 30 mins", "Seats, mats and dashboard")
)

fun categoryRank(category: String): Int {
    val i = categoryOrder.indexOf(category)
    return if (i == -1) 99 else i
}

// Keeps the Firestore "Services" collection the same as serviceCatalog.
// Adds missing services and removes old ones that are not in the catalog.
fun syncServicesWithFirestore() {
    val db = FirebaseFirestore.getInstance()
    val col = db.collection("Services")
    col.get().addOnSuccessListener { result ->
        val wanted = serviceCatalog.map { it.id }.toSet()
        val existing = result.documents.map { it.id }.toSet()
        if (existing == wanted) return@addOnSuccessListener

        val batch = db.batch()
        result.documents.filter { it.id !in wanted }.forEach { batch.delete(it.reference) }
        serviceCatalog.forEach { s ->
            batch.set(
                col.document(s.id),
                mapOf(
                    "Name" to s.name,
                    "Category" to s.category,
                    "Price" to s.price,
                    "Duration" to s.duration,
                    "Description" to s.description
                )
            )
        }
        batch.commit()
    }
}
