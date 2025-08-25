package com.hhm.fashion.ui.viewholder

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide.*
import com.mdy.shared.data.vo.ProductVo
import com.hhm.fashion.databinding.ViewholderFashionBinding
import com.hhm.fashion.ui.delegates.FashionViewHolderDelegate

class FashionViewHolder(private val binding:ViewholderFashionBinding, private val delegate: FashionViewHolderDelegate)
    : RecyclerView.ViewHolder(binding.root) {

        private var mFashion : ProductVo? = null

        init {
            binding.root.setOnClickListener {
                mFashion?.let { it1 -> delegate.onTapDish(it1) }
            }
        }

    fun bindData(dish : ProductVo?){
        mFashion = dish
        binding.tvTitle.text = dish?.name
        binding.tvPrice.text = buildString {
            append("MMK ")
            append(dish?.price)
        }

        with(binding.root.context)
            .load(dish?.imageUrl)
            .into(binding.ivPosterImage)

        if (dish != null) {
            if(!dish.available){
                binding.tvAvailable.visibility = View.VISIBLE
            }else{
                binding.tvAvailable.visibility = View.GONE
            }
        }
    }
}