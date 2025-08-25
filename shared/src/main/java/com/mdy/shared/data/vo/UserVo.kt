package com.mdy.shared.data.vo

import com.google.firebase.firestore.DocumentSnapshot

data class UserVo(
    val id : String = "",
    val name : String = "",
    val phoneNo : String = "",
    val email : String = "",
    val password : String = "",
    val address : String = "",
    var fcmKey : String = "",
    var createdAt : String = "",

    val preferredCategories: Map<String, Double> = emptyMap(), // {"dress": 0.8, "shirt": 0.5}
    val preferredStyles: Map<String, Double> = emptyMap(),     // {"casual": 0.9, "formal": 0.3}
    val preferredColors: Map<String, Double> = emptyMap(),     // {"blue": 0.7, "black": 0.6}
    val priceRange: Pair<Double, Double>? = null,
){
    fun updatePreferencesFromProduct(product: ProductVo): UserVo {
        val newCategories = preferredCategories.toMutableMap()
        product.category.let {
            newCategories[it] = (newCategories[it] ?: 0.0) + 0.1
        }

        // Similar updates for styles, colors, etc.

        return this.copy(
            preferredCategories = newCategories,
        )
    }

    companion object {
        // Create from Firestore document
        fun fromDocument(document: DocumentSnapshot): UserVo? {
            return document.toObject(UserVo::class.java)?.copy(
                id = document.id
            )
        }
    }
}
