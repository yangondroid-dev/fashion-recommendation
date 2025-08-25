package com.mdy.shared.data.vo

data class OrderItemVo (
    val dishId : String = "",
    val itemName : String = "",
    val restaurantId : String = "",
    val calories: Int = 0,
    val itemImage : String?,
    val price : Int = 0,
    val quantity : Int = 1,
    val available : Boolean = true,
    val addedAt : Long = 0
){
    constructor() : this("", "", "", 0,"",0,0,true,0)
}