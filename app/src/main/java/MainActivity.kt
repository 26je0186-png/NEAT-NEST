package com.example.neatnest

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF1F6F5C),
                    onPrimary = Color.White,
                    surfaceVariant = Color(0xFFE6F0EC),
                    onSurfaceVariant = Color(0xFF3F4A46)
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NeatNestApp()
                }
            }
        }
    }
}

@Composable
fun NeatNestApp() {
    val auth = FirebaseAuth.getInstance()
    var loggedIn by remember { mutableStateOf(auth.currentUser != null) }

    if (loggedIn) {
        ServicesScreen(onLogout = {
            auth.signOut()
            loggedIn = false
        })
    } else {
        LoginScreen(onLoginSuccess = { loggedIn = true })
    }
}

// ---------------- WEEK 1: Sign up / Login ----------------

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    fun inputsOk(): Boolean {
        if (email.isEmpty() || !email.contains("@")) {
            message = "Enter a valid email"
            return false
        }
        if (password.length < 6) {
            message = "Password must be at least 6 characters"
            return false
        }
        return true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Neat Nest", style = MaterialTheme.typography.headlineMedium)
        Text(text = "Book home cleaning in a few taps", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it.trim() },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (inputsOk()) {
                    loading = true
                    message = ""
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            loading = false
                            if (task.isSuccessful) onLoginSuccess()
                            else message = task.exception?.message ?: "Login failed"
                        }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Log in") }

        OutlinedButton(
            onClick = {
                if (inputsOk()) {
                    loading = true
                    message = ""
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            loading = false
                            if (task.isSuccessful) onLoginSuccess()
                            else message = task.exception?.message ?: "Sign up failed"
                        }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Create account") }

        if (loading) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = message, color = MaterialTheme.colorScheme.error)
        }
    }
}

// ---------------- WEEK 2: Services by category ----------------

@Composable
fun ServicesScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    var services by remember { mutableStateOf(listOf<ServiceItem>()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    // Makes Firestore match serviceCatalog (adds missing ones, removes old extras)
    LaunchedEffect(Unit) {
        syncServicesWithFirestore()
    }

    // Live listener: any change in Firestore shows up on screen at once
    DisposableEffect(Unit) {
        val listener = db.collection("Services")
            .addSnapshotListener { snapshot, e ->
                loading = false
                if (e != null) {
                    error = e.message ?: "Could not load services"
                    return@addSnapshotListener
                }
                services = snapshot?.documents?.map { doc ->
                    ServiceItem(
                        id = doc.id,
                        name = doc.getString("Name") ?: "",
                        category = doc.getString("Category") ?: "Other",
                        price = (doc.get("Price") as? Number)?.toLong() ?: 0L,
                        duration = doc.getString("Duration") ?: "",
                        description = doc.getString("Description") ?: ""
                    )
                } ?: emptyList()
            }
        onDispose { listener.remove() }
    }

    val categories = services.map { it.category }.distinct().sortedBy { categoryRank(it) }
    val query = search.trim()
    val shown = services.filter { s ->
        (selectedCategory == "All" || s.category == selectedCategory) &&
                (query.isEmpty() || s.name.contains(query, ignoreCase = true) ||
                        s.category.contains(query, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Neat Nest", style = MaterialTheme.typography.headlineSmall)
                if (services.isNotEmpty()) {
                    Text(
                        text = "${services.size} services in ${categories.size} categories",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TextButton(onClick = onLogout) { Text("Log out") }
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Search, e.g. sofa or kitchen") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow {
            items(listOf("All") + categories) { cat ->
                CategoryChip(
                    label = cat,
                    selected = cat == selectedCategory,
                    onClick = { selectedCategory = cat }
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))

        when {
            loading -> CircularProgressIndicator()
            error.isNotEmpty() -> Text(text = error, color = MaterialTheme.colorScheme.error)
            services.isEmpty() -> Text("No services yet. Check your internet and reopen the app.")
            shown.isEmpty() -> Text("No service matches \"$query\". Try another word.")
            else -> {
                val groups = shown.groupBy { it.category }
                val orderedCats = groups.keys.sortedBy { categoryRank(it) }
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    orderedCats.forEach { cat ->
                        item(key = "header_$cat") {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                            )
                        }
                        items(groups.getValue(cat).sortedBy { it.price }, key = { it.id }) { service ->
                            ServiceCard(service = service, onClick = {
                                // Week 3: this will open the booking form
                                Toast.makeText(
                                    context,
                                    "Booking for ${service.name} comes in Week 3",
                                    Toast.LENGTH_SHORT
                                ).show()
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Surface(
        shape = shape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(end = 8.dp)
            .clip(shape)
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun ServiceCard(service: ServiceItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = service.name, style = MaterialTheme.typography.titleMedium)
                if (service.description.isNotEmpty()) {
                    Text(
                        text = service.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (service.duration.isNotEmpty()) {
                    Text(
                        text = service.duration,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "\u20B9${service.price}", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Book",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}