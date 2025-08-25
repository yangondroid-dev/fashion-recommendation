package com.mdy.consumer.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mdy.consumer.databinding.ViewHolderReviewBinding
import com.mdy.consumer.ui.viewholder.ReviewViewHolder
import com.mdy.shared.data.vo.ReviewVo

class ReviewListAdapter : RecyclerView.Adapter<ReviewViewHolder>() {

    private var mReviews : List<ReviewVo> = listOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ViewHolderReviewBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ReviewViewHolder(binding)
    }

    override fun getItemCount(): Int {
       return mReviews.size
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        holder.bindData(mReviews[position])
    }

    fun setNewReviews(reviews : List<ReviewVo>){
        mReviews = reviews
        notifyDataSetChanged()
    }
}