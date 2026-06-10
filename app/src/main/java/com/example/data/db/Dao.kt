package com.example.data.db

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GroceryDao {

    // --- Users ---
    @Query("SELECT * FROM users LIMIT 1")
    fun getUserFlow(): Flow<User?>

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getUserSync(): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    // --- Products ---
    @Query("SELECT * FROM products ORDER BY id DESC")
    fun getAllProductsFlow(): Flow<List<Product>>

    @Query("SELECT * FROM products ORDER BY id DESC")
    suspend fun getAllProductsSync(): List<Product>

    @Query("SELECT * FROM products WHERE category = :category")
    fun getProductsByCategory(category: String): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Int): Product?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: Int)

    // --- Cart ---
    @Query("SELECT * FROM cart_items")
    fun getCartItemsFlow(): Flow<List<CartItem>>

    @Query("SELECT * FROM cart_items")
    suspend fun getCartItemsSync(): List<CartItem>

    @Query("SELECT * FROM cart_items WHERE productId = :prodId AND selectedWeight = :weight LIMIT 1")
    suspend fun getCartItemBySpec(prodId: Int, weight: String): CartItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItem)

    @Update
    suspend fun updateCartItem(item: CartItem)

    @Delete
    suspend fun deleteCartItem(item: CartItem)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // --- Saved Addresses ---
    @Query("SELECT * FROM saved_addresses ORDER BY id DESC")
    fun getAddressesFlow(): Flow<List<SavedAddress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: SavedAddress)

    @Query("DELETE FROM saved_addresses WHERE id = :id")
    suspend fun deleteAddressById(id: Int)

    // --- Orders ---
    @Query("SELECT * FROM order_transactions ORDER BY timestamp DESC")
    fun getAllOrdersFlow(): Flow<List<OrderTrans>>

    @Query("SELECT * FROM order_transactions ORDER BY timestamp DESC")
    suspend fun getAllOrdersSync(): List<OrderTrans>

    @Query("SELECT * FROM order_transactions WHERE id = :id")
    fun getOrderByIdFlow(id: Int): Flow<OrderTrans?>

    @Query("SELECT * FROM order_transactions WHERE id = :id")
    suspend fun getOrderByIdSync(id: Int): OrderTrans?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderTrans): Long

    @Query("UPDATE order_transactions SET status = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: Int, status: String)

    @Query("UPDATE order_transactions SET driverLat = :lat, driverLng = :lng, isDriverMoving = :moving WHERE id = :id")
    suspend fun updateOrderDriverLoc(id: Int, lat: Float, lng: Float, moving: Boolean)

    @Query("UPDATE order_transactions SET userReviewScore = :score, userReviewComment = :comment WHERE id = :id")
    suspend fun updateOrderReview(id: Int, score: Int, comment: String)

    // --- Chat Support ---
    @Query("SELECT * FROM support_messages ORDER BY timestamp ASC")
    fun getSupportMessagesFlow(): Flow<List<SupportMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportMessage(msg: SupportMessage)

    @Query("DELETE FROM support_messages")
    suspend fun clearSupportHistory()
}
