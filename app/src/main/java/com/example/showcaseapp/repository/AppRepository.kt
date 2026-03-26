package com.example.showcaseapp.repository

import com.example.showcaseapp.data.*
import okhttp3.MultipartBody

class AppRepository {

    private val api = RetrofitClient.instance

    // ── Auth ──────────────────────────────────────────────
    suspend fun login(request: LoginRequest) = api.login(request)
    suspend fun register(request: RegisterRequest) = api.register(request)
    suspend fun resetPassword(request: ResetPasswordRequest) = api.resetPassword(request)

    // ── Listings ──────────────────────────────────────────
    suspend fun getListings(
        category: String? = null,
        categoryId: Int? = null,
        purpose: String? = null,
        limit: Int = 20
    ) = api.getListings(
        category = category,
        categoryId = categoryId,
        purpose = purpose,
        limit = limit
    )

    suspend fun searchListings(
        query: String,
        category: String? = null,
        purpose: String? = null
    ) = api.searchListings(query = query, category = category, purpose = purpose)

    suspend fun getUserListings(userId: Int, purpose: String? = null) =
        api.getUserListings(userId = userId, purpose = purpose)

    suspend fun createListing(body: MultipartBody) = api.createListingMultipart(body)
    suspend fun updateListing(body: MultipartBody) = api.updateListingMultipart(body)

    // ── Categories & Locations ────────────────────────────
    suspend fun getCategories() = api.getCategories()
    suspend fun getLocations() = api.getLocations()

    // ── Profile ───────────────────────────────────────────
    suspend fun updateProfile(body: MultipartBody) = api.updateProfileMultipart(body)

    // ── Requests ──────────────────────────────────────────
    suspend fun sendRequest(request: SendRequestBody) = api.sendRequest(request)
    suspend fun getRequests(userId: Int, type: String = "received") =
        api.getRequests(userId, type)
    suspend fun respondRequest(request: RespondRequestBody) = api.respondRequest(request)

    suspend fun markTradeSent(requestId: Int, userId: Int) =
        api.markTradeSent(mapOf("request_id" to requestId, "user_id" to userId))

    // ── Favorites ─────────────────────────────────────────
    suspend fun addFavorite(userId: Int, listingId: Int) =
        api.addFavorite(FavoriteRequest(userId, listingId))
    suspend fun removeFavorite(userId: Int, listingId: Int) =
        api.removeFavorite(FavoriteRequest(userId, listingId))
    suspend fun getFavorites(userId: Int) = api.getFavorites(userId)

    // ── Notifications ─────────────────────────────────────
    suspend fun getNotifications(userId: Int) = api.getNotifications(userId)
    suspend fun markNotificationsRead(userId: Int, notificationId: Int? = null) =
        api.markNotificationsRead(MarkReadRequest(userId, notificationId))

    // ── Reviews ───────────────────────────────────────────
    suspend fun submitReview(request: SubmitReviewRequest) = api.submitReview(request)
    suspend fun getUserReviews(userId: Int) = api.getUserReviews(userId)
    suspend fun checkReviewed(transactionId: Int, reviewerId: Int, reviewedUserId: Int) =
        api.checkReviewed(transactionId, reviewerId, reviewedUserId)

    // ── Orders ────────────────────────────────────────────
    suspend fun placeOrder(request: PlaceOrderRequest) = api.placeOrder(request)
    suspend fun getOrders(userId: Int, type: String = "buying", status: String = "all") =
        api.getOrders(userId, type, status)
    suspend fun confirmReceived(userId: Int, requestId: Int) =
        api.confirmReceived(ConfirmReceivedRequest(userId, requestId))
    suspend fun shipOrder(body: ShipOrderRequest) = api.shipOrder(body)
    suspend fun acceptOrder(userId: Int, requestId: Int, action: String) =
        api.acceptOrder(mapOf(
            "user_id"    to userId,
            "request_id" to requestId,
            "action"     to action
        ))

    // ── Messages ──────────────────────────────────────────
    suspend fun getConversations(userId: Int) = api.getConversations(userId)
    suspend fun getMessages(userId: Int, otherId: Int) =
        api.getMessages(userId, otherId)
    suspend fun sendMessage(request: SendMessageRequest) = api.sendMessage(request)
    suspend fun markMessageRead(userId: Int, otherId: Int) =
        api.markMessageRead(MarkMessageReadRequest(userId, otherId))
}