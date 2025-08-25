package com.mdy.consumer.ui.viewholder

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mdy.consumer.databinding.ViewHolderFashionBinding
import com.mdy.consumer.ui.delegate.FoodDelegate
import com.mdy.shared.data.vo.ProductVo

class FashionViewHolder(private val binding : ViewHolderFashionBinding, private val delegate : FoodDelegate)
    : RecyclerView.ViewHolder(binding.root){

        var mFood : ProductVo? = null

        init {
            binding.root.setOnClickListener {
                mFood?.let { it1 -> delegate.onTapFood(it1) }
            }
        }

        fun bindData(food : ProductVo?){
            mFood = food
            binding.tvRestaurantName.text = food?.restaurantName
            binding.tvTitle.text = food?.name
            binding.tvStyle.text =buildString {
                append(food?.category)
            }
            binding.tvPrice.text = buildString {
                append(food?.style)
            }
            Glide.with(binding.root.context)
                .load(food?.imageUrl)
                .into(binding.ivPosterImage)

            if (food?.available == true){
                binding.tvAvailable.visibility = View.GONE
                binding.overlayClosed.visibility = View.GONE
            }else{
                binding.tvAvailable.visibility = View.VISIBLE
                binding.overlayClosed.visibility = View.VISIBLE
            }
        }
}