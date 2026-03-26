package com.example.showcaseapp.data

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit
import okhttp3.MultipartBody

// ── Users ────────────────────────────────────────────
data class User(
    val user_id: Int,
    val username: String?,
    val last_name: String?,
    val first_name: String?,
    val full_name: String?,
    val email: String?,
    val phone: String?,
    val location: String?,
    val address: String?,
    val profile_picture_url: String?,
    val credit_score: Int?,
    val profile_completed: Boolean?
)

// ── Listings ──────────────────────────────────────────
data class Product(
    val listing_id: Int,
    val user_id: Int,
    val category_id: Int?,
    val location_id: Int?,
    val title: String,
    val description: String?,
    val purpose: String?,
    val price: Double,
    val stock: Int?,
    val image_url: String?,
    val status: String?,
    val availability: String?,
    val is_public: Boolean?,
    val created_at: String?,
    val category_name: String?,
    val location_name: String?,
    val username: String?,
    val full_name: String?,
    val profile_picture_url: String?
) {
    fun isForSale(): Boolean = purpose == "sell" && availability == "available"
    fun isShowcase(): Boolean = purpose == "showcase"
}

data class ListingsResponse(
    val success: Boolean,
    val message: String?,
    val listings: List<Product>?,
    val results: List<Product>?,
    val count: Int?
)

// ── Categories ────────────────────────────────────────
data class Category(
    val category_id: Int,
    val category_name: String
)

// ── Locations ─────────────────────────────────────────
data class Location(
    val location_id: Int,
    val location_name: String
)

// ── Auth ──────────────────────────────────────────────
data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    val username: String,
    val first_name: String,
    val last_name: String,
    val email: String,
    val password: String
)

data class UpdateProfileRequest(
    val user_id: Int,
    val first_name: String,
    val last_name: String,
    val username: String,
    val phone: String?,
    val location: String?,
    val address: String?
)

data class UpdateProfileResponse(
    val success: Boolean,
    val message: String?,
    val profile_picture_url: String?
)

data class ResetPasswordRequest(val email: String, val new_password: String)

// ── Listing CRUD ──────────────────────────────────────
data class CreateListingRequest(
    val user_id: Int,
    val title: String,
    val description: String,
    val price: Double,
    val category_id: Int,
    val location_id: Int,
    val purpose: String,
    val stock: Int,
    val image_url: String
)

// ── Generic API Response ──────────────────────────────
data class ApiResponse<T>(
    val success: Boolean,
    val message: String?,
    val user: T?,
    val data: T?,
    val user_id: Int?,
    val listings: List<Product>?,
    val results: List<Product>?,
    val categories: List<Category>?,
    val locations: List<Location>?,
    val count: Int?
)

data class BasicResponse(
    val success: Boolean,
    val message: String?,
    val transaction_id: Int? = null
)

// ── Requests ──────────────────────────────────────────
data class SendRequestBody(
    val buyer_id: Int,
    val listing_id: Int,
    val request_type: String,
    val offered_listing_id: Int?,
    val message: String?
)

data class RespondRequestBody(
    val request_id: Int,
    val status: String,
    val user_id: Int
)

data class TradeRequest(
    val request_id: Int,
    val buyer_id: Int,
    val listing_id: Int,
    val request_type: String,
    val offered_listing_id: Int?,
    val trade_buyer_sent: Boolean?,
    val trade_seller_sent: Boolean?,
    val status: String,
    val message: String?,
    val created_at: String?,

    val requester_name: String?,
    val requester_username: String?,
    val requester_pic: String?,

    val listing_title: String?,
    val listing_image: String?,
    val listing_price: Double?,

    val offered_listing_title: String?,
    val offered_listing_image: String?,
    val offered_listing_price: Double?
)

data class TradeRequestsResponse(
    val success: Boolean,
    val message: String?,
    val requests: List<TradeRequest>?,
    val count: Int?
)

// ── Favorites ─────────────────────────────────────────
data class FavoriteRequest(val user_id: Int, val listing_id: Int)

data class FavoritesResponse(
    val success: Boolean,
    val favorites: List<Product>?,
    val count: Int?
)

// ── Notifications ─────────────────────────────────────
data class Notification(
    val notification_id: Int,
    val user_id: Int,
    val from_user_id: Int?,
    val type: String?,
    val title: String?,
    val body: String?,
    val message: String?,
    val reference_id: Int?,
    val is_read: Boolean,
    val created_at: String?,
    val from_name: String?,
    val from_username: String?,
    val from_pic: String?
)

data class NotificationsResponse(
    val success: Boolean,
    val message: String?,
    val notifications: List<Notification>?,
    val unread_count: Int?
)

