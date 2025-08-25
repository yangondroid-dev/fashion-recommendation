package com.hhm.fashion.ui.viewholder

import androidx.recyclerview.widget.RecyclerView
import com.mdy.shared.data.vo.OrderItemVo
import com.hhm.fashion.databinding.ViewHolderOrderItemsBinding

class OrderItemViewHolder(private val binding : ViewHolderOrderItemsBinding)
    : RecyclerView.ViewHolder(binding.root) {

    fun bindOrderItem(item : OrderItemVo?){
        binding.tvItemName.text = item?.itemName
        binding.tvItemQty.text = "Qty:${item?.quantity}"
        binding.tvPrice.text = item?.price?.times(item.quantity).toString()

    }

}