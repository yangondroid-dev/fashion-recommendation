package com.mdy.consumer.ui.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mdy.consumer.ui.viewholder.FoodOrderViewHolder
import com.mdy.consumer.databinding.ViewHolderOrderFoodBinding
import com.mdy.consumer.ui.delegate.FoodOrderDelegate
import com.mdy.shared.data.vo.ProductVo

class FoodOrderListAdapter(private val delegate: FoodOrderDelegate)
    : RecyclerView.Adapter<FoodOrderViewHolder>(){

    private var mDishList : List<ProductVo?> = listOf()
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodOrderViewHolder {
        val binding = ViewHolderOrderFoodBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return FoodOrderViewHolder(binding,delegate)
    }

    override fun getItemCount(): Int {
        return mDishList.size
    }

    override fun onBindViewHolder(holder: FoodOrderViewHolder, position: Int) {
        holder.bindData(mDishList[position])
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setNewData(dishes : List<ProductVo?>){
        mDishList = dishes
        notifyDataSetChanged()
    }
}