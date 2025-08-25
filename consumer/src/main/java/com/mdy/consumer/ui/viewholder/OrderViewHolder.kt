package com.mdy.consumer.ui.viewholder

import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hhm.consumer.ui.adapters.OrderItemAdapter
import com.hhm.consumer.utils.COOKING
import com.hhm.consumer.utils.DELIVERING
import com.hhm.consumer.utils.PENDING
import com.mdy.shared.data.vo.OrderVo
import com.mdy.consumer.R
import com.mdy.consumer.databinding.ViewHolderOrderBinding
import java.text.SimpleDateFormat
import java.util.Locale

class OrderViewHolder(private val binding : ViewHolderOrderBinding)
    : RecyclerView.ViewHolder(binding.root) {

    private var mOrderItemAdapter : OrderItemAdapter? = null
    private var mOrder : OrderVo? = null

    fun bindData(order : OrderVo?){
        mOrder = order
        when (order?.orderStatus) {
            PENDING -> {
                binding.orderStatus.text = "Order Pending"
                binding.circleView.setBackgroundResource(R.drawable.red_circle)
            }
            COOKING -> {
                binding.orderStatus.text = "Cooking Now"
                binding.circleView.setBackgroundResource(R.drawable.circle_yellow)
            }
            DELIVERING -> {
                binding.orderStatus.text = "On the way"
                binding.circleView.setBackgroundResource(R.drawable.circle_green)
            }
            else -> {
                binding.orderStatus.visibility = View.INVISIBLE
                binding.circleView.visibility = View.INVISIBLE
            }
        }
        binding.tvRestaurantName.text = order?.restaurantName
        binding.tvDishDescription.text = order?.description
        binding.totalPrice.text = buildString {
            append("MMK ")
            append(order?.totalPrice.toString())
        }
        binding.orderTime.text = convertLongToTime(order?.createdAt)

        setUpRecyclerView()
        setOrderItemData()
    }

    private fun convertLongToTime(timeInMillis: Long?): String {
        val dateFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return if(timeInMillis == null)
            "-"
        else
            dateFormat.format(timeInMillis)
    }

    private fun setOrderItemData(){
        mOrderItemAdapter?.setNewData(mOrder?.items)
    }

    private fun setUpRecyclerView(){
        mOrderItemAdapter = OrderItemAdapter()
        binding.rvOrderItem.adapter = mOrderItemAdapter
        binding.rvOrderItem.layoutManager =
            LinearLayoutManager(binding.root.context, LinearLayoutManager.VERTICAL,false)
    }

}