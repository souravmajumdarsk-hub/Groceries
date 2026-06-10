package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.model.CartItem
import com.example.data.model.Product
import com.example.data.model.SavedAddress
import com.example.ui.viewmodel.GroceryViewModel

// --- Categories Mapping ---
val CATEGORY_ITEMS = listOf("All", "Vegetables", "Fruits", "Dairy", "Beverages", "Bakery", "Snacks", "Organic Products", "Household Items")

fun getCategoryIcon(cat: String) = when (cat) {
    "Vegetables" -> Icons.Default.Spa
    "Fruits" -> Icons.Default.Eco
    "Dairy" -> Icons.Default.WaterDrop
    "Beverages" -> Icons.Default.Coffee
    "Bakery" -> Icons.Default.Cake
    "Snacks" -> Icons.Default.Fastfood
    "Organic Products" -> Icons.Default.NaturePeople
    "Household Items" -> Icons.Default.Home
    else -> Icons.Default.Category
}

// ==========================================
// 1. AUTHENTICATION (Login, SignUp, Forgot Pass, OTP)
// ==========================================
@Composable
fun LoginScreen(
    viewModel: GroceryViewModel,
    onLoginSuccess: () -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var showOtpDialog by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE8F5E9), Color.White)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Logo
            Icon(
                imageVector = Icons.Default.Eco,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(90.dp)
                    .background(Color.White, CircleShape)
                    .padding(16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "KrishiBazar",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Farm Fresh Daily Essentials Delivered Fast",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))

            // Auth Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isSignUp) "Create Account" else "Welcome Back",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (isSignUp) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        leadingIcon = { Icon(Icons.Default.Phone, null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (email.isEmpty() || phone.isEmpty() || password.isEmpty() || (isSignUp && name.isEmpty())) {
                                errorMessage = "Please enter all details."
                            } else {
                                showOtpDialog = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isSignUp) "Sign Up" else "Login",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(onClick = { isSignUp = !isSignUp }) {
                        Text(
                            text = if (isSignUp) "Already have an account? Login" else "Don't have an account? Sign Up",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Or register instantly via",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onLoginSuccess() },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Android, null, tint = Color.DarkGray)
                            Spacer(Modifier.width(8.dp))
                            Text("Google", color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }

    // OTP verification dialog
    if (showOtpDialog) {
        Dialog(onDismissRequest = { showOtpDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Timer, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(50.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("OTP Verification", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "We have sent a 6-digit verification code to $phone for instant access.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    OutlinedTextField(
                        value = otpCode,
                        onValueChange = { otpCode = it },
                        label = { Text("6-Digit Code") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            viewModel.isLoggedIn = true
                            showOtpDialog = false
                            onLoginSuccess()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Verify & Continue")
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. MAIN CUSTOMER HOME HUB
// ==========================================
@Composable
fun CustomerHomeScreen(
    viewModel: GroceryViewModel,
    onProductSelect: (Product) -> Unit,
    onNavigateToChat: () -> Unit
) {
    val products by viewModel.allProducts.collectAsState()
    val user by viewModel.currentUser.collectAsState()
    val aiRrecs by viewModel.aiRecommendedProducts.collectAsState()
    val recLoading = viewModel.isRecommendationLoading

    val filteredProducts = remember(products, viewModel.searchQuery, viewModel.selectedCategoryFilter) {
        products.filter { p ->
            val matchesCategory = (viewModel.selectedCategoryFilter == "All" || p.category == viewModel.selectedCategoryFilter)
            val matchesSearch = p.name.contains(viewModel.searchQuery, ignoreCase = true) || p.description.contains(viewModel.searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    // Load AI recommendations initially
    LaunchedEffect(Unit) {
        if (aiRrecs.isEmpty()) {
            viewModel.fetchAiRecommendations()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Welcoming Greeting Row
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MaterialTheme.colorScheme.primary, Color(0xFF2E7D32))
                    )
                )
                .padding(top = 40.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Welcome, Farmer-to-Home! 👋", fontSize = 12.sp, color = Color(0xFFA5D6A7))
                        Text(user?.name ?: "Valued Customer", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    // Loyalty coins indicator
                    Row(
                        modifier = Modifier
                            .background(Color(0x33FFFFFF), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.MonetizationOn, "Coins", tint = Color(0xFFFFD54F), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${user?.loyaltyPoints ?: 0} Coin Credits", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Modern Search Bar
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = { viewModel.searchQuery = it },
                    placeholder = { Text("Search spinach, mangoes, pure ghee...", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.DarkGray) },
                    trailingIcon = {
                        IconButton(onClick = { 
                            // AI voice input simulation
                            viewModel.searchQuery = "Organic"
                        }) {
                            Icon(Icons.Default.Mic, "Voice search", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
            }
        }

        // Promotional Banners Carousel (Mock slider)
        Text(
            "Seasons Deal & Offers 🌿",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp),
            color = Color(0xFF1B5E20)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PromoCard(
                title = "20% Cash Discount Flat!",
                desc = "Code: FRESH20 | Vegetables & Greens",
                gradient = Brush.horizontalGradient(listOf(Color(0xFF4CAF50), Color(0xFF1B5E20))),
                icon = Icons.Default.Discount
            )
            PromoCard(
                title = "Organic Ghee Specials",
                desc = "Pure traditional A2 churned Ghee offers",
                gradient = Brush.horizontalGradient(listOf(Color(0xFFFF9800), Color(0xFFE65100))),
                icon = Icons.Default.Hive
            )
        }

        // Horizontal Category Row
        Text(
            "Browse Shop Categories 📦",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp),
            color = Color(0xFF1B5E20)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CATEGORY_ITEMS.forEach { cat ->
                val isSelected = viewModel.selectedCategoryFilter == cat
                FilterChip(
                    onClick = { viewModel.selectedCategoryFilter = cat },
                    label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    selected = isSelected,
                    leadingIcon = {
                        Icon(
                            getCategoryIcon(cat),
                            null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )
            }
        }

        // AI Recommendations Container & Trigger
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            border = BorderStroke(1.dp, Color(0xFFC8E6C9))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = "AI",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "KrishiAI Product Personalizer",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF1B5E20)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Describe your diet preference (e.g. 'keto greens', 'sweet juicy fruits', 'organic pantry') for instant personalized products cataloged via Gemini 3.5.",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextField(
                        value = viewModel.aiPreferencePrompt,
                        onValueChange = { viewModel.aiPreferencePrompt = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        singleLine = true,
                        placeholder = { Text("diet need...", fontSize = 12.sp) },
                        shape = RoundedCornerShape(8.dp)
                    )
                    Button(
                        onClick = { viewModel.fetchAiRecommendations() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        if (recLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                        } else {
                            Text("Rec 🤖", fontSize = 12.sp)
                        }
                    }
                }

                // Horizontal Recommendations Scroll
                if (aiRrecs.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Recommended For You ✨", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        aiRrecs.forEach { prod ->
                            RowProductItem(prod = prod, onSelect = onProductSelect)
                        }
                    }
                }
            }
        }

        // Product Catalog Grid (Handled via Column)
        Text(
            text = if (viewModel.selectedCategoryFilter == "All") "Best Selling Farm Delights" else "${viewModel.selectedCategoryFilter} Catalog",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 12.dp),
            color = Color(0xFF1B5E20)
        )

        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No products found under criteria 🌾", color = Color.Gray)
            }
        } else {
            // Display products dynamically 2 in a row
            val rows = filteredProducts.chunked(2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { prod ->
                            Box(modifier = Modifier.weight(1f)) {
                                ProductGridItem(prod = prod, onSelect = onProductSelect)
                            }
                        }
                        if (rowItems.size == 1) {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Live chatbot prompt banner floating at bottom
        Spacer(modifier = Modifier.height(32.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clickable { onNavigateToChat() },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Chat, "Chat AI", tint = Color.White, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Need help or smart cooking recipes?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Chat with our AI Assistant in Hindi or English", color = Color(0xFFA5D6A7), fontSize = 11.sp)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White)
            }
        }
    }
}

@Composable
fun PromoCard(title: String, desc: String, gradient: Brush, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .width(260.dp)
            .height(115.dp)
            .background(gradient, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text(desc, color = Color(0xFFE8F5E9), fontSize = 12.sp)
        }
    }
}

@Composable
fun RowProductItem(prod: Product, onSelect: (Product) -> Unit) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable { onSelect(prod) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(0.5.dp, Color.LightGray)
    ) {
        Column {
            Box(modifier = Modifier.height(80.dp).fillMaxWidth()) {
                AsyncImage(
                    model = prod.imageUrl,
                    contentDescription = prod.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (prod.isOrganic) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .background(Color(0xFF2E7D32), RoundedCornerShape(bottomEnd = 10.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Eco", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(prod.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Price: $${String.format("%.2f", prod.price)}", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun ProductGridItem(prod: Product, onSelect: (Product) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect(prod) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                AsyncImage(
                    model = prod.imageUrl,
                    contentDescription = prod.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (prod.isOrganic) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .background(Color(0xFF2E7D32), RoundedCornerShape(bottomEnd = 12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("ORGANIC", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                // Discount Badge overlay
                if (prod.discountPercent > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(Color(0xFFFF9800), RoundedCornerShape(bottomStart = 12.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text("${prod.discountPercent}% OFF", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = prod.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B5E20),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Pure farm fresh",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, "Rating", tint = Color(0xFFFFD54F), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        String.format("%.1f", prod.averageRating),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "$${String.format("%.2f", prod.price)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        if (prod.originalPrice > prod.price) {
                            Text(
                                "$${String.format("%.2f", prod.originalPrice)}",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .clickable { onSelect(prod) }, // Details screen acts as the add-to-basket selector
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, "Add to cart", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. PRODUCT DETAILS SCREEN
// ==========================================
@Composable
fun ProductDetailScreen(
    product: Product?,
    viewModel: GroceryViewModel,
    onBack: () -> Unit,
    onNavigateToCart: () -> Unit
) {
    if (product == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Product not found.")
        }
        return
    }

    val weightsList = remember(product) { product.weightOptions.split(",").map { it.trim() } }
    var selectedWeight by remember { mutableStateOf(weightsList.firstOrNull() ?: "500g") }
    var buyQty by remember { mutableStateOf(1) }
    var showReviewDialogue by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            OptBar(
                title = "Product Details",
                onBackClick = onBack,
                actions = {
                    IconButton(onClick = onNavigateToCart) {
                        Icon(Icons.Default.ShoppingCart, "View Cart", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Product Hero Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (product.isOrganic) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                            .background(Color(0xFF2E7D32), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("100% ORGANIC CERTIFIED", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(product.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                        Text(product.category, fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    }

                    // Rating panel
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, "stars", tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(String.format("%.1f", product.averageRating), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Price Row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "$${String.format("%.2f", product.price)}",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    if (product.originalPrice > product.price) {
                        Text(
                            "$${String.format("%.2f", product.originalPrice)}",
                            fontSize = 18.sp,
                            color = Color.LightGray,
                            textDecoration = TextDecoration.LineThrough
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFF9800), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("SAVE ${product.discountPercent}%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    if (product.stockQty > 0) "✅ In Stock (${product.stockQty} items left)" else "❌ Out of Stock",
                    color = if (product.stockQty > 0) Color(0xFF2E7D32) else Color.Red,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // Description
                Text("Product Information 📝", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1B5E20))
                Text(
                    product.description,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Weight Selection
                Text("Select Packaging Option ⚖️", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1B5E20))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    weightsList.forEach { w ->
                        val isSelected = selectedWeight == w
                        Box(
                            modifier = Modifier
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .background(
                                    if (isSelected) Color(0xFFE8F5E9) else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedWeight = w }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(w, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color(0xFF1B5E20) else Color.DarkGray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Add to basket flow controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Qty selectors
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFEEEEEE), RoundedCornerShape(24.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (buyQty > 1) buyQty-- }) {
                            Icon(Icons.Default.Remove, "less")
                        }
                        Text("$buyQty", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        IconButton(onClick = { buyQty++ }) {
                            Icon(Icons.Default.Add, "more")
                        }
                    }

                    // Big Action Button
                    Button(
                        onClick = {
                            viewModel.addProductToCart(product, selectedWeight, buyQty)
                            onNavigateToCart()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(Icons.Default.ShoppingBag, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add to Cart", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Customer reviews section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reviews & Ratings ⭐", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1B5E20))
                    TextButton(onClick = { showReviewDialogue = true }) {
                        Text("Write Review")
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(0.5.dp, Color.LightGray)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ReviewEntryRow("Rohan Sharma", 4.8, "Super fresh organic broccoli! The delivery was within 30 minutes. Exceptional crunch.")
                        Spacer(modifier = Modifier.height(10.dp))
                        ReviewEntryRow("Ananya Sen", 5.0, "The best farm-direct delivery I've had. Excellent packaging and fresh soil scent included.")
                    }
                }
            }
        }
    }

    if (showReviewDialogue) {
        Dialog(onDismissRequest = { showReviewDialogue = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Submit Product Review", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = "",
                        onValueChange = {},
                        label = { Text("Share your opinion...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showReviewDialogue = false },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Submit Review")
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewEntryRow(user: String, rate: Double, comment: String) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(user, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, null, tint = Color(0xFFFFB300), modifier = Modifier.size(12.dp))
                Text("$rate", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(comment, color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

// ==========================================
// 4. CART & PROGRESSIVE CHECKOUT SCREEN
// ==========================================
@Composable
fun CartScreen(
    viewModel: GroceryViewModel,
    onNavigateToHome: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val items by viewModel.cartItems.collectAsState()
    val addresses by viewModel.savedAddresses.collectAsState()

    val subtotal = items.sumOf { it.price * it.quantity }
    val deliveryFee = if (subtotal > 20.0 || subtotal == 0.0) 0.0 else 3.50
    val totalAmount = subtotal - viewModel.appliedDiscountValue + deliveryFee

    var selectedAddress by remember { mutableStateOf<SavedAddress?>(null) }
    var inputCoupon by remember { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf("Google Pay") }
    var selectedTimeSlot by remember { mutableStateOf("08:00 AM - 11:00 AM") }

    // On setup, default address to first saved
    LaunchedEffect(addresses) {
        if (selectedAddress == null && addresses.isNotEmpty()) {
            selectedAddress = addresses.first()
        }
    }

    Scaffold(
        topBar = {
            OptBar(
                title = "Shopping Cart",
                onBackClick = onNavigateToHome
            )
        }
    ) { innerPadding ->
        if (items.isEmpty()) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.RemoveShoppingCart, null, tint = Color.LightGray, modifier = Modifier.size(90.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Your basket is empty", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.DarkGray)
                Text("Explore wild variety of fresh organic items to fill up and get farm doorstep deliveries and coupon merits.", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onNavigateToHome,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Start Shopping Now")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Cart items list
                Card(
                    modifier = Modifier.padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Basket Items (${items.size}) 🛒", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.height(10.dp))

                        items.forEach { cartItem ->
                            CartItemRow(item = cartItem, viewModel = viewModel)
                            HorizontalDivider()
                        }
                    }
                }

                // Coupon code panel
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE8F5E9))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Apply Promo Offer 🏷️", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = inputCoupon,
                                onValueChange = { inputCoupon = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                placeholder = { Text("E.g: FRESH20", fontSize = 13.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp)
                            )
                            Button(
                                onClick = { viewModel.applyCoupon(inputCoupon, subtotal) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Apply")
                            }
                        }

                        viewModel.couponFeedback?.let {
                            Text(
                                text = it,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (it.startsWith("Error")) Color.Red else Color(0xFF2E7D32),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        // Code details helper
                        Text(
                            "Offers: Try FRESH20 (20% Off), or FARMER50 ($10 Off above $40 orders).",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }

                // Delivery address selection
                Card(
                    modifier = Modifier.padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Select Delivery Destination 📍", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.height(10.dp))

                        if (addresses.isEmpty()) {
                            Text("Please configure a saved address in your User Profile first.", color = Color.Red, fontSize = 12.sp)
                        } else {
                            addresses.forEach { addr ->
                                val isSelected = selectedAddress?.id == addr.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedAddress = addr }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = isSelected, onClick = { selectedAddress = addr })
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("${addr.label} Address", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${addr.addressLine}, ${addr.city} (${addr.zipcode})", fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }

                // Delivery date/Time picker mock
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Schedule Time Slot ⏰", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.height(10.dp))

                        val slots = listOf("08:00 AM - 11:00 AM", "12:00 PM - 03:00 PM", "05:00 PM - 08:00 PM")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            slots.forEach { slot ->
                                val isSelected = selectedTimeSlot == slot
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .background(if (isSelected) Color(0xFFE8F5E9) else Color.Transparent, shape = RoundedCornerShape(8.dp))
                                        .clickable { selectedTimeSlot = slot }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(slot.replace(" ", "\n"), fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }

                // Payment Options
                Card(
                    modifier = Modifier.padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Payment Channel 💳", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.height(10.dp))

                        val channels = listOf("Cash on Delivery", "Google Pay", "Apple Pay", "Credit/Debit Card")
                        channels.forEach { channel ->
                            val isSelected = selectedPayment == channel
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedPayment = channel }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = isSelected, onClick = { selectedPayment = channel })
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(channel, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Order summary & action checkout metrics
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                    border = BorderStroke(1.dp, Color(0xFFDCEDC8))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Order Receipts Summary", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Basket Subtotal", fontSize = 13.sp)
                            Text("$${String.format("%.2f", subtotal)}", fontSize = 13.sp)
                        }
                        if (viewModel.appliedDiscountValue > 0.0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Applied Promo (Code: ${viewModel.appliedCouponCode})", fontSize = 13.sp, color = Color(0xFF2E7D32))
                                Text("-$${String.format("%.2f", viewModel.appliedDiscountValue)}", fontSize = 13.sp, color = Color(0xFF2E7D32))
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Delivery & Packing Charge", fontSize = 13.sp)
                            Text(if (deliveryFee == 0.0) "FREE Delivery" else "$${String.format("%.2f", deliveryFee)}", fontSize = 13.sp)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Grand Total to Pay", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1B5E20))
                            Text("$${String.format("%.2f", totalAmount)}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF2E7D32))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Place Order Action Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    val locationStr = selectedAddress?.addressLine ?: ""
                    Button(
                        onClick = {
                            if (locationStr.isEmpty()) {
                                // Fallback info addresses
                                viewModel.addSavedAddress("Home", "Flat B-303, Sunrise Park, Lake Road", "Kolkata", "700029", "+91 98301 22345")
                            } else {
                                viewModel.checkoutCart(
                                    address = locationStr,
                                    paymentMethod = selectedPayment,
                                    deliveryDate = "June 10th, 2026",
                                    timeSlot = selectedTimeSlot,
                                    subtotal = subtotal,
                                    deliveryFee = deliveryFee,
                                    onSuccess = { onOrderPlaced() }
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(27.dp)
                    ) {
                        Text(
                            text = if (locationStr.isEmpty()) "Generate Standard Address First" else "Confirm & Pay $${String.format("%.2f", totalAmount)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun CartItemRow(item: CartItem, viewModel: GroceryViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = item.imageUrl,
            contentDescription = item.productName,
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(item.productName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Option: ${item.selectedWeight}", fontSize = 11.sp, color = Color.Gray)
            Text("$${String.format("%.2f", item.price)}", fontSize = 13.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
        }

        // Qty adjust
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = { viewModel.updateCartItemQuantity(item.id, item.quantity - 1) },
                modifier = Modifier
                    .size(28.dp)
                    .background(Color(0xFFEEEEEE), CircleShape)
            ) {
                Icon(Icons.Default.Remove, null, modifier = Modifier.size(14.dp))
            }

            Text("${item.quantity}", fontWeight = FontWeight.Bold, fontSize = 14.sp)

            IconButton(
                onClick = { viewModel.updateCartItemQuantity(item.id, item.quantity + 1) },
                modifier = Modifier
                    .size(28.dp)
                    .background(Color(0xFFE8F5E9), CircleShape),
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFF1B5E20))
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp))
            }
        }
    }
}

// ==========================================
// 5. ORDER CONFIRMATION PAGE
// ==========================================
@Composable
fun OrderConfirmationScreen(
    orderId: Int,
    onTrackOrder: () -> Unit,
    onBackToShopping: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(0.9f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Success",
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("KrishiBazar Order Placed! 🎉", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Thank you! Your order has been successfully logged at KrishiBazar.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Order receipt info
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("ORDER REFERENCE", fontSize = 11.sp, color = Color.Gray)
                    Text("#KB-2026-$orderId", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Packed with organic integrity. Fresh batches are loaded for delivery in 30-45 mins.", fontSize = 12.sp, color = Color.DarkGray, textAlign = TextAlign.Center)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onTrackOrder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.LocalShipping, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Track Active Delivery Status", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onBackToShopping,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Buy More Groceries", color = Color.DarkGray)
            }
        }
    }
}

// ==========================================
// 6. USER PROFILE & ADDRESSES SCREEN
// ==========================================
@Composable
fun UserProfileScreen(
    viewModel: GroceryViewModel,
    onBack: () -> Unit,
    onSwitchToDriver: () -> Unit = {}
) {
    val user by viewModel.currentUser.collectAsState()
    val addresses by viewModel.savedAddresses.collectAsState()

    var showAddAddrDialog by remember { mutableStateOf(false) }
    var label by remember { mutableStateOf("Home") }
    var line by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var zip by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            OptBar(
                title = "User Account Center",
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Profile core card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE8F5E9))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.AccountCircle,
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(user?.name ?: "Valued Patron", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                    Text(user?.email ?: "sourav@example.com", fontSize = 12.sp, color = Color.Gray)
                    Text(user?.phone ?: "+91 98765 43210", fontSize = 12.sp, color = Color.Gray)
                }
            }

            // Referral & Loyalty statistics dashboard
            Card(
                modifier = Modifier.padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CardGiftcard, null, tint = Color(0xFFFF9800))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Patron Referral Rewards", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFFEE58), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(user?.referralCode ?: "KBZR120", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Share your referral code. Each referral grants $10 instant grocery balance credit to both accounts!", fontSize = 11.sp, color = Color.Gray)
                }
            }

            // Addresses management
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saved Addresses 🪧", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1B5E20))
                IconButton(onClick = { showAddAddrDialog = true }) {
                    Icon(Icons.Default.AddLocation, "Add address", tint = MaterialTheme.colorScheme.primary)
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (addresses.isEmpty()) {
                    Text("No addresses configured. Add one to checkout cart.", color = Color.Gray, fontSize = 11.sp)
                } else {
                    addresses.forEach { addr ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE8F5E9)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (addr.label == "Home") Icons.Default.Home else Icons.Default.Business,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(addr.label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${addr.addressLine}, ${addr.city}", fontSize = 11.sp, color = Color.DarkGray)
                                        Text("Tel: ${addr.phone}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteSavedAddress(addr.id) }) {
                                    Icon(Icons.Default.Delete, "Delete Address", tint = Color.Red, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // Partner portals integration
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                border = BorderStroke(1.dp, Color(0xFFC5E1A5)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Workspace Ecosystem Portals", 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 14.sp, 
                        color = Color(0xFF1B5E20)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Switch directly to companion apps configured for your organization role of Sourav Majumdar.", 
                        fontSize = 11.sp, 
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSwitchToDriver,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.SportsMotorsports, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Delivery App", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Logout action selector
            Button(
                onClick = { viewModel.isLoggedIn = false },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Logout Account Session", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    if (showAddAddrDialog) {
        Dialog(onDismissRequest = { showAddAddrDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Add Delivery Address", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text("Label (E.g. Home, Office)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = line,
                        onValueChange = { line = it },
                        label = { Text("Flat No, Apartment Street") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("City, State") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = zip,
                        onValueChange = { zip = it },
                        label = { Text("Zipcode") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Contact Phone") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (line.isNotEmpty() && city.isNotEmpty()) {
                                viewModel.addSavedAddress(label, line, city, zip, phone)
                                showAddAddrDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Address")
                    }
                }
            }
        }
    }
}

// ==========================================
// M3 COMMON COMPONENT: TOP BAR WITH NAVIGATION
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptBar(
    title: String,
    onBackClick: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20)) },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go back",
                    tint = Color(0xFF1B5E20)
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}
