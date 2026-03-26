package com.example.showcaseapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showcaseapp.data.Review
import com.example.showcaseapp.data.SubmitReviewRequest
import com.example.showcaseapp.repository.AppRepository
import kotlinx.coroutines.launch

class ReviewViewModel : ViewModel() {

    private val repository = AppRepository()

    val submitResult   = MutableLiveData<Pair<Boolean, String>>()
    val reviews        = MutableLiveData<List<Review>>()
    val avgRating      = MutableLiveData<Float>()
    val totalReviews   = MutableLiveData<Int>()
    val creditScore    = MutableLiveData<Int>()

    fun submitReview(
        transactionId: Int,
        reviewerId: Int,
        reviewedUserId: Int,
        rating: Int,
        comment: String,
        transactionType: String = "buy"
    ) {
        viewModelScope.launch {
            try {
                val response = repository.submitReview(
                    SubmitReviewRequest(
                        transaction_id   = transactionId,
                        reviewer_id      = reviewerId,
                        reviewed_user_id = reviewedUserId,
                        rating           = rating,
                        comment          = comment,
                        transaction_type = transactionType
                    )
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    submitResult.value = Pair(true, "Review submitted!")
                } else {
                    submitResult.value = Pair(false, response.body()?.message ?: "Failed")
                }
            } catch (e: Exception) {
                submitResult.value = Pair(false, "Error: ${e.message}")
            }
        }
    }

    fun loadUserReviews(userId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getUserReviews(userId)
                if (response.isSuccessful && response.body()?.success == true) {
                    reviews.value      = response.body()?.reviews ?: emptyList()
                    avgRating.value    = response.body()?.avg_rating ?: 0f
                    totalReviews.value = response.body()?.total_reviews ?: 0
                    creditScore.value  = response.body()?.credit_score ?: 100
                }
            } catch (_: Exception) { /* silent */ }
        }
    }

    /**
     * ✅ Prevent showing rating dialog more than once
     * Calls: GET reviews/check_reviewed.php?transaction_id=...&reviewer_id=...&reviewed_user_id=...
     */
    fun checkReviewed(
        transactionId: Int,
        reviewerId: Int,
        reviewedUserId: Int,
        onResult: (alreadyReviewed: Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val response = repository.checkReviewed(transactionId, reviewerId, reviewedUserId)
                val already = response.isSuccessful && response.body()?.already_reviewed == true
                onResult(already)
            } catch (_: Exception) {
                // safest fallback: allow dialog (false)
                onResult(false)
            }
        }
    }
}