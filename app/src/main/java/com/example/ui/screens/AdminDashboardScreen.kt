package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.OrderTrans
import com.example.data.model.Product
import com.example.ui.viewmodel.GroceryViewModel

// ==========================================
// ADMIN DASHBOARD & STATISTICS (CANVAS GRAPHS!)
// ==========================================
@Composable
fun AdminDashboardScreen(
    viewModel: GroceryViewModel,
    onBack: () -> Unit
) {
    val items by viewModel.allProducts.collectAsState()
    val orders by viewModel.allOrders.collectAsState()

    var activeTab by remember { mutableStateOf("Analytics") } // Analytics, Products, Orders

    var showAddDialog by remember { mutableStateOf(false) }

    // Forms fields
    var pName by remember { mutableStateOf("") }
    var pCategory by remember { mutableStateOf("Vegetables") }
    var pDesc by remember { mutableStateOf("") }
    var pPrice by remember { mutableStateOf("") }
    var pOrigPrice by remember { mutableStateOf("") }
    var pDiscount by remember { mutableStateOf("15") }
    var pWeight by remember { mutableStateOf("500g, 1kg") }
    var pOrganic by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            OptBar(
                title = "KrishiBazar Admin Console",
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
            // Section tabs switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Analytics", "Products", "Orders").forEach { tab ->
                    val isSelected = activeTab == tab
                    val bColor = if (isSelected) Color(0xFFE8F5E9) else Color.Transparent
                    val tColor = if (isSelected) Color(0xFF1B5E20) else Color.Gray

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(bColor)
                            .clickable { activeTab = tab }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(tab, fontWeight = FontWeight.Bold, color = tColor, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (activeTab) {
                "Analytics" -> {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        // Summary Stats Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatCard(
                                title = "Gross Revenue",
                                value = "$${String.format("%.2f", orders.sumOf { it.totalAmount })}",
                                tint = Color(0xFF1B5E20),
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                title = "Order Counts",
                                value = "${orders.size}",
                                tint = Color(0xFF00796B),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatCard(
                                title = "Catalog Items",
                                value = "${items.size}",
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                title = "Customer Growth",
                                value = "+15% YoY",
                                tint = Color(0xFF7E57C2),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Sales Progression Chart (COMPOSABLE CANVAS DRAWING!)
                        Text("Weekly Sales Analytics Progression", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White)
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                SalesAnalyticsCanvas(orders = orders)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Category share share
                        Text("Category Share Revenue Breakdown", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(120.dp)) {
                                    CategoryPieCanvas()
                                }
                                Spacer(modifier = Modifier.width(20.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LegendRow("Veggies (40%)", Color(0xFF2E7D32))
                                    LegendRow("Fruits (30%)", Color(0xFF81C784))
                                    LegendRow("Dairy (20%)", Color(0xFFFF9800))
                                    LegendRow("Others (10%)", Color(0xFFE0E0E0))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }

                "Products" -> {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Inventory Catalogs", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1B5E20))
                            Button(
                                onClick = { showAddDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.Add, null)
                                Spacer(Modifier.width(4.dp))
                                Text("New Product")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Product listings table under column
                        items.forEach { prod ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(0.5.dp, Color.LightGray),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("Category: ${prod.category} | SKU: ${prod.id}", fontSize = 11.sp, color = Color.Gray)
                                        Text("$${String.format("%.2f", prod.price)} (Orig: $${String.format("%.2f", prod.originalPrice)})", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
                                    }
                                    IconButton(onClick = { viewModel.adminDeleteProduct(prod.id) }) {
                                        Icon(Icons.Default.Delete, "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }

                "Orders" -> {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text("Active Client Purchases", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.height(12.dp))

                        if (orders.isEmpty()) {
                            Text("No client orders placed limit.", color = Color.Gray, fontSize = 12.sp)
                        } else {
                            orders.forEach { ord ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFFE8F5E9)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Ref Code: #KB-${ord.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFFFEE58), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(ord.status.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Summary: ${ord.itemsJson}", fontSize = 11.sp, color = Color.DarkGray)
                                        Text("Total to collect: $${String.format("%.2f", ord.totalAmount)} | Address: ${ord.addressLine}", fontSize = 11.sp, color = Color.Gray)

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Step Action Overrides:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)

                                        // Status steps trigger actions
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            AdminStepButton("Step Pack 📦", active = ord.status == "Confirmed") {
                                                viewModel.updateOrderDeliveryStatus(ord.id, "Packed")
                                            }
                                            AdminStepButton("Step Truck 🚚", active = ord.status == "Packed") {
                                                viewModel.updateOrderDeliveryStatus(ord.id, "Out for Delivery")
                                            }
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
    }

    // Add Product Dialog Form
    if (showAddDialog) {
        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Add Fresh Product Listing", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Product Title") }, modifier = Modifier.fillMaxWidth())

                    // Category selection dropdown mock
                    OutlinedTextField(value = pCategory, onValueChange = { pCategory = it }, label = { Text("Category (Fruits, Vegetables, etc.)") }, modifier = Modifier.fillMaxWidth())

                    OutlinedTextField(value = pDesc, onValueChange = { pDesc = it }, label = { Text("Detailed Description") }, modifier = Modifier.fillMaxWidth())

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pPrice,
                            onValueChange = { pPrice = it },
                            label = { Text("Our Price ($)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                        OutlinedTextField(
                            value = pOrigPrice,
                            onValueChange = { pOrigPrice = it },
                            label = { Text("Original ($)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }

                    OutlinedTextField(value = pWeight, onValueChange = { pWeight = it }, label = { Text("Weight Options (e.g. 500g, 1kg)") }, modifier = Modifier.fillMaxWidth())

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tagged as Certified Organic?", fontSize = 12.sp)
                        Switch(checked = pOrganic, onCheckedChange = { pOrganic = it })
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { showAddDialog = false }, modifier = Modifier.weight(1f)) {
                            Text("Discard")
                        }
                        Button(
                            onClick = {
                                val priceVal = pPrice.toDoubleOrNull() ?: 1.99
                                val origVal = pOrigPrice.toDoubleOrNull() ?: 2.49
                                val discountPercent = (((origVal - priceVal) / origVal) * 100).toInt().coerceAtLeast(0)
                                
                                viewModel.adminAddProduct(
                                    name = pName,
                                    category = pCategory,
                                    desc = pDesc,
                                    price = priceVal,
                                    origPrice = origVal,
                                    discount = discountPercent,
                                    weight = pWeight,
                                    isOrganic = pOrganic
                                )
                                showAddDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Add Item")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = tint.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = tint)
        }
    }
}

@Composable
fun AdminStepButton(label: String, active: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = active,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) Color(0xFF2E7D32) else Color.LightGray
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.height(36.dp)
    ) {
        Text(label, fontSize = 11.sp)
    }
}

@Composable
fun LegendRow(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, fontSize = 11.sp, color = Color.DarkGray)
    }
}

// Draw a simple bar chart representing sales progression
@Composable
fun SalesAnalyticsCanvas(orders: List<OrderTrans>) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Bottom baseline
        drawLine(color = Color.LightGray, start = Offset(0f, height * 0.9f), end = Offset(width, height * 0.9f))

        // Mock 6 days revenue blocks
        val daysData = listOf(140f, 220f, 180f, 320f, 260f, orders.sumOf { it.totalAmount }.toFloat().coerceAtLeast(80f))
        val maxData = daysData.maxOrNull() ?: 1f

        val barWidth = width * 0.1f
        val gap = width * 0.04f

        daysData.forEachIndexed { i, value ->
            val barHeight = (value / maxData) * (height * 0.75f)
            val left = gap + i * (barWidth + gap)
            val top = height * 0.9f - barHeight

            drawRect(
                color = Color(0xFF2E7D32),
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight)
            )

            // Draw line markers
            drawLine(
                color = Color.White,
                start = Offset(left, top),
                end = Offset(left + barWidth, top),
                strokeWidth = 2f
            )
        }
    }
}

// Draw a clean segment ring representing categories
@Composable
fun CategoryPieCanvas() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2.2f

        // Draw sectors (veg: 40% = 144dg, fruit: 30% = 108dg, dairy: 20% = 72dg, other: 10% = 36dg)
        drawArc(
            color = Color(0xFF2E7D32),
            startAngle = 0f,
            sweepAngle = 144f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2)
        )
        drawArc(
            color = Color(0xFF81C784),
            startAngle = 144f,
            sweepAngle = 108f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2)
        )
        drawArc(
            color = Color(0xFFFF9800),
            startAngle = 252f,
            sweepAngle = 72f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2)
        )
        drawArc(
            color = Color(0xFFE0E0E0),
            startAngle = 324f,
            sweepAngle = 36f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2)
        )

        // Draw central cutout for dynamic donut representation
        drawCircle(color = Color.White, radius = radius * 0.5f, center = center)
    }
}
