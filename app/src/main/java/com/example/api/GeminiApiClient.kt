package com.example.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

// --- Gemini Request & Response Models (Moshi format) ---

data class Part(val text: String? = null)
data class Content(val parts: List<Part>)

data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

data class Candidate(val content: Content)
data class GenerateContentResponse(val candidates: List<Candidate>?)

// --- Gemini API Retrofit Service ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiApiClient {
    private const val TAG = "GeminiApiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }

    /**
     * Call the Gemini API to get chat support assistance responses.
     */
    suspend fun getChatResponse(userQuery: String, chatHistory: List<com.example.data.model.SupportMessage>): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key is not set, using smart fallback replies.")
            return@withContext getLocalFallbackReply(userQuery)
        }

        // Build simple conversational structure from history
        val contents = mutableListOf<Content>()
        for (msg in chatHistory.takeLast(6)) {
            contents.add(Content(parts = listOf(Part(text = "${if (msg.sender == "user") "Customer: " else "Assistant: "}${msg.content}"))))
        }
        contents.add(Content(parts = listOf(Part(text = "Customer: $userQuery"))))

        val sysInstruction = Content(parts = listOf(Part(
            text = "You are the KrishiBazar AI assistant. Keep responses sweet, helpful, and concise (under 3 sentences). " +
                   "Assist with delivery times, organic vegetables, farm sources, or help placing orders. " +
                   "If they ask where items are from, tell them they come directly from our organic farmers in India."
        )))

        val request = GenerateContentRequest(contents = contents, systemInstruction = sysInstruction)

        try {
            val response = service.generateContent(apiKey, request)
            val output = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            output?.trim() ?: getLocalFallbackReply(userQuery)
        } catch (e: Exception) {
            Log.e(TAG, "Error querying Gemini API", e)
            getLocalFallbackReply(userQuery)
        }
    }

    /**
     * Request AI product recommendations based on tags or preferences.
     */
    suspend fun getAiRecommendations(preferences: String, availableProducts: List<Product>): List<Product> = withContext(Dispatchers.IO) {
        if (availableProducts.isEmpty()) return@withContext emptyList()

        val apiKey = BuildConfig.GEMINI_API_KEY
        val catalogString = availableProducts.joinToString("\n") { "- ID ${it.id}: ${it.name} (${it.category}), Price: $${it.price}" }

        val systemPrompt = "You are a smart catalog system. Given user food preferences/diet, respond ONLY with a comma-separated list of product IDs from the catalog that fit best. Max 4 items. No explain."
        val userPrompt = "Preferences: $preferences\n\nCatalog:\n$catalogString"

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = userPrompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        val fallbackList = availableProducts.filter { it.isOrganic || it.category == "Fruits" || it.category == "Vegetables" }.take(4)

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            return@withContext fallbackList
        }

        try {
            val response = service.generateContent(apiKey, request)
            val outputText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            val matchedIds = outputText.split(",")
                .mapNotNull { it.trim().filter { char -> char.isDigit() }.toIntOrNull() }
                
            val recommended = availableProducts.filter { it.id in matchedIds }
            if (recommended.isEmpty()) fallbackList else recommended
        } catch (e: Exception) {
            Log.e(TAG, "Error querying Gemini for recommendations", e)
            fallbackList
        }
    }

    private fun getLocalFallbackReply(query: String): String {
        val q = query.lowercase()
        return when {
            q.contains("hello") || q.contains("hi") -> "Hello there! Welcome to KrishiBazar Support. How can we help you get fresh daily essentials today?"
            q.contains("delivery") || q.contains("time") -> "Our standard delivery takes 30-45 minutes from our nearest micro-warehouse. Farm-direct fresh batches arrive at 7:00 AM every morning."
            q.contains("organic") -> "Yes! We work directly with certified organic farmers. All organic vegetables and fruits are tagged with a green organic label."
            q.contains("pay") || q.contains("payment") -> "We support Cash on Delivery (COD), UPI (Google Pay, Apple Pay), and all Credit/Debit cards securely upon delivery."
            q.contains("contact") || q.contains("phone") -> "You can call our help desk directly at +91 98765 00100 or raise a support ticket under your profile settings."
            q.contains("discount") || q.contains("coupon") || q.contains("promo") -> "Try applying code 'FRESH20' on the cart screen for an instant 20% discount on vegetables and organic products!"
            else -> "Thank you for reaching out to KrishiBazar! I'm here to support you with placing orders, choosing the best organic produce, or tracking your active delivery driver Sourav Majumdar."
        }
    }
}
