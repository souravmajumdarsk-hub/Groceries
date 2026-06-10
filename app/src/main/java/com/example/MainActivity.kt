package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.ui.screens.*
import com.example.ui.theme.KrishiBazarTheme
import com.example.ui.viewmodel.GroceryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KrishiBazarTheme {
                val viewModel: GroceryViewModel by viewModels()

                var appMode by remember { mutableStateOf<String?>(null) } // null = Space Launcher, "customer", "driver"
                var currentScreen by remember { mutableStateOf("home") } // login, home, details, cart, confirmation, tracking, chat, profile, admin, driver
                var selectedProductDirect by remember { mutableStateOf<Product?>(null) }
                var lastConfirmedOrderId by remember { mutableStateOf(1) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        bottomBar = {
                            if (appMode == "customer" && viewModel.isLoggedIn && currentScreen != "login") {
                                NavigationBar(
                                    containerColor = Color.White,
                                    tonalElevation = 8.dp
                                ) {
                                    NavigationBarItem(
                                        selected = currentScreen == "home" || currentScreen == "details",
                                        onClick = { currentScreen = "home" },
                                        icon = { Icon(Icons.Default.Home, "Shop") },
                                        label = { Text("Shop", fontSize = 10.sp) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = Color.Gray,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedTextColor = Color.Gray
                                        )
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen == "cart",
                                        onClick = { currentScreen = "cart" },
                                        icon = { Icon(Icons.Default.ShoppingCart, "Cart") },
                                        label = { Text("Cart", fontSize = 10.sp) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = Color.Gray,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedTextColor = Color.Gray
                                        )
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen == "chat",
                                        onClick = { currentScreen = "chat" },
                                        icon = { Icon(Icons.Default.AutoAwesome, "AI Assistant") },
                                        label = { Text("KrishiAI", fontSize = 10.sp) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = Color.Gray,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedTextColor = Color.Gray
                                        )
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen == "profile",
                                        onClick = { currentScreen = "profile" },
                                        icon = { Icon(Icons.Default.AccountCircle, "Profile") },
                                        label = { Text("Profile", fontSize = 10.sp) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = Color.Gray,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedTextColor = Color.Gray
                                        )
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (appMode == null) {
                                AppLauncherScreen(
                                    onSelectCustomer = {
                                        appMode = "customer"
                                        currentScreen = "home"
                                    },
                                    onSelectRider = {
                                        appMode = "driver"
                                    }
                                )
                            } else if (appMode == "driver") {
                                DeliveryPartnerScreen(
                                    viewModel = viewModel,
                                    onBack = { appMode = null },
                                    onSwitchApp = {
                                        appMode = "customer"
                                        currentScreen = "home"
                                    }
                                )
                            } else {
                                if (!viewModel.isLoggedIn) {
                                    LoginScreen(
                                        viewModel = viewModel,
                                        onLoginSuccess = { currentScreen = "home" }
                                    )
                                } else {
                                    when (currentScreen) {
                                        "home" -> CustomerHomeScreen(
                                            viewModel = viewModel,
                                            onProductSelect = { prod ->
                                                selectedProductDirect = prod
                                                currentScreen = "details"
                                            },
                                            onNavigateToChat = { currentScreen = "chat" }
                                        )

                                        "details" -> ProductDetailScreen(
                                            product = selectedProductDirect,
                                            viewModel = viewModel,
                                            onBack = { currentScreen = "home" },
                                            onNavigateToCart = { currentScreen = "cart" }
                                        )

                                        "cart" -> CartScreen(
                                            viewModel = viewModel,
                                            onNavigateToHome = { currentScreen = "home" },
                                            onOrderPlaced = {
                                                lastConfirmedOrderId = viewModel.selectedTrackingOrderId ?: 1
                                                currentScreen = "confirmation"
                                            }
                                        )

                                        "confirmation" -> OrderConfirmationScreen(
                                            orderId = lastConfirmedOrderId,
                                            onTrackOrder = { currentScreen = "tracking" },
                                            onBackToShopping = { currentScreen = "home" }
                                        )

                                        "tracking" -> OrderTrackingScreen(
                                            viewModel = viewModel,
                                            onBack = { currentScreen = "home" }
                                        )

                                        "chat" -> ChatSupportScreen(
                                            viewModel = viewModel,
                                            onBack = { currentScreen = "home" }
                                        )

                                        "profile" -> UserProfileScreen(
                                            viewModel = viewModel,
                                            onBack = { currentScreen = "home" },
                                            onSwitchToDriver = {
                                                appMode = "driver"
                                            }
                                        )

                                        "admin" -> AdminDashboardScreen(
                                            viewModel = viewModel,
                                            onBack = { currentScreen = "home" }
                                        )

                                        else -> CustomerHomeScreen(
                                            viewModel = viewModel,
                                            onProductSelect = { prod ->
                                                selectedProductDirect = prod
                                                currentScreen = "details"
                                            },
                                            onNavigateToChat = { currentScreen = "chat" }
                                        )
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

@Composable
fun AppLauncherScreen(
    onSelectCustomer: () -> Unit,
    onSelectRider: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF8)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color(0xFFD8E6D8), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Eco,
                    contentDescription = null,
                    tint = Color(0xFF1B4332),
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "KrishiBazar",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1B4332),
                letterSpacing = (-0.5).sp
            )
            Text(
                "Unified Portal & Logistics Ecosystem",
                fontSize = 13.sp,
                color = Color(0xFF6E796D),
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(36.dp))
            
            Text(
                "SELECT APPLICATION SUITE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2D6A4F),
                letterSpacing = 1.5.sp,
                modifier = Modifier.align(Alignment.Start).padding(start = 8.dp, bottom = 12.dp)
            )

            // Customer Grocery Retail App Card
            Card(
                onClick = onSelectCustomer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.5.dp, Color(0xFFEEF2EE)),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color(0xFFEBF5EB), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🥦", fontSize = 28.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "KrishiBazar Retail",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B4332)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Customer app. Browse organic greens, track grocery orders, chat with AI, and buy farm-fresh essentials.",
                            fontSize = 12.sp,
                            color = Color(0xFF6E796D),
                            lineHeight = 16.sp
                        )
                    }
                    Icon(
                        Icons.Default.ArrowForward,
                        null,
                        tint = Color(0xFF2D6A4F),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Rider/Courier App Card
            Card(
                onClick = onSelectRider,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2D6A4F)),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🛵", fontSize = 28.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "KrishiPartner Delivery",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Delivery executive app. Track assigned dispatches, route checkpoints, record visual client hand-signatures, and monitor earnings.",
                            fontSize = 12.sp,
                            color = Color(0xFFB7E4C7),
                            lineHeight = 16.sp
                        )
                    }
                    Icon(
                        Icons.Default.ArrowForward,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
            Text(
                "Internal Logistics Console v2.4 • Natural Tones Theme",
                fontSize = 11.sp,
                color = Color.LightGray,
                fontWeight = FontWeight.Normal
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
