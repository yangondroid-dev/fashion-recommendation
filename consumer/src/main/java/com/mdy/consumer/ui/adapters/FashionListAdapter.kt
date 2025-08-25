package com.mdy.consumer.ui.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mdy.consumer.ui.viewholder.FashionViewHolder
import com.mdy.consumer.databinding.ViewHolderFashionBinding
import com.mdy.consumer.ui.delegate.FoodDelegate
import com.mdy.shared.data.vo.ProductVo

class FashionListAdapter(private val delegate: FoodDelegate) : RecyclerView.Adapter<FashionViewHolder>() {
    private var mDishList : List<ProductVo?> = listOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FashionViewHolder {
        val binding = ViewHolderFashionBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return FashionViewHolder(binding,delegate)
    }

    override fun getItemCount(): Int {
        return mDishList.size
    }

    override fun onBindViewHolder(holder: FashionViewHolder, position: Int) {
        holder.bindData(mDishList[position])
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setNewData(dishes : List<ProductVo?>){
        mDishList = dishes
        notifyDataSetChanged()
    }
}