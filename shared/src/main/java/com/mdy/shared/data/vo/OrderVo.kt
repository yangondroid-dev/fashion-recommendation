package com.mdy.shared.data.vo

data class OrderVo(
    val id : String = "",
    val restaurantId : String = "",
    val customerId : String = "",
    val createdAt : Long = System.currentTimeMillis(),
    val items : List<OrderItemVo> = emptyList(),
    val totalPrice : Int = 0,
    val description : String = "",
    val orderStatus : String = "",
    val customerPhone : String = "",
    val customerName : String = "",
    val customerAddress : String = "",
    val customerFcmKey : String = "",
    val restaurantName : String = "",
    val restaurantImage : String = "",
    val distance : Double = 0.0,
    val active : Boolean = true,
    val payment : String = ""
)
