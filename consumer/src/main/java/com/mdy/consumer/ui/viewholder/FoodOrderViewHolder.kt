package com.mdy.consumer.ui.viewholder

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mdy.consumer.ui.delegate.FoodOrderDelegate
import com.mdy.shared.data.vo.ProductVo
import com.mdy.consumer.databinding.ViewHolderOrderFoodBinding

class FoodOrderViewHolder(private val binding : ViewHolderOrderFoodBinding, private val delegate: FoodOrderDelegate)
    : RecyclerView.ViewHolder(binding.root){

        private var mFood : ProductVo? = null
        init {
            binding.flImage.setOnClickListener {
                mFood?.let { it1 -> delegate.onTapFoodOrder(it1) }
            }
        }

    fun bindData(food : ProductVo?){
        mFood = food
        binding.tvTitle.text = food?.name
        binding.tvCal.text =buildString {
            append(food?.category)
            append("")
        }
        binding.tvPrice.text = buildString {
            append(food?.style)
        }
        if (food?.available == true){
            binding.tvAvailable.visibility = View.GONE
            binding.overlayClosed.visibility = View.GONE
        }else{
            binding.tvAvailable.visibility = View.VISIBLE
            binding.overlayClosed.visibility = View.VISIBLE
        }
        Glide.with(binding.root.context)
            .load(food?.imageUrl)
            .into(binding.ivPosterImage)
    }
}