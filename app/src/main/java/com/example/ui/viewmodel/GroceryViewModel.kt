package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiApiClient
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.data.repo.GroceryRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class GroceryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GroceryRepository

    // Native state indicators
    var isSeeding by mutableStateOf(false)
        private set

    init {
        val fbDao = AppDatabase.getDatabase(application).groceryDao()
        repository = GroceryRepository(fbDao)
        viewModelScope.launch {
            isSeeding = true
            repository.seedInitialDataIfRequired()
            isSeeding = false
        }
        
        // Start simulated GPS tracking updates for out-of-delivery orders
        simulateDriverGpsMovement()
    }

    // --- State Streams ---
    val currentUser = repository.userFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    val allProducts = repository.allProductsFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val cartItems = repository.cartItemsFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val savedAddresses = repository.savedAddressesFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allOrders = repository.allOrdersFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val chatMessages = repository.supportMessagesFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // --- Active App States (Mock Session) ---
    var isLoggedIn by mutableStateOf(true) // Start authenticated for smooth testing
    var currentRole by mutableStateOf("CUSTOMER") // CUSTOMER, ADMIN, DRIVER

    // Filter/Search parameters
    var searchQuery by mutableStateOf("")
    var selectedCategoryFilter by mutableStateOf("All")

    // AI recommendations state
    var aiPreferencePrompt by mutableStateOf("Fresh weight-loss diet veggies & fruits")
    private val _aiRecommendedProducts = MutableStateFlow<List<Product>>(emptyList())
    val aiRecommendedProducts: StateFlow<List<Product>> = _aiRecommendedProducts

    var isAiTyping by mutableStateOf(false)
    var isRecommendationLoading by mutableStateOf(false)

    // Cart calculations & Coupon system
    var appliedCouponCode by mutableStateOf("")
        private set
    var appliedDiscountValue by mutableStateOf(0.0)
        private set
    var couponFeedback by mutableStateOf<String?>(null)
        private set

    // Tracking Selection
    var selectedTrackingOrderId by mutableStateOf<Int?>(null)

    // Trigger AI Product Recommendation once
    fun fetchAiRecommendations() {
        viewModelScope.launch {
            isRecommendationLoading = true
            try {
                val prods = repository.getProductsSyncDirect()
                val recommended = GeminiApiClient.getAiRecommendations(aiPreferencePrompt, prods)
                _aiRecommendedProducts.value = recommended
            } catch (e: Exception) {
                // handle
            } finally {
                isRecommendationLoading = false
            }
        }
    }

    // --- Cart Actions ---
    fun addProductToCart(product: Product, selectedWeight: String, qty: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product, selectedWeight, qty)
        }
    }

    fun updateCartItemQuantity(itemId: Int, qty: Int) {
        viewModelScope.launch {
            repository.updateCartQty(itemId, qty)
        }
    }

    fun removeCartItemDirect(itemId: Int) {
        viewModelScope.launch {
            repository.removeCartItem(itemId)
        }
    }

    fun applyCoupon(code: String, subtotal: Double) {
        val uppercaseCode = code.uppercase().trim()
        if (uppercaseCode == "FRESH20") {
            appliedCouponCode = uppercaseCode
            appliedDiscountValue = subtotal * 0.20
            couponFeedback = "Promo Applied! 20% discount on entire order."
        } else if (uppercaseCode == "FARMER50") {
            if (subtotal >= 40.0) {
                appliedCouponCode = uppercaseCode
                appliedDiscountValue = 10.0 // Flat $10 off above $40
                couponFeedback = "Promo Applied! Flat $10.00 discount on super basket."
            } else {
                appliedCouponCode = ""
                appliedDiscountValue = 0.0
                couponFeedback = "Error: Order subtotal must be at least $40.00 for FLAT50."
            }
        } else {
            appliedCouponCode = ""
            appliedDiscountValue = 0.0
            couponFeedback = "Invalid coupon code. Try FRESH20"
        }
    }

    fun removeCoupon() {
        appliedCouponCode = ""
        appliedDiscountValue = 0.0
        couponFeedback = null
    }

    // --- Address Actions ---
    fun addSavedAddress(label: String, addressLine: String, city: String, zip: String, phone: String) {
        viewModelScope.launch {
            repository.saveAddress(SavedAddress(label = label, addressLine = addressLine, city = city, zipcode = zip, phone = phone))
        }
    }

    fun deleteSavedAddress(id: Int) {
        viewModelScope.launch {
            repository.deleteAddress(id)
        }
    }

    // --- Checkout - Clear Cart & Place Order ---
    fun checkoutCart(
        address: String,
        paymentMethod: String,
        deliveryDate: String,
        timeSlot: String,
        subtotal: Double,
        deliveryFee: Double,
        onSuccess: (Int) -> Unit
    ) {
        viewModelScope.launch {
            val items = cartItems.value
            if (items.isEmpty()) return@launch

            // Serialize item snapshots
            val itemSnapshots = items.joinToString("\n") { 
                "${it.productName} [${it.selectedWeight}] x ${it.quantity} @ $${String.format("%.2f", it.price)}" 
            }

            val orderId = repository.createOrder(
                items = items,
                total = (subtotal - appliedDiscountValue + deliveryFee).coerceAtLeast(0.0),
                deliveryFee = deliveryFee,
                discount = appliedDiscountValue,
                address = address,
                paymentMethod = paymentMethod,
                deliveryDate = deliveryDate,
                timeSlot = timeSlot,
                itemsJson = itemSnapshots
            )
            
            // Set for live tracking
            selectedTrackingOrderId = orderId.toInt()
            
            // Clean promo cache
            removeCoupon()
            
            onSuccess(orderId.toInt())
        }
    }

    // --- Order Updates (Admin / Driver / Delivery Actions) ---
    fun updateOrderDeliveryStatus(orderId: Int, nextStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, nextStatus)
        }
    }

    fun ratingOrderReview(orderId: Int, score: Int, comment: String) {
        viewModelScope.launch {
            repository.submitOrderReview(orderId, score, comment)
        }
    }

    // --- Support Chat Interactions ---
    fun sendUserMessage(text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            // Save user message
            repository.sendSupportMessage(SupportMessage(sender = "user", content = text))
            
            isAiTyping = true
            delay(1500) // Beautiful conversational typing timing

            // Query Gemini via REST API client
            val history = repository.supportMessagesFlow.first()
            val aiReply = GeminiApiClient.getChatResponse(text, history)
            
            repository.sendSupportMessage(SupportMessage(sender = "ai", content = aiReply))
            isAiTyping = false
        }
    }

    fun resetChat() {
        viewModelScope.launch {
            repository.purgeSupportHistory()
            repository.sendSupportMessage(SupportMessage(sender = "ai", content = "Hello! I am your KrishiBazar assistant. How can I help you with your organic fruits, vegetables, or order delivery today?"))
        }
    }

    // --- ADMIN MODULE FEATURES ---
    fun adminAddProduct(name: String, category: String, desc: String, price: Double, origPrice: Double, discount: Int, weight: String, isOrganic: Boolean) {
        viewModelScope.launch {
            val randomImg = when (category) {
                "Vegetables" -> "https://images.unsplash.com/photo-1595855759920-86582396756a?auto=format&fit=crop&w=600&q=80"
                "Fruits" -> "https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?auto=format&fit=crop&w=600&q=80"
                "Dairy" -> "https://images.unsplash.com/photo-1550583724-b2692b85b150?auto=format&fit=crop&w=600&q=80"
                "Beverages" -> "https://images.unsplash.com/photo-1525385133336-25484c54258a?auto=format&fit=crop&w=600&q=80"
                else -> "https://images.unsplash.com/photo-1587049352846-4a222e784d38?auto=format&fit=crop&w=600&q=80"
            }
            repository.addOrUpdateProduct(
                Product(
                    name = name,
                    category = category,
                    description = desc,
                    price = price,
                    originalPrice = origPrice,
                    discountPercent = discount,
                    weightOptions = weight,
                    imageUrl = randomImg,
                    stockQty = 100,
                    isOrganic = isOrganic
                )
            )
        }
    }

    fun adminDeleteProduct(id: Int) {
        viewModelScope.launch {
            repository.removeProduct(id)
        }
    }

    // --- Background Simulators ---
    private fun simulateDriverGpsMovement() {
        viewModelScope.launch {
            while (true) {
                val orders = repository.allOrdersFlow.firstOrNull() ?: emptyList()
                val activeDeliveries = orders.filter { it.status == "Out for Delivery" }

                for (ord in activeDeliveries) {
                    if (ord.isDriverMoving) {
                        // Interpolate coordinates slightly towards destination (mock client delta)
                        val targetLat = 22.5697f // Kolkata destination mock
                        val targetLng = 88.3697f
                        
                        val diffLat = targetLat - ord.driverLat
                        val diffLng = targetLng - ord.driverLng
                        
                        if (Math.abs(diffLat) > 0.0001f || Math.abs(diffLng) > 0.0001f) {
                            val nextLat = ord.driverLat + (diffLat * 0.15f)
                            val nextLng = ord.driverLng + (diffLng * 0.15f)
                            repository.updateOrderLoc(ord.id, nextLat, nextLng, true)
                        } else {
                            // Arrived! Mark Out for Delivery as Delivered automatically for beautiful UX,
                            // or keep idling near site. Let's keep driver near target.
                            repository.updateOrderLoc(ord.id, targetLat, targetLng, false)
                        }
                    }
                }
                delay(3000) // Update position coordinates periodically every 3 seconds
            }
        }
    }
}
