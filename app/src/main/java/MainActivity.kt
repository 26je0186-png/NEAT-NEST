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
    var selectedService by remember { mutableStateOf<ServiceItem?>(null) }
    val service = selectedService
    var showMyBookings by remember { mutableStateOf(false) }
    if (loggedIn) {
        if (showMyBookings) {
            MyBookingsScreen(onBack = { showMyBookings = false })

        } else if (service == null) {
            ServicesScreen(
                onLogout = {
                    auth.signOut()
                    loggedIn = false
                },
                onServiceClick = { selectedService = it },
                onMyBookingsClick = { showMyBookings = true }
            )



            service?.let { currentService -> BookingScreen(service = currentService, onBack = { selectedService = null }) }

        }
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


fun ServicesScreen(onLogout: () -> Unit, onServiceClick: (ServiceItem) -> Unit, onMyBookingsClick: () -> Unit) {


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
            TextButton(onClick = onMyBookingsClick) { Text("My Bookings") }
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
                            ServiceCard(service = service, onClick = { onServiceClick(service) })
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
// ---------------- WEEK 4: My Bookings (User Filtered + Slot Release on Cancel) ----------------

data class Week4BookingEntry(
    val id: String = "",
    val userId: String = "",
    val email: String = "",
    val serviceId: String = "",
    val serviceName: String = "",
    val price: Long = 0L,
    val date: String = "",
    val time: String = "",
    val address: String = "",
    val phone: String = "",
    val status: String = "pending"
)

@Composable
fun MyBookingsScreen(
    onBack: () -> Unit,
    onBookNew: () -> Unit = onBack
) {
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUid = currentUser?.uid.orEmpty()
    val currentEmail = currentUser?.email?.trim()?.lowercase().orEmpty()

    var bookings by remember { mutableStateOf(listOf<Week4BookingEntry>()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf("") }

    DisposableEffect(currentUid, currentEmail) {
        if (currentUid.isBlank() && currentEmail.isBlank()) {
            bookings = emptyList()
            isLoading = false
            onDispose { }
        } else {
            val baseQuery = if (currentUid.isNotBlank()) {
                db.collection("Bookings").whereEqualTo("UserId", currentUid)
            } else {
                db.collection("Bookings").whereEqualTo("Email", currentEmail)
            }

            val registration = baseQuery.addSnapshotListener { snapshot, exception ->
                isLoading = false
                if (exception != null) {
                    errorText = exception.message ?: "Could not load your bookings"
                    return@addSnapshotListener
                }
                errorText = ""
                bookings = snapshot?.documents?.mapNotNull { doc ->
                    val entry = Week4BookingEntry(
                        id = doc.id,
                        userId = doc.getString("UserId") ?: "",
                        email = doc.getString("Email") ?: "",
                        serviceId = doc.getString("ServiceId") ?: "",
                        serviceName = doc.getString("ServiceName") ?: "",
                        price = (doc.get("Price") as? Number)?.toLong() ?: 0L,
                        date = doc.getString("Date") ?: "",
                        time = doc.getString("Time") ?: "",
                        address = doc.getString("Address") ?: "",
                        phone = doc.getString("Phone") ?: "",
                        status = doc.getString("Status") ?: "pending"
                    )
                    val matchesCurrentUser =
                        (currentUid.isNotBlank() && entry.userId == currentUid) ||
                                (currentEmail.isNotBlank() && entry.email.trim().lowercase() == currentEmail)
                    if (matchesCurrentUser) entry else null
                } ?: emptyList()
            }
            onDispose { registration.remove() }
        }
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
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "My Bookings", style = MaterialTheme.typography.headlineSmall)
                if (currentEmail.isNotBlank()) {
                    Text(
                        text = currentEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TextButton(onClick = onBack) { Text("Back") }
        }
        Spacer(modifier = Modifier.height(8.dp))

        when {
            isLoading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            errorText.isNotEmpty() -> {
                Text(text = errorText, color = MaterialTheme.colorScheme.error)
            }
            bookings.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No bookings for this account yet.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onBookNew) {
                        Text("Browse Services")
                    }
                }
            }
            else -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(bookings, key = { it.id }) { booking ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = booking.serviceName,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "\u20B9${booking.price}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Date: ${booking.date}  |  Time: ${booking.time}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Address: ${booking.address}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (booking.phone.isNotBlank()) {
                                    Text(
                                        text = "Phone: ${booking.phone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Status: ${booking.status}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val slotDocId = slotIdFor(
                                                booking.serviceId,
                                                booking.date,
                                                booking.time
                                            )
                                            db.runTransaction { tx ->
                                                tx.delete(db.collection("Bookings").document(booking.id))
                                                if (booking.serviceId.isNotBlank() &&
                                                    booking.date.isNotBlank() &&
                                                    booking.time.isNotBlank()
                                                ) {
                                                    tx.delete(
                                                        db.collection("BookedSlots").document(slotDocId)
                                                    )
                                                }
                                                null
                                            }.addOnSuccessListener {
                                                Toast.makeText(
                                                    context,
                                                    "Booking cancelled",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }.addOnFailureListener { ex ->
                                                Toast.makeText(
                                                    context,
                                                    ex.message ?: "Could not cancel booking",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}