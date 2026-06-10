package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.OrderTrans
import com.example.data.model.SupportMessage
import com.example.ui.viewmodel.GroceryViewModel

@Composable
fun DeliveryPartnerScreen(
    viewModel: GroceryViewModel,
    onBack: () -> Unit,
    onSwitchApp: () -> Unit = {}
) {
    // Current active tab of rider app: "deliveries", "earnings", "chats", "settings"
    var activeTab by remember { mutableStateOf("deliveries") }
    val orders by viewModel.allOrders.collectAsState()
    
    // Assigned jobs (orders that are packed, out or delivered)
    val assignedJobs = remember(orders) {
        orders.filter { it.status == "Packed" || it.status == "Out for Delivery" || it.status == "Delivered" }
    }

    Scaffold(
        topBar = {
            OptBar(
                title = "KrishiPartner Logistics",
                onBackClick = onBack,
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .background(Color(0xFFE8F5E9), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).background(Color(0xFF2D6A4F), CircleShape))
                            Spacer(Modifier.width(4.dp))
                            Text("ONLINE", color = Color(0xFF1B4332), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == "deliveries",
                    onClick = { activeTab = "deliveries" },
                    icon = { Icon(Icons.Default.SportsMotorsports, "Deliveries") },
                    label = { Text("Dispatches", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2D6A4F),
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color(0xFF2D6A4F),
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "earnings",
                    onClick = { activeTab = "earnings" },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, "Earnings") },
                    label = { Text("Earnings", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2D6A4F),
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color(0xFF2D6A4F),
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "chats",
                    onClick = { activeTab = "chats" },
                    icon = { Icon(Icons.Default.QuestionAnswer, "Chats") },
                    label = { Text("Client Chat", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2D6A4F),
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color(0xFF2D6A4F),
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "settings",
                    onClick = { activeTab = "settings" },
                    icon = { Icon(Icons.Default.Tune, "Settings") },
                    label = { Text("Console", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2D6A4F),
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color(0xFF2D6A4F),
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFFF8FAF8))
        ) {
            when (activeTab) {
                "deliveries" -> RiderDeliveriesTab(viewModel = viewModel, assignedJobs = assignedJobs)
                "earnings" -> RiderEarningsTab(assignedJobs = assignedJobs)
                "chats" -> RiderChatsTab()
                "settings" -> RiderSettingsTab(onSwitchApp = onSwitchApp)
            }
        }
    }
}

// ----------------------------------------------------
// TAB 1: DISPATCHES (JOBS, SIGNATURE, DETAILED STEPS)
// ----------------------------------------------------
@Composable
fun RiderDeliveriesTab(
    viewModel: GroceryViewModel,
    assignedJobs: List<OrderTrans>
) {
    var showSignatureDialog by remember { mutableStateOf<Int?>(null) }
    var signaturePoints = remember { mutableStateListOf<Offset>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Active Hub Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEBF5EB))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Storefront,
                        "Store Hub",
                        tint = Color(0xFF1B4332),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "KrishiStore Indore-V Lake",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1B4332)
                    )
                    Text(
                        "Sector-V Depot Hub • Pickup Window Active",
                        fontSize = 11.sp,
                        color = Color(0xFF6E796D)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Assigned Shipments Queue",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color(0xFF1B4332),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        if (assignedJobs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💨", fontSize = 40.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "No packages queued for dispatch.",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                    Text(
                        "Check back soon or sync store dashboard.",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            assignedJobs.forEach { job ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFEEF2EE)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Order #KBZR-${job.id}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF1B4332)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = when (job.status) {
                                            "Delivered" -> Color(0xFFE8F5E9)
                                            "Out for Delivery" -> Color(0xFFFFF3E0)
                                            else -> Color(0xFFECEFF1)
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    job.status.uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (job.status) {
                                        "Delivered" -> Color(0xFF2E7D32)
                                        "Out for Delivery" -> Color(0xFFE65100)
                                        else -> Color(0xFF37474F)
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text("Shipment Contents:", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(job.itemsJson, fontSize = 12.sp, color = Color.DarkGray)
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text("Destination Hub Address:", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(job.addressLine, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1B4332))

                        Spacer(modifier = Modifier.height(14.dp))

                        // Live route checkpoints layout
                        Text("Navigation routing directions checklist:", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                        Row(
                            verticalAlignment = Alignment.CenterVertically, 
                            modifier = Modifier
                                .padding(vertical = 6.dp)
                                .background(Color(0xFFF8FAF8), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                                .fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Storefront, null, tint = Color(0xFF2D6A4F), modifier = Modifier.size(16.dp))
                            Text(" Pickup Depot", fontSize = 10.sp, color = Color.DarkGray)
                            Icon(Icons.Default.KeyboardArrowRight, null, tint = Color.LightGray, modifier = Modifier.size(12.dp))
                            Icon(Icons.Default.AltRoute, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Text(" Bypass V-Lake", fontSize = 10.sp, color = Color.DarkGray)
                            Icon(Icons.Default.KeyboardArrowRight, null, tint = Color.LightGray, modifier = Modifier.size(12.dp))
                            Icon(Icons.Default.Home, null, tint = Color(0xFF2D6A4F), modifier = Modifier.size(16.dp))
                            Text(" Patron Doorstep", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D6A4F))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Actions based on work status
                        when (job.status) {
                            "Packed" -> {
                                Button(
                                    onClick = { viewModel.updateOrderDeliveryStatus(job.id, "Out for Delivery") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F)),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.ElectricBike, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Commence Delivery Route", fontWeight = FontWeight.Bold)
                                }
                            }
                            "Out for Delivery" -> {
                                Button(
                                    onClick = {
                                        signaturePoints.clear()
                                        showSignatureDialog = job.id
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.DriveFileRenameOutline, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Verify Dropped & Get Signature", fontWeight = FontWeight.Bold)
                                }
                            }
                            "Delivered" -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2D6A4F), modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "Delivered • Hand-signed Receipt Saved",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color(0xFF2D6A4F)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    // Signature Pad Dialogue box Overlay
    showSignatureDialog?.let { jobId ->
        Dialog(onDismissRequest = { showSignatureDialog = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Handheld Signature Pad", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1B4332))
                    Text("Collect patron signature below to verify package delivery receipt.", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 4.dp))

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .background(Color(0xFFF5F5F5), RoundedCornerShape(16.dp))
                            .border(1.5.dp, Color(0xFFD8E6D8), RoundedCornerShape(16.dp))
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    signaturePoints.add(change.position)
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            signaturePoints.forEach { point ->
                                drawCircle(color = Color(0xFF1B4332), radius = 5f, center = point)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp), 
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { signaturePoints.clear() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Clear", color = Color.Gray)
                        }
                        Button(
                            onClick = {
                                viewModel.updateOrderDeliveryStatus(jobId, "Delivered")
                                showSignatureDialog = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("Confirm Delivered", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// TAB 2: COURIER EARNINGS LEDGER & STATUS
// ----------------------------------------------------
@Composable
fun RiderEarningsTab(assignedJobs: List<OrderTrans>) {
    val completedCount = assignedJobs.count { it.status == "Delivered" }
    
    // Dynamic payments calculations
    val standardPay = completedCount * 12.50
    val activeTips = completedCount * 3.00
    val peakSurge = if (completedCount > 0) 5.00 else 0.0
    val grossEarnings = standardPay + activeTips + peakSurge

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "Account Ledger Balance",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color(0xFF1B4332)
        )
        Text(
            "Courier Partner: Sourav Majumdar • ID #RIDER-509",
            fontSize = 11.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Balance Summary Hero Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2D6A4F)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    "TOTAL PENDING PAYOUT",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB7E4C7),
                    letterSpacing = 1.sp
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Text(
                        "$${String.format("%.2f", grossEarnings)}",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "gross sum",
                        fontSize = 12.sp,
                        color = Color(0xFFB7E4C7)
                    )
                }
                Text(
                    "Next auto-transfer scheduled: Saturday 00:00 UTC",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Standard Drops", fontSize = 10.sp, color = Color(0xFFB7E4C7))
                        Text("$${String.format("%.2f", standardPay)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column {
                        Text("Client Tips", fontSize = 10.sp, color = Color(0xFFB7E4C7))
                        Text("$${String.format("%.2f", activeTips)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column {
                        Text("Surges & Peaks", fontSize = 10.sp, color = Color(0xFFB7E4C7))
                        Text("$${String.format("%.2f", peakSurge)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // incentives card
        Text(
            "Active Fleet Incentives Programs",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color(0xFF1B4332),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEF2EE)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Milestone 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Eco EV Rider Milestone", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1B4332))
                        Text("Complete 5 green deliveries using Mahindra Treo EV.", fontSize = 11.sp, color = Color.Gray)
                    }
                    Text("+$5.00 Bonus", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color(0xFF2D6A4F))
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (completedCount / 5f).coerceAtMost(1f) },
                    color = Color(0xFF2D6A4F),
                    trackColor = Color(0xFFEBF5EB),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$completedCount / 5 Done", fontSize = 9.sp, color = Color.Gray)
                    Text(if (completedCount >= 5) "Unlocked" else "In Progress", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D6A4F))
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFFEEF2EE))
                Spacer(modifier = Modifier.height(12.dp))

                // Rain surge alert banner
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFF9C4), CircleShape)
                            .padding(8.dp)
                    ) {
                        Icon(Icons.Default.LightMode, null, tint = Color(0xFFFBC02D), modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Peak Zone Surge Active (Lake District)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5D4037))
                        Text("Earn extra $1.50 per verified dropoff in sector grid 452.", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ----------------------------------------------------
// TAB 3: CLIENT COORDINATION CHAT WORKSPACE (SIMULATED)
// ----------------------------------------------------
@Composable
fun RiderChatsTab() {
    val listState = rememberLazyListState()

    // Standalone rider coordination chat simulation log
    val riderChatLogs = remember {
        mutableStateListOf(
            SupportMessage(id = 1, sender = "user", content = "Hello! Please drop the organic box at my balcony gate if possible.", timestamp = System.currentTimeMillis() - 10000),
            SupportMessage(id = 2, sender = "rider", content = "Sure thing! Underway with your farm-fresh items right now.", timestamp = System.currentTimeMillis() - 5000)
        )
    }

    var isPatronReplying by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // Predefined quick reply buttons
    val cannedMessages = listOf(
        "I have officially arrived at your main sector gate.",
        "Your dairy & fresh veggies have been placed inside the door locker box.",
        "I am outside your doorstep! Please come collect your items."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7FBF7))
    ) {
        // Chat target header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(0.5.dp, Color(0xFFEEF2EE))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFE8F5E9), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🧑", fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Patron: Sourav Majumdar (Client)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Order #KBZR-102 • Active Delivery Chat", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        // Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(riderChatLogs) { msg ->
                val isRider = msg.sender == "rider"
                val containerColor = if (isRider) Color(0xFFDCEDC8) else Color.White
                val textColor = if (isRider) Color(0xFF1B5E20) else Color.Black
                val align = if (isRider) Alignment.End else Alignment.Start

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = align
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (isRider) 12.dp else 2.dp,
                            bottomEnd = if (isRider) 2.dp else 12.dp
                        ),
                        border = if (isRider) null else BorderStroke(0.5.dp, Color.LightGray),
                        modifier = Modifier.widthIn(max = 260.dp)
                    ) {
                        Text(
                            text = msg.content,
                            fontSize = 13.sp,
                            color = textColor,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text(
                        text = if (isRider) "Rider Sent" else "Customer Sent",
                        fontSize = 9.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                    )
                }
            }

            if (isPatronReplying) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp, color = Color(0xFF2D6A4F))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Customer is writing a message...",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Quick Reply Canned Messages Selector Panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .topBorder(1.dp, color = Color(0xFFEEF2EE))
                .padding(12.dp)
        ) {
            Column {
                Text(
                    "QUICK DISPATCH TEXT TEMPLATES",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cannedMessages.forEach { text ->
                        Card(
                            onClick = {
                                if (isPatronReplying) return@Card
                                // Add rider's message
                                riderChatLogs.add(SupportMessage(sender = "rider", content = text))
                                
                                // Trigger automated customer response
                                isPatronReplying = true
                                val actionReply = when {
                                    text.contains("gate") -> "Alright! I will instruct security to let your EV in. Please drive slowly."
                                    text.contains("placed") -> "Perfect! Thank you so much for putting them inside the secure locker."
                                    else -> "Excellent! I am coming down right now to collect them."
                                }
                                
                                // Wait 1.5 seconds type simulation
                                val nextMsg = SupportMessage(sender = "user", content = actionReply)
                                val timerTask = Runnable {
                                    riderChatLogs.add(nextMsg)
                                    isPatronReplying = false
                                }
                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(timerTask, 1800)
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFD8E6D8)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFBFDFB)),
                            modifier = Modifier.width(220.dp)
                        ) {
                            Text(
                                text = text,
                                fontSize = 11.sp,
                                color = Color(0xFF1B4332),
                                maxLines = 2,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.topBorder(t: Dp, color: Color) = this.drawBehind {
    drawLine(
        color = color,
        start = Offset(0f, 0f),
        end = Offset(size.width, 0f),
        strokeWidth = t.toPx()
    )
}

// ----------------------------------------------------
// TAB 4: COURIER FLEET CONTROLLER & LOG OUT MODE SWITCH
// ----------------------------------------------------
@Composable
fun RiderSettingsTab(onSwitchApp: () -> Unit) {
    var onlineStatus by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Driver details
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(20.dp))
                .border(BorderStroke(1.dp, Color(0xFFEEF2EE)), RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    Icons.Default.AccountCircle,
                    null,
                    tint = Color(0xFF2D6A4F),
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Sourav Majumdar", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1B4332))
                Text("Shift Rank: Elite Gold Courier Partner", fontSize = 11.sp, color = Color.Gray)
                Text("ID: #KBZR-COURIER-509", fontSize = 10.sp, color = Color.LightGray)

                Spacer(modifier = Modifier.height(16.dp))
                
                // Shift toggler
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAF8), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (onlineStatus) "ACTIVE LOGISTICS DUTY" else "OFF-DUTY STANDBY",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (onlineStatus) Color(0xFF2E7D32) else Color.Gray
                    )
                    Switch(
                        checked = onlineStatus,
                        onCheckedChange = { onlineStatus = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF2D6A4F))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // EV stats
        Text("Active Vehicle Registry", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1B4332), modifier = Modifier.padding(bottom = 8.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEF2EE)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🔋", fontSize = 20.sp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Mahindra Treo EV Cargo", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("License Plate: MP-09-EV-1845", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                    Text("Charge: 82%", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF2D6A4F))
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { 0.82f },
                    color = Color(0xFF2D6A4F),
                    trackColor = Color(0xFFECEFF1),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
                Text("Estimated operational range leftover: 94 km", fontSize = 9.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Return to Shopping App trigger
        Button(
            onClick = onSwitchApp,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.Default.SwapHoriz, null)
            Spacer(Modifier.width(8.dp))
            Text("Switch to Shopping Retail App", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
