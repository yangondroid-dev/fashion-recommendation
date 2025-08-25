package com.mdy.shared.data.vo

data class RecommendationResult(
    val product: ProductVo,
    val score: Double,
    val productVector: Map<String, Double>,
    val userVector: Map<String, Double>
)