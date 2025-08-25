package com.hhm.fashion.ui.delegates

interface OrderViewHolderDelegate {

    fun onTapCallCustomer(phone : String,customerName : String)
    fun onTapFinishCooking(status : String,orderId : String,customerKey : String)
    fun onTapOrderConfirm(status: String,orderId: String,customerKey: String)
    fun onTapOrderComplete(status: String,orderId: String,customerKey: String)
    fun onTapCancelOrder(status: String,orderId: String,customerKey: String)
}