data class MarkReadRequest(
    val user_id: Int,
    val notification_id: Int? = null
)

// ── Reviews ───────────────────────────────────────────
data class SubmitReviewRequest(
    val transaction_id: Int,
    val reviewer_id: Int,
    val reviewed_user_id: Int,
    val rating: Int,
    val comment: String?,
    val transaction_type: String = "buy"
)

data class Review(
    val review_id: Int,
    val transaction_id: Int,
    val reviewer_id: Int,
    val reviewed_user_id: Int,
    val rating: Int,
    val comment: String?,
    val created_at: String?,
    val reviewer_name: String?,
    val reviewer_username: String?,
    val reviewer_pic: String?
)

data class ReviewsResponse(
    val success: Boolean,
    val reviews: List<Review>?,
    val avg_rating: Float?,
    val total_reviews: Int?,
    val credit_score: Int?,
    val count: Int?
)

data class CheckReviewedResponse(
    val success: Boolean,
    val already_reviewed: Boolean
)

// ── Messages ──────────────────────────────────────────
data class Conversation(
    val other_user_id: Int,
    val other_username: String?,
    val other_avatar: String?,
    val last_message: String?,
    val last_at: String?,
    val unread_count: Int
)

data class ConversationsResponse(
    val success: Boolean,
    val message: String?,
    val conversations: List<Conversation>?,
    val count: Int?
)

data class Message(
    val message_id: Int,
    val sender_id: Int,
    val receiver_id: Int,
    val message_text: String,
    val created_at: String?,
    val is_read: Int,
    val sender_name: String?,
    val sender_pic: String?
)

data class MessagesResponse(
    val success: Boolean,
    val message: String?,
    val messages: List<Message>?,
    val count: Int?
)

data class SendMessageRequest(
    val sender_id: Int,
    val receiver_id: Int,
    val message_text: String
)

data class MarkMessageReadRequest(
    val user_id: Int,
    val other_id: Int
)

// ── Orders ────────────────────────────────────────────
data class PlaceOrderRequest(
    val buyer_id: Int,
    val request_id: Int,
    val address: String,
    val phone: String,
    val quantity: Int = 1
)

data class PlaceOrderResponse(
    val success: Boolean,
    val message: String?,
    val request_id: Int?,
    val total_amount: Double?,
    val shipping_fee: Double?
)

data class Order(
    val request_id: Int = 0,
    val listing_id: Int = 0,
    val buyer_id: Int? = null,
    val seller_id: Int? = null,
    val quantity: Int = 1,

    // Unified display status — PHP maps request+order status into this one field:
    // pending request  → "placed"   (buyer placed, seller hasn't responded)
    // accepted request → "accepted" (seller accepted, not yet shipped)
    // order shipped    → "shipped"
    // request completed→ "completed"
    // request declined → "declined"
    val status: String = "",

    // Raw statuses kept for edge cases
    val request_status: String? = null,
    val order_status: String? = null,

    val order_id: Int? = null,
    val total_amount: Double? = null,
    val shipping_fee: Double? = null,

    val title: String = "",
    val image_url: String? = null,
    val price: Double? = null,

    // Single field for the other party (seller when buying, buyer when selling)
    val other_party_username: String = "",
    val other_party_pic: String? = null,

    // Name fields — PHP returns seller_name when buying, buyer_name when selling
    val seller_name: String? = null,
    val buyer_name: String? = null,

    val created_at: String? = null,
    val shipping_address: String? = null
)

data class OrdersResponse(
    val success: Boolean,
    val message: String?,
    val orders: List<Order>?,
    val count: Int?
)

data class ConfirmReceivedRequest(val user_id: Int, val request_id: Int)
data class ShipOrderRequest(val user_id: Int, val request_id: Int)

// ── API Interface ─────────────────────────────────────
interface ApiService {

    // Auth
    @POST("auth/login.php")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<User>>

    @POST("auth/register.php")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<User>>

    @POST("auth/reset_password.php")
    suspend fun resetPassword(@Body req: ResetPasswordRequest): Response<BasicResponse>

    // Profile / Listings
    @POST("user/update_profile.php")
    suspend fun updateProfileMultipart(@Body body: MultipartBody): Response<UpdateProfileResponse>

    @POST("listings/create.php")
    suspend fun createListingMultipart(@Body body: MultipartBody): Response<ApiResponse<Any>>

    @GET("listings/get_all.php")
    suspend fun getListings(
        @Query("category") category: String? = null,
        @Query("category_id") categoryId: Int? = null,
        @Query("purpose") purpose: String? = null,
        @Query("limit") limit: Int = 50
    ): Response<ListingsResponse>

    @GET("listings/search.php")
    suspend fun searchListings(
        @Query("q") query: String,
        @Query("category") category: String? = null,
        @Query("purpose") purpose: String? = null
    ): Response<ListingsResponse>

    @GET("listings/get_user_listings.php")
    suspend fun getUserListings(
        @Query("user_id") userId: Int,
        @Query("purpose") purpose: String? = null
    ): Response<ListingsResponse>

    @POST("listings/update.php")
    suspend fun updateListingMultipart(@Body body: MultipartBody): Response<ApiResponse<Any>>

    @GET("listings/get_categories.php")
    suspend fun getCategories(): Response<ApiResponse<List<Category>>>

    @GET("listings/get_locations.php")
    suspend fun getLocations(): Response<ApiResponse<List<Location>>>

    // Requests
    @POST("requests/send.php")
    suspend fun sendRequest(@Body request: SendRequestBody): Response<BasicResponse>

    @GET("requests/get_requests.php")
    suspend fun getRequests(
        @Query("user_id") userId: Int,
        @Query("type") type: String = "received"
    ): Response<TradeRequestsResponse>

    @POST("requests/respond.php")
    suspend fun respondRequest(@Body request: RespondRequestBody): Response<BasicResponse>

    @POST("requests/mark_trade_sent.php")
    suspend fun markTradeSent(@Body body: Map<String, @JvmSuppressWildcards Any>): Response<BasicResponse>

    // Favorites
    @POST("listings/add_favorite.php")
    suspend fun addFavorite(@Body request: FavoriteRequest): Response<BasicResponse>

    @POST("listings/remove_favorite.php")
    suspend fun removeFavorite(@Body request: FavoriteRequest): Response<BasicResponse>

    @GET("listings/get_favorites.php")
    suspend fun getFavorites(@Query("user_id") userId: Int): Response<FavoritesResponse>

    // Notifications
    @GET("notifications/get_notifications.php")
    suspend fun getNotifications(@Query("user_id") userId: Int): Response<NotificationsResponse>

    @POST("notifications/mark_read.php")
    suspend fun markNotificationsRead(@Body request: MarkReadRequest): Response<BasicResponse>

    // Reviews
    @POST("reviews/submit.php")
    suspend fun submitReview(@Body request: SubmitReviewRequest): Response<BasicResponse>

    @GET("reviews/get_user_reviews.php")
    suspend fun getUserReviews(@Query("user_id") userId: Int): Response<ReviewsResponse>

    @GET("reviews/check_reviewed.php")
    suspend fun checkReviewed(
        @Query("transaction_id") transactionId: Int,
        @Query("reviewer_id") reviewerId: Int,
        @Query("reviewed_user_id") reviewedUserId: Int
    ): Response<CheckReviewedResponse>

    // Messages
    // Messages
    @GET("messages/get_dm_conversations.php")
    suspend fun getConversations(@Query("user_id") userId: Int): Response<ConversationsResponse>

    @GET("messages/get_dm_messages.php")
    suspend fun getMessages(
        @Query("user_a") userA: Int,
        @Query("user_b") userB: Int
    ): Response<MessagesResponse>

    @POST("messages/send_dm_message.php")
    suspend fun sendMessage(@Body request: SendMessageRequest): Response<BasicResponse>

    @POST("messages/get_dm_messages.php")
    suspend fun markMessageRead(@Body request: MarkMessageReadRequest): Response<BasicResponse>

    // Orders
    @POST("orders/place_order.php")
    suspend fun placeOrder(@Body request: PlaceOrderRequest): Response<PlaceOrderResponse>

    @GET("orders/get_orders.php")
    suspend fun getOrders(
        @Query("user_id") userId: Int,
        @Query("type") type: String = "buying",
        @Query("status") status: String = "all"
    ): Response<OrdersResponse>

    @POST("orders/accept_order.php")
    suspend fun acceptOrder(@Body body: Map<String, @JvmSuppressWildcards Any>): Response<BasicResponse>

    @POST("orders/ship_order.php")
    suspend fun shipOrder(@Body body: ShipOrderRequest): Response<BasicResponse>

    @POST("orders/confirm_received.php")
    suspend fun confirmReceived(@Body request: ConfirmReceivedRequest): Response<BasicResponse>
}

// ── Retrofit Client ───────────────────────────────────
object RetrofitClient {
    private const val BASE_URL = "https://elliptically-postthoracic-elanor.ngrok-free.dev/showcase_app/api/"

    val instance: ApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}