package com.mdy.consumer.ui.viewholder

import androidx.recyclerview.widget.RecyclerView
import com.mdy.consumer.databinding.ViewHolderOrderItemBinding
import com.mdy.shared.data.vo.OrderItemVo

class OrderItemViewHolder(private val binding: ViewHolderOrderItemBinding)
    : RecyclerView.ViewHolder(binding.root) {

    fun bindOrderItem(item : OrderItemVo?){
        binding.tvItemName.text = item?.itemName
        binding.tvItemQty.text = "Qty: ${item?.quantity}"
        binding.tvPrice.text = item?.price?.times(item.quantity).toString()

    }
}