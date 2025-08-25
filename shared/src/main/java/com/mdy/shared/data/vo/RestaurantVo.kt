package com.mdy.shared.data.vo

data class RestaurantVo(
    val id : String = "",
    val name : String = "",
    val phoneNo : String = "",
    val email : String = "",
    val password : String = "",
    val address : String = "",
    var latitude : Double = 0.0,
    var longitude : Double = 0.0,
    var fcmKey : String = "",
    var imageUrl : String = "",
    var open : Boolean = true,
    var averageRating: Double = 0.0,
    var totalReviews: Int = 0,
    var totalRatings: Int = 0
)
