package com.example.data.repo

import com.example.data.db.GroceryDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GroceryRepository(private val dao: GroceryDao) {

    val userFlow: Flow<User?> = dao.getUserFlow()
    val allProductsFlow: Flow<List<Product>> = dao.getAllProductsFlow()
    val cartItemsFlow: Flow<List<CartItem>> = dao.getCartItemsFlow()
    val savedAddressesFlow: Flow<List<SavedAddress>> = dao.getAddressesFlow()
    val allOrdersFlow: Flow<List<OrderTrans>> = dao.getAllOrdersFlow()
    val supportMessagesFlow: Flow<List<SupportMessage>> = dao.getSupportMessagesFlow()

    fun getOrderById(id: Int): Flow<OrderTrans?> = dao.getOrderByIdFlow(id)

    suspend fun getActiveUser(): User? = dao.getUserSync()

    suspend fun registerOrUpdateUser(user: User) {
        dao.insertUser(user)
    }

    // --- Seeding Data ---
    suspend fun getProductsSyncDirect(): List<Product> = dao.getAllProductsSync()

    suspend fun seedInitialDataIfRequired() {
        val existing = dao.getAllProductsSync()
        if (existing.isNotEmpty()) return

        // Create default user profile if none exists
        if (dao.getUserSync() == null) {
            dao.insertUser(
                User(
                    id = 1,
                    name = "Sourav Majumdar",
                    email = "souravmajumdarsk@gmail.com",
                    phone = "+91 98765 43210",
                    referralCode = "KRISHI2026",
                    loyaltyPoints = 320
                )
            )
        }

        // Setup default saved addresses
        dao.insertAddress(
            SavedAddress(
                id = 1,
                label = "Home",
                addressLine = "Flat 4B, Greenview Apartments, Lake Road",
                city = "Kolkata",
                zipcode = "700029",
                phone = "+91 98765 43210"
            )
        )
        dao.insertAddress(
            SavedAddress(
                id = 2,
                label = "Office",
                addressLine = "Tower-II, Infinity Benchmark, Sector V",
                city = "Kolkata",
                zipcode = "700091",
                phone = "+91 98765 11111"
            )
        )

        // Add 24 beautifully structured farm-fresh products!
        val itemsToSeed = listOf(
            // --- Vegetables (6) ---
            Product(
                name = "Organic Broccoli",
                category = "Vegetables",
                description = "Farm-grown, crisp organic broccoli heads rich in Vitamin C, potassium, and beneficial fibers. Free from chemical pesticides, freshly harvested.",
                price = 4.50,
                originalPrice = 5.50,
                discountPercent = 18,
                weightOptions = "250g, 500g, 1kg",
                imageUrl = "https://images.unsplash.com/photo-1515002246390-7bf7e8f87b54?auto=format&fit=crop&w=600&q=80",
                stockQty = 45,
                isOrganic = true
            ),
            Product(
                name = "Fresh Red Tomatoes",
                category = "Vegetables",
                description = "Plump, vine-ripened red tomatoes. Perfect for rich salads, tangy purees, and healthy home-cooked curries.",
                price = 2.20,
                originalPrice = 2.90,
                discountPercent = 24,
                weightOptions = "500g, 1kg, 2kg",
                imageUrl = "https://images.unsplash.com/photo-1595855759920-86582396756a?auto=format&fit=crop&w=600&q=80",
                stockQty = 120,
                isOrganic = false
            ),
            Product(
                name = "Farm Spinach (Palak)",
                category = "Vegetables",
                description = "Crisp, nutrient-dense green spinach leaves sourced from organic family farms. Ideal for iron-rich green smoothies or creamy palak paneer.",
                price = 1.80,
                originalPrice = 2.20,
                discountPercent = 18,
                weightOptions = "250g, 500g",
                imageUrl = "https://images.unsplash.com/photo-1576045057995-568f588f82fb?auto=format&fit=crop&w=600&q=80",
                stockQty = 30,
                isOrganic = true
            ),
            Product(
                name = "Golden Potatoes",
                category = "Vegetables",
                description = "Nutritious, earthy and starchy golden skin potatoes sourced directly from organic hill slopes. Excellent for baking, roasting, or mashing.",
                price = 1.50,
                originalPrice = 1.90,
                discountPercent = 21,
                weightOptions = "1kg, 2kg, 5kg",
                imageUrl = "https://images.unsplash.com/photo-1518977676601-b53f82aba655?auto=format&fit=crop&w=600&q=80",
                stockQty = 200,
                isOrganic = false
            ),
            Product(
                name = "Crunchy Carrots",
                category = "Vegetables",
                description = "Sweet, vibrant orange carrots harvested freshly at dawn. Packed with Beta-Carotene for superior vision coverage.",
                price = 2.00,
                originalPrice = 2.50,
                discountPercent = 20,
                weightOptions = "500g, 1kg",
                imageUrl = "https://images.unsplash.com/photo-1444312645910-ffa97365665d?auto=format&fit=crop&w=600&q=80",
                stockQty = 80,
                isOrganic = true
            ),
            Product(
                name = "Red Onions",
                category = "Vegetables",
                description = "Bold, pungent and layered fresh red onions. Perfect as a base for almost all Indian and global gourmet cooking.",
                price = 1.60,
                originalPrice = 2.40,
                discountPercent = 33,
                weightOptions = "1kg, 2kg, 5kg",
                imageUrl = "https://images.unsplash.com/photo-1508747703725-719777637510?auto=format&fit=crop&w=600&q=80",
                stockQty = 150,
                isOrganic = false
            ),

            // --- Fruits (6) ---
            Product(
                name = "Kashmiri Red Apples",
                category = "Fruits",
                description = "Gorgeously crisp, sweet, and delightfully juicy red apples imported directly from orchards of Srinagar valley. Keep doctor visits away!",
                price = 5.90,
                originalPrice = 7.50,
                discountPercent = 21,
                weightOptions = "500g, 1kg, 2kg",
                imageUrl = "https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?auto=format&fit=crop&w=600&q=80",
                stockQty = 60,
                isOrganic = false
            ),
            Product(
                name = "Organic Bananas",
                category = "Fruits",
                description = "Perfectly curved, energy-packed yellow bananas loaded with potassium and fibers. Hand-picked at biological maturity.",
                price = 1.90,
                originalPrice = 2.50,
                discountPercent = 24,
                weightOptions = "1 Dozen, 6 Units",
                imageUrl = "https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?auto=format&fit=crop&w=600&q=80",
                stockQty = 90,
                isOrganic = true
            ),
            Product(
                name = "Sweet Seedless Grapes",
                category = "Fruits",
                description = "Vibrant, green seedless table grapes offering an instantly crisp bursts of refreshing hydration and natural fruit sugars.",
                price = 4.20,
                originalPrice = 5.00,
                discountPercent = 16,
                weightOptions = "500g, 1kg",
                imageUrl = "https://images.unsplash.com/photo-1537640538966-79f369143f8f?auto=format&fit=crop&w=600&q=80",
                stockQty = 40,
                isOrganic = false
            ),
            Product(
                name = "Golden Honey Papaya",
                category = "Fruits",
                description = "Delicious, smooth orange flesh papaya. Exceptionally sweet taste and packed with active papain enzymes for optimal gut health.",
                price = 3.00,
                originalPrice = 3.80,
                discountPercent = 21,
                weightOptions = "1 Unit (approx 1.2kg)",
                imageUrl = "https://images.unsplash.com/photo-1526470608268-f674ce90ebd4?auto=format&fit=crop&w=600&q=80",
                stockQty = 24,
                isOrganic = true
            ),
            Product(
                name = "Sweet Nagpur Oranges",
                category = "Fruits",
                description = "Juicy, easy-peeling golden citrus oranges harvested directly from Nagpur orchards. Bursting with vitamin-C boosters.",
                price = 3.50,
                originalPrice = 4.50,
                discountPercent = 22,
                weightOptions = "1kg, 2kg",
                imageUrl = "https://images.unsplash.com/photo-1582979512210-99b6a53386f9?auto=format&fit=crop&w=600&q=80",
                stockQty = 75,
                isOrganic = false
            ),
            Product(
                name = "Organic Avocado",
                category = "Fruits",
                description = "Buttery, smooth and nutrient-dense Haas avocados. Perfectly ripe and ready for gourmet guacamole or breakfast toasts.",
                price = 6.00,
                originalPrice = 8.00,
                discountPercent = 25,
                weightOptions = "2 Units, 4 Units",
                imageUrl = "https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?auto=format&fit=crop&w=600&q=80",
                stockQty = 18,
                isOrganic = true
            ),

            // --- Dairy (3) ---
            Product(
                name = "Pure Farm Cow Milk (1L)",
                category = "Dairy",
                description = "Homogenized, pasteurized absolute pure cow milk processed under extreme hygiene standards. Creamy and calcium-rich.",
                price = 1.99,
                originalPrice = 2.49,
                discountPercent = 20,
                weightOptions = "1 Packet, 2 Packets, 4 Packets",
                imageUrl = "https://images.unsplash.com/photo-1550583724-b2692b85b150?auto=format&fit=crop&w=600&q=80",
                stockQty = 110,
                isOrganic = false
            ),
            Product(
                name = "Fresh Cottage Cheese (Paneer)",
                category = "Dairy",
                description = "Super soft, moist, pressed cottage paneer cubes. High in protein, perfect for dynamic grilling and kitchen cooking.",
                price = 3.80,
                originalPrice = 4.50,
                discountPercent = 15,
                weightOptions = "200g, 500g",
                imageUrl = "https://images.unsplash.com/photo-1631451095765-2c91616fc9e6?auto=format&fit=crop&w=600&q=80",
                stockQty = 40,
                isOrganic = false
            ),
            Product(
                name = "A2 Cow Desi Ghee",
                category = "Dairy",
                description = "Pure traditional hand-churned A2 desi cow ghee crafted using the ancient Bilona method. Highly aromatic and digestive.",
                price = 14.50,
                originalPrice = 18.00,
                discountPercent = 19,
                weightOptions = "500ml, 1L",
                imageUrl = "https://images.unsplash.com/photo-1589733901241-5e514f26b43f?auto=format&fit=crop&w=600&q=80",
                stockQty = 35,
                isOrganic = true
            ),

            // --- Beverages (2) ---
            Product(
                name = "Tender Coconut Water",
                category = "Beverages",
                description = "Nature's premier isotonic electrolyte drink. Super hydrating, refreshing, and clean from pesticide trails.",
                price = 2.50,
                originalPrice = 3.00,
                discountPercent = 16,
                weightOptions = "1 Unit, 3 Units, 6 Units",
                imageUrl = "https://images.unsplash.com/photo-1525385133336-25484c54258a?auto=format&fit=crop&w=600&q=80",
                stockQty = 50,
                isOrganic = true
            ),
            Product(
                name = "Premium Ginger Lemon Tea",
                category = "Beverages",
                description = "Organic lemon peel and dried ginger root flakes, perfectly blended to generate immediate immunity booster cups.",
                price = 4.80,
                originalPrice = 6.00,
                discountPercent = 20,
                weightOptions = "100g, 250g",
                imageUrl = "https://images.unsplash.com/photo-1576092768241-dec231879fc3?auto=format&fit=crop&w=600&q=80",
                stockQty = 28,
                isOrganic = true
            ),

            // --- Bakery (2) ---
            Product(
                name = "Multigrain Brown Bread",
                category = "Bakery",
                description = "Spelt, oat, flax, and millet seeds nested inside a slow-baked brown wheat bread loaf. Extremely healthy for daily fiber requirements.",
                price = 2.40,
                originalPrice = 3.00,
                discountPercent = 20,
                weightOptions = "400g Loaf",
                imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=600&q=80",
                stockQty = 50,
                isOrganic = false
            ),
            Product(
                name = "Oatmeal Raisin Cookies",
                category = "Bakery",
                description = "Hearty rolled oats with plump, sweet black raisins baked to absolute chewy perfection. Sweetened naturally.",
                price = 3.99,
                originalPrice = 4.99,
                discountPercent = 20,
                weightOptions = "200g, 400g",
                imageUrl = "https://images.unsplash.com/photo-1499636136210-6f4ee915583e?auto=format&fit=crop&w=600&q=80",
                stockQty = 30,
                isOrganic = true
            ),

            // --- Snacks (2) ---
            Product(
                name = "Roasted Salted Almonds",
                category = "Snacks",
                description = "Premium hand-sorted California almonds lightly roasted with dynamic pink Himalayan salt crystals. High protein energy snack.",
                price = 8.50,
                originalPrice = 11.00,
                discountPercent = 22,
                weightOptions = "100g, 250g, 500g",
                imageUrl = "https://images.unsplash.com/photo-1508061253366-f7da158b6d96?auto=format&fit=crop&w=600&q=80",
                stockQty = 55,
                isOrganic = false
            ),

            // --- Organic Products (2) ---
            Product(
                name = "Raw Wildflower Honey",
                category = "Organic Products",
                description = "Unprocessed, unfiltered natural honey drawn from forest wildflower bee hives. Rich, dense, and absolute pure enzyme booster.",
                price = 7.90,
                originalPrice = 9.90,
                discountPercent = 20,
                weightOptions = "250g, 500g",
                imageUrl = "https://images.unsplash.com/photo-1587049352846-4a222e784d38?auto=format&fit=crop&w=600&q=80",
                stockQty = 30,
                isOrganic = true
            ),

            // --- Household Items (2) ---
            Product(
                name = "Eco Biodegradable Handwash",
                category = "Household Items",
                description = "Zero toxins handwash infused with sweet lime and aloe vera essential oil extracts. Completely soft on hands, safe for kids.",
                price = 3.40,
                originalPrice = 4.25,
                discountPercent = 20,
                weightOptions = "250ml, 500ml Refill",
                imageUrl = "https://images.unsplash.com/photo-1603561596112-0a132b757442?auto=format&fit=crop&w=600&q=80",
                stockQty = 40,
                isOrganic = false
            )
        )

        for (item in itemsToSeed) {
            dao.insertProduct(item)
        }
    }

    // --- Product Actions (Admin & Core) ---
    suspend fun addOrUpdateProduct(product: Product) {
        dao.insertProduct(product)
    }

    suspend fun removeProduct(id: Int) {
        dao.deleteProductById(id)
    }

    // --- Cart Actions ---
    suspend fun addToCart(product: Product, selectedWeight: String, qty: Int) {
        val existing = dao.getCartItemBySpec(product.id, selectedWeight)
        if (existing != null) {
            val updated = existing.copy(quantity = existing.quantity + qty)
            dao.insertCartItem(updated)
        } else {
            val newItem = CartItem(
                productId = product.id,
                productName = product.name,
                category = product.category,
                price = product.price,
                imageUrl = product.imageUrl,
                selectedWeight = selectedWeight,
                quantity = qty
            )
            dao.insertCartItem(newItem)
        }
    }

    suspend fun updateCartQty(itemId: Int, quantity: Int) {
        if (quantity <= 0) {
            // Remove
            val items = dao.getCartItemsSync()
            val item = items.find { it.id == itemId }
            if (item != null) dao.deleteCartItem(item)
        } else {
            val items = dao.getCartItemsSync()
            val item = items.find { it.id == itemId }
            if (item != null) {
                dao.insertCartItem(item.copy(quantity = quantity))
            }
        }
    }

    suspend fun removeCartItem(itemId: Int) {
        val items = dao.getCartItemsSync()
        val item = items.find { it.id == itemId }
        if (item != null) {
            dao.deleteCartItem(item)
        }
    }

    // --- Order Actions ---
    suspend fun createOrder(
        items: List<CartItem>,
        total: Double,
        deliveryFee: Double,
        discount: Double,
        address: String,
        paymentMethod: String,
        deliveryDate: String,
        timeSlot: String,
        itemsJson: String
    ): Long {
        val order = OrderTrans(
            itemsJson = itemsJson,
            totalAmount = total,
            deliveryFee = deliveryFee,
            discountApplied = discount,
            addressLine = address,
            paymentMethod = paymentMethod,
            status = "Confirmed",
            deliveryDate = deliveryDate,
            deliveryTimeSlot = timeSlot,
            driverName = "Sourav Majumdar",
            driverPhone = "+91 91234 56789",
            driverLat = 22.5726f,
            driverLng = 88.3639f,
            isDriverMoving = true
        )
        val orderId = dao.insertOrder(order)
        // Clear Cart
        dao.clearCart()

        // Award dynamic loyalty coins (10% of order total, e.g.)
        val user = dao.getUserSync()
        if (user != null) {
            val additionalPoints = (total * 10).toInt()
            dao.insertUser(user.copy(loyaltyPoints = user.loyaltyPoints + additionalPoints))
        }

        return orderId
    }

    suspend fun updateOrderStatus(orderId: Int, status: String) {
        dao.updateOrderStatus(orderId, status)
    }

    suspend fun updateOrderLoc(orderId: Int, lat: Float, lng: Float, moving: Boolean) {
        dao.updateOrderDriverLoc(orderId, lat, lng, moving)
    }

    suspend fun submitOrderReview(orderId: Int, score: Int, comment: String) {
        dao.updateOrderReview(orderId, score, comment)
    }

    // --- Saved Address ---
    suspend fun saveAddress(address: SavedAddress) {
        dao.insertAddress(address)
    }

    suspend fun deleteAddress(id: Int) {
        dao.deleteAddressById(id)
    }

    // --- Chat Support ---
    suspend fun sendSupportMessage(msg: SupportMessage) {
        dao.insertSupportMessage(msg)
    }

    suspend fun purgeSupportHistory() {
        dao.clearSupportHistory()
    }
}
