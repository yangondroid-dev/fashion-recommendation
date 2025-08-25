package com.mdy.consumer.ui.viewholder

import android.text.format.DateUtils
import androidx.recyclerview.widget.RecyclerView
import com.mdy.shared.data.vo.ReviewVo
import com.mdy.consumer.databinding.ViewHolderReviewBinding

class ReviewViewHolder(private val binding : ViewHolderReviewBinding) : RecyclerView.ViewHolder(binding.root) {

    fun bindData(review: ReviewVo){
        binding.tvReviewerName.text = review.userName
        binding.tvReview.text = review.comment
        binding.ratingReview.rating = review.rating.toFloat()
        binding.tvReviewTime.text = getTimeAgo(review.timestamp)
    }

    private fun getTimeAgo(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val timeAgo =
            DateUtils.getRelativeTimeSpanString(timestamp, now, DateUtils.MINUTE_IN_MILLIS)
        return timeAgo.toString()
    }
}