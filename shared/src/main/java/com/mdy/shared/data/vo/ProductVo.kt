package com.mdy.shared.data.vo

import kotlin.math.min

data class ProductVo(
    val id: String = "",
    val name : String = "",
    val restaurantId : String = "",
    val description : String = "",
    val price : Int = 0,
    var imageUrl : String = "",
    val available : Boolean = true,
    val orderCount : Int = 0,
    val restaurantName : String = "",
    val category : String = "",
    val color: String = "",
    val size: String = "",
    val style: String = "",
    val gender: Boolean = true,
    val averageRating: Double = 0.0,
    val ratingCount: Int = 0,
    val viewCount : Int = 0,
    val favCount : Int = 0
){
    companion object {
        // Predefined categories and styles (should match your XML arrays)
        val CATEGORIES = listOf("Jacket", "Shirt", "Pants", "Skirts", "Blouses", "Dress")
        val STYLES = listOf("Casual", "Formal", "Sporty", "Bohemian", "StreetWear")
    }

    fun toFeatureVector(): Map<String, Double> {
        val vector = mutableMapOf<String, Double>()

        // Category one-hot encoding
        CATEGORIES.forEach { category ->
            vector["cat_${category.lowercase()}"] = if (this.category.equals(category, ignoreCase = true)) 1.0 else 0.0
        }

        // Style one-hot encoding
        STYLES.forEach { style ->
            vector["style_${style.lowercase()}"] = if (this.style.equals(style, ignoreCase = true)) 1.0 else 0.0
        }

        // Gender encoding (1.0 for male, 0.0 for female)
        vector["gender"] = if (gender) 1.0 else 0.0

        // Popularity score
        vector["popularity"] = normalizePopularity()

        return vector
    }

    private fun normalizePopularity(): Double {
        val ratingScore = averageRating / 5.0
        val viewScore = min(viewCount.toDouble() / 1000.0, 1.0)
        return (ratingScore * 0.7) + (viewScore * 0.3)
    }
}
