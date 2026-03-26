package com.example.showcaseapp.ui

import android.content.Context
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.showcaseapp.R
import com.example.showcaseapp.viewmodel.ReviewViewModel
import com.google.android.material.button.MaterialButton

object RatingDialogHelper {

    fun show(
        context: Context,
        reviewViewModel: ReviewViewModel,
        transactionId: Int,
        reviewerId: Int,
        reviewedUserId: Int,
        reviewedUserName: String,
        transactionType: String = "buy",
        onDismiss: () -> Unit = {}
    ) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_rate_user, null)

        // ✅ IMPORTANT: use findViewById, NOT tvRateSubtitle directly
        val tvSubtitle    = dialogView.findViewById<TextView>(R.id.tvRateSubtitle)
        val tvRatingLabel = dialogView.findViewById<TextView>(R.id.tvRatingLabel)
        val editComment   = dialogView.findViewById<EditText>(R.id.editReviewComment)
        val btnSkip       = dialogView.findViewById<MaterialButton>(R.id.btnSkipReview)
        val btnSubmit     = dialogView.findViewById<MaterialButton>(R.id.btnSubmitReview)

        val stars = listOf(
            dialogView.findViewById<TextView>(R.id.star1),
            dialogView.findViewById<TextView>(R.id.star2),
            dialogView.findViewById<TextView>(R.id.star3),
            dialogView.findViewById<TextView>(R.id.star4),
            dialogView.findViewById<TextView>(R.id.star5)
        )

        val typeLabel = if (transactionType == "trade") "trade" else "purchase"
        tvSubtitle.text = "How was your $typeLabel with $reviewedUserName?"

        var selectedRating = 0

        val ratingLabels = mapOf(
            1 to "😞 Poor",
            2 to "😐 Fair",
            3 to "🙂 Good",
            4 to "😊 Great",
            5 to "🤩 Excellent!"
        )

        fun updateStars(rating: Int) {
            selectedRating = rating
            stars.forEachIndexed { index, star ->
                star.text = if (index < rating) "★" else "☆"
            }
            tvRatingLabel.text = ratingLabels[rating] ?: "Tap to rate"
        }

        stars.forEachIndexed { index, star ->
            star.setOnClickListener { updateStars(index + 1) }
        }

        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnSkip.setOnClickListener {
            dialog.dismiss()
            onDismiss()
        }

        btnSubmit.setOnClickListener {
            if (selectedRating == 0) {
                Toast.makeText(context, "Please select a rating", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val comment = editComment.text.toString().trim()

            reviewViewModel.submitReview(
                transactionId = transactionId,
                reviewerId = reviewerId,
                reviewedUserId = reviewedUserId,
                rating = selectedRating,
                comment = comment,
                transactionType = transactionType
            )

            Toast.makeText(context, "Submitting review...", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
            onDismiss()
        }

        dialog.show()
    }
}