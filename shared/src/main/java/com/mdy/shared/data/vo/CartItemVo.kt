package com.mdy.shared.data.vo

data class CartItemVo(
    val dishId : String = "",
    val restaurantId : String = "",
    val quantity : Int = 1,
    val addedAt : Long = 1
)
