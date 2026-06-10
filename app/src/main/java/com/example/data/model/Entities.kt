package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val email: String,
    val phone: String,
    val referralCode: String = "KBZR100",
    val loyaltyPoints: Int = 250
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // Vegetables, Fruits, Dairy, Beverages, Bakery, Snacks, Organic, Household
    val description: String,
    val price: Double,
    val originalPrice: Double,
    val discountPercent: Int,
    val weightOptions: String, // Comma separated: "250g, 500g, 1kg"
    val imageUrl: String,
    val stockQty: Int,
    val ratingsCount: Int = 5,
    val ratingSum: Double = 23.5, // average ~4.7
    val isOrganic: Boolean = false
) {
    val averageRating: Double
        get() = if (ratingsCount == 0) 0.0 else ratingSum / ratingsCount
}

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val productName: String,
    val category: String,
    val price: Double,
    val imageUrl: String,
    val selectedWeight: String,
    val quantity: Int
)

@Entity(tableName = "saved_addresses")
data class SavedAddress(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String, // Home, Office, Farm, Other
    val addressLine: String,
    val city: String,
    val zipcode: String,
    val phone: String
)

@Entity(tableName = "order_transactions")
data class OrderTrans(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val itemsJson: String, // Serialized list of purchased products
    val totalAmount: Double,
    val deliveryFee: Double,
    val discountApplied: Double = 0.0,
    val addressLine: String,
    val paymentMethod: String, // Google Pay, Apple Pay, Card, COD, PayPal
    val status: String, // Confirmed, Packed, Out for Delivery, Delivered
    val deliveryDate: String,
    val deliveryTimeSlot: String,
    val driverName: String = "Sourav Majumdar",
    val driverPhone: String = "+1 (555) 482-9901",
    val driverLat: Float = 22.5726f, // Animated coordinate base
    val driverLng: Float = 88.3639f,
    val isDriverMoving: Boolean = true,
    val userReviewScore: Int = 0, // 0 means unreviewed
    val userReviewComment: String = ""
)

@Entity(tableName = "support_messages")
data class SupportMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "user" or "ai"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
