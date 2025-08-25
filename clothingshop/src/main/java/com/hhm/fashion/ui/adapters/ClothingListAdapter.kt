package com.hhm.fashion.ui.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mdy.shared.data.vo.ProductVo
import com.hhm.fashion.databinding.ViewholderFashionBinding
import com.hhm.fashion.ui.delegates.FashionViewHolderDelegate
import com.hhm.fashion.ui.viewholder.FashionViewHolder

class ClothingListAdapter(private val delegate: FashionViewHolderDelegate) : RecyclerView.Adapter<FashionViewHolder>() {

    private var mFashionList : List<ProductVo?> = listOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FashionViewHolder {
        val binding = ViewholderFashionBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return FashionViewHolder(binding,delegate)
    }

    override fun getItemCount(): Int {
        return mFashionList.size
    }

    override fun onBindViewHolder(holder: FashionViewHolder, position: Int) {
        holder.bindData(mFashionList[position])
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setNewData(dishes : List<ProductVo?>){
        mFashionList = dishes
        notifyDataSetChanged()
    }
}