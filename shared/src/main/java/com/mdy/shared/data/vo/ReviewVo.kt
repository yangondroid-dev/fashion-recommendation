package com.mdy.shared.data.vo

data class ReviewVo(
    val fashionId: String = "",
    val userId: String = "",
    val rating: Int = 0,
    val userName: String = "",
    val comment: String = "",
    val timestamp: Long = 0
)