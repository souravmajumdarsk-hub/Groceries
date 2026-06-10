package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OrderTrans
import com.example.ui.viewmodel.GroceryViewModel

// ==========================================
// 1. ORDER TRACKING & MAP SIMULATOR SCREEN
// ==========================================
@Composable
fun OrderTrackingScreen(
    viewModel: GroceryViewModel,
    onBack: () -> Unit
) {
    val orders by viewModel.allOrders.collectAsState()
    val activeIdx = viewModel.selectedTrackingOrderId
    val activeOrder = remember(orders, activeIdx) { orders.find { it.id == activeIdx } }

    var userReviewScore by remember { mutableStateOf(5) }
    var userReviewComment by remember { mutableStateOf("") }
    var reviewSubmitted by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            OptBar(
                title = "Order Real-Time Tracker",
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        if (activeOrder == null) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PendingActions, null, tint = Color.LightGray, modifier = Modifier.size(70.dp))
                    Text("No active order currently tracked", color = Color.Gray)
                    Spacer(Modifier.height(10.dp))
                    Text("Go place an order to activate GPS simulator.", fontSize = 11.sp, color = Color.LightGray)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Tracking Status Card
                Card(
                    modifier = Modifier.padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(0.5.dp, Color.LightGray)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Tracking Order ID: #KBZR${activeOrder.id}", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(activeOrder.status.uppercase(), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF1B5E20))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Est. Doorstep Arrival: 30-45 mins", fontSize = 12.sp, color = Color.Gray)
                        Text("Delivery address: ${activeOrder.addressLine}", fontSize = 11.sp, color = Color.DarkGray)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Stepper Progress Indicators
                        StepperRow(activeStatus = activeOrder.status)
                    }
                }

                // Interactive Simulated GPS map (CUSTOM DRAWN CANVAS!)
                Text(
                    "Simulated Live Delivery Map 📍",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF1B5E20),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFC8E6C9))
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF1F8E9))) {
                        // Core Map Canvas
                        GpsMapCanvas(
                            driverLat = activeOrder.driverLat,
                            driverLng = activeOrder.driverLng,
                            isMoving = activeOrder.isDriverMoving
                        )

                        // Float card overlay info
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                                .background(Color.White.copy(alpha = 0.92f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ElectricBike, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (activeOrder.isDriverMoving) "Rider approaching (Updating coordinates...)" else "Rider arrived at doorstep!",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }

                // Assigned Delivery Staff Card
                Card(
                    modifier = Modifier.padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFFE8F5E9), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DeliveryDining, "Driver", tint = Color(0xFF1B5E20), modifier = Modifier.size(28.dp))
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(activeOrder.driverName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("KrishiBazar Certified Courier Partner", fontSize = 11.sp, color = Color.Gray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, null, tint = Color(0xFFFFB300), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("4.9 Rating", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                            }
                        }

                        // Call rider button
                        IconButton(onClick = {}, modifier = Modifier.background(Color(0xFFE8F5E9), CircleShape)) {
                            Icon(Icons.Default.Phone, "Call", tint = Color(0xFF1B5E20))
                        }
                    }
                }

                // If Delivered, allow Rating/Review
                if (activeOrder.status == "Delivered") {
                    if (activeOrder.userReviewScore > 0 || reviewSubmitted) {
                        Card(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Recommend, null, tint = Color(0xFF1B5E20), modifier = Modifier.size(40.dp))
                                Text("Feedback Submitted! Thank you.", fontWeight = FontWeight.Bold)
                                Text("We appreciate your feedback to maintain farm purity.", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    } else {
                        Card(
                            modifier = Modifier.padding(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFFFD54F))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Rate Your Grocery Delivery ⭐", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1B5E20))
                                Text("How was the freshness level and delivery process limit?", fontSize = 11.sp, color = Color.Gray)

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    (1..5).forEach { score ->
                                        val isSelected = score <= userReviewScore
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = if (isSelected) Color(0xFFFFB300) else Color.LightGray,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clickable { userReviewScore = score }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = userReviewComment,
                                    onValueChange = { userReviewComment = it },
                                    label = { Text("What did you like (or should be improved)?") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        viewModel.ratingOrderReview(activeOrder.id, userReviewScore, userReviewComment)
                                        reviewSubmitted = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Submit Feedback & Earn 20 Coins")
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

// Stepper Row displaying delivery statuses
@Composable
fun StepperRow(activeStatus: String) {
    val states = listOf("Confirmed", "Packed", "Out for Delivery", "Delivered")
    val activeStep = states.indexOf(activeStatus).coerceAtLeast(0)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        states.forEachIndexed { i, title ->
            val isPassed = i <= activeStep
            val color = if (isPassed) Color(0xFF2E7D32) else Color.LightGray
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(color, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPassed) {
                        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    } else {
                        Text("${i+1}", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    title,
                    fontSize = 9.sp,
                    fontWeight = if (isPassed) FontWeight.Bold else FontWeight.Normal,
                    color = color,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// Simulated GPS map drawing on canvas
@Composable
fun GpsMapCanvas(driverLat: Float, driverLng: Float, isMoving: Boolean) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Background grid dots
        val gridDist = 40f
        var x = 0f
        while (x < width) {
            var y = 0f
            while (y < height) {
                drawCircle(Color(0xFFC8E6C9), radius = 2f, center = Offset(x, y))
                y += gridDist
            }
            x += gridDist
        }

        // Drar some stylized intersecting roads in slate gray
        val roadStroke = Stroke(width = 32f)
        val roadColor = Color(0xFFE0E0E0)
        
        // Horizontal main street
        drawLine(color = roadColor, start = Offset(0f, height/2), end = Offset(width, height/2), strokeWidth = roadStroke.width)
        // Vertical secondary lanes
        drawLine(color = roadColor, start = Offset(width * 0.25f, 0f), end = Offset(width * 0.25f, height), strokeWidth = roadStroke.width)
        drawLine(color = roadColor, start = Offset(width * 0.75f, 0f), end = Offset(width * 0.75f, height), strokeWidth = roadStroke.width)

        // Draw some buildings / parks as green boxes
        drawRect(Color(0xFFA5D6A7), topLeft = Offset(40f, 40f), size = androidx.compose.ui.geometry.Size(width * 0.15f, height * 0.3f))
        drawRect(Color(0xFFA5D6A7), topLeft = Offset(width * 0.4f, height * 0.6f), size = androidx.compose.ui.geometry.Size(width * 0.25f, height * 0.3f))

        // Coordinates mapping (scale driver coordinates to canvas size)
        // driverLat starts around 22.5726 and approaches 22.5697. Mapping to canvas height.
        // driverLng starts around 88.3639 and approaches 88.3697. Mapping to canvas width.
        val latMin = 22.5690f
        val latMax = 22.5740f
        val lngMin = 88.3630f
        val lngMax = 88.3710f

        val mapY = height - ((driverLat - latMin) / (latMax - latMin)) * height
        val mapX = ((driverLng - lngMin) / (lngMax - lngMin)) * width

        // User Destination Marker (Home symbol at center-right)
        val destX = ((22.5697f - latMin) / (latMax - latMin)) * width // close to mapped target
        val destY = height * 0.5f // intersection of main street
        
        // Destination Aura
        drawCircle(color = Color(0xFF1B5E20).copy(alpha = 0.25f), radius = 35f, center = Offset(destX, destY))
        drawCircle(color = Color(0xFF1B5E20), radius = 10f, center = Offset(destX, destY))

        // Mapped delivery rider position
        val riderColor = if (isMoving) Color(0xFFFF9800) else Color(0xFF2E7D32)
        // Path indicator line representing road routing route
        drawLine(
            color = Color(0xFF2E7D32),
            start = Offset(mapX, mapY),
            end = Offset(destX, destY),
            strokeWidth = 4f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
        )

        // Rider Icon Indicator
        drawCircle(color = Color.White, radius = 16f, center = Offset(mapX, mapY))
        drawCircle(color = riderColor, radius = 12f, center = Offset(mapX, mapY))
    }
}

// ==========================================
// 2. AI POWERED CHAT SUPPORT SCREEN
// ==========================================
@Composable
fun ChatSupportScreen(
    viewModel: GroceryViewModel,
    onBack: () -> Unit
) {
    val messages by viewModel.chatMessages.collectAsState()
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Seed chat history initially
    LaunchedEffect(Unit) {
        if (messages.isEmpty()) {
            viewModel.resetChat()
        }
    }

    // Scroll to bottom on new chats
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            OptBar(
                title = "KrishiAI Store Assistant",
                onBackClick = onBack,
                actions = {
                    IconButton(onClick = { viewModel.resetChat() }) {
                        Icon(Icons.Default.Refresh, "Reset Chat")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFFF7FBF7))
        ) {
            // Helper top tip banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE8F5E9))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "🤖 Speaks Indian English & Hindi. Ask about discounts, organic honey, fruit freshness, etc.",
                    fontSize = 10.sp,
                    color = Color(0xFF1B5E20),
                    textAlign = TextAlign.Center
                )
            }

            // Conversations List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(messages) { msg ->
                    val isUser = msg.sender == "user"
                    val bcolor = if (isUser) Color(0xFFDCEDC8) else Color.White
                    val txtColor = if (isUser) Color(0xFF1B5E20) else Color.Black

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = bcolor),
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isUser) 12.dp else 2.dp,
                                bottomEnd = if (isUser) 2.dp else 12.dp
                            ),
                            border = if (isUser) null else BorderStroke(0.5.dp, Color.LightGray),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth(0.82f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.content,
                                    fontSize = 13.sp,
                                    color = txtColor,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }

                if (viewModel.isAiTyping) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Text(
                                "KrishiAI is typing... 🤖💨",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Bottom Input Row
            Surface(
                tonalElevation = 8.dp,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .navigationBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick tags shortcut buttons
                    IconButton(
                        onClick = {
                            inputText = "When is my delivery arriving?"
                        }
                    ) {
                        Icon(Icons.Default.HelpOutline, "Query tip", tint = MaterialTheme.colorScheme.primary)
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Ask KrishiAI support...", fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        maxLines = 3,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    IconButton(
                        onClick = {
                            if (inputText.trim().isNotEmpty()) {
                                viewModel.sendUserMessage(inputText)
                                inputText = ""
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send Message",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
