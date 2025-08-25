package com.hhm.consumer.ui.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mdy.consumer.ui.viewholder.OrderItemViewHolder
import com.mdy.consumer.databinding.ViewHolderOrderItemBinding
import com.mdy.shared.data.vo.OrderItemVo

class OrderItemAdapter : RecyclerView.Adapter<OrderItemViewHolder>() {

    private var itemList : List<OrderItemVo> = listOf()
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderItemViewHolder {
        val binding = ViewHolderOrderItemBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return OrderItemViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    override fun onBindViewHolder(holder: OrderItemViewHolder, position: Int) {
        holder.bindOrderItem(itemList[position])
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setNewData(items : List<OrderItemVo>?){
        itemList = items!!
        notifyDataSetChanged()
    }
}