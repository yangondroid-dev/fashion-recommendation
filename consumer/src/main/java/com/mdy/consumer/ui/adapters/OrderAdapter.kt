package com.mdy.consumer.ui.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mdy.consumer.databinding.ViewHolderOrderBinding
import com.mdy.consumer.ui.viewholder.OrderViewHolder
import com.mdy.shared.data.vo.OrderVo

class OrderAdapter : RecyclerView.Adapter<OrderViewHolder>() {

    private var orderList = mutableListOf<OrderVo?>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ViewHolderOrderBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return OrderViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return orderList.size
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bindData(orderList[position])
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setNewOrder(orders :List<OrderVo?>){
        orderList.clear()
        orderList.addAll(orders)
        notifyDataSetChanged()
    }
}