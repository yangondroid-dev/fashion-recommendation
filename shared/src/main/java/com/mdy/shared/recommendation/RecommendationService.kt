package com.mdy.shared.recommendation

import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.data.vo.RecommendationResult
import kotlinx.coroutines.tasks.await
import kotlin.math.sqrt

class RecommendationService(private val userId: String) {
    private val db = FirebaseFirestore.getInstance()

    suspend fun getContentBasedRecommendations(limit: Int = 50): List<RecommendationResult> {

        // user profile ကိုအရင်ယူတယ်
        val userVector = getUserPreferenceVector() ?: return emptyList()

        // all product list ကိုယူတယ်
        val products = getAllProducts()

        // Step 1: compute popularity scores for all products
        val popularityMap = computePopularityScores(products)

        // If userVector is null or empty → fallback to popularity-based ranking
        if (userVector.isNullOrEmpty()) {
            return products
                .map { product ->
                    val popularity = popularityMap[product] ?: 0.0
                    RecommendationResult(product, popularity, product.toFeatureVector(), emptyMap())
                }
                .sortedByDescending { it.score }
                .take(limit)
        }

        // Step 2: combine similarity and popularity
        val scoredProducts = products.map { product ->
            val productVector = product.toFeatureVector()
            val similarity = VectorMath.cosineSimilarity(userVector, productVector)
            val popularity = popularityMap[product] ?: 0.0

            val hybridScore = (0.7 * similarity) + (0.3 * popularity)

            RecommendationResult(product, hybridScore, productVector, userVector)
        }

        return scoredProducts.sortedByDescending { it.score }.take(limit)
    }

    /**
     * Compute normalized popularity scores for all products.
     */
    private fun computePopularityScores(products: List<ProductVo>): Map<ProductVo, Double> {
        val maxViews = products.maxOfOrNull { it.viewCount }?.toDouble() ?: 1.0
        val maxFavs = products.maxOfOrNull { it.favCount }?.toDouble() ?: 1.0
        val maxRating = 5.0 // ratings are usually bounded

        return products.associateWith { product ->
            val viewScore = if (maxViews > 0) product.viewCount / maxViews else 0.0
            val ratingScore = if (maxRating > 0) product.averageRating / maxRating else 0.0
            val favScore = if (maxFavs > 0) product.favCount / maxFavs else 0.0

            (viewScore * 0.2) + (ratingScore * 0.4) + (favScore * 0.4)
        }
    }

    private suspend fun getUserPreferenceVector(): Map<String, Double> {
        val profileSnapshot = try {
            db.collection("clients")
                .document(userId)
                .collection("profile")
                .get()
                .await()
        } catch (e: Exception) {
            return emptyMap()
        }

        if (profileSnapshot.isEmpty) return emptyMap()

        val viewedProductIds = profileSnapshot.documents.map { it.id }
        if (viewedProductIds.isEmpty()) return emptyMap()

        // Fetch products
        val products = fetchProductsByIds(viewedProductIds)
        val userVector = mutableMapOf<String, Double>()
        val totalViews = viewedProductIds.size.toDouble()

        for (product in products) {
            val featureVector = product.toFeatureVector()
            featureVector.forEach { (key, value) ->
                userVector[key] = (userVector[key] ?: 0.0) + value
            }
        }

        // Normalize
        userVector.forEach { (key, value) ->
            userVector[key] = value / totalViews
        }

        return userVector
    }


    private suspend fun fetchProductsByIds(ids: List<String>): List<ProductVo> {
        if (ids.isEmpty()) return emptyList()
        val chunks = ids.chunked(10) // Firestore whereIn limit
        val results = mutableListOf<ProductVo>()
        for (chunk in chunks) {
            val snap = db.collection("Fashion")
                .whereIn(FieldPath.documentId(), chunk)
                .get()
                .await()
            results.addAll(snap.toObjects(ProductVo::class.java))
        }
        return results
    }

    /**
     * Simple "get all products" — keep for prototyping, but consider candidate selection in production
     */
    private suspend fun getAllProducts(): List<ProductVo> {
        return db.collection("Fashion")
            .get()
            .await()
            .toObjects(ProductVo::class.java)
    }

    private fun valueToDouble(value: Any?): Double? {
        return when (value) {
            is Number -> value.toDouble()
            is String -> value.toDoubleOrNull()
            else -> null
        }
    }

    private data class ScoredProduct(val product: ProductVo, val score: Double)
}

/**
 * VectorMath helper that computes cosine similarity between two sparse maps.
 * Missing keys are treated as zero.
 */
object VectorMath {
    fun cosineSimilarity(a: Map<String, Double>, b: Map<String, Double>): Double {
        // dot product over union of keys
        var dot = 0.0
        var magA = 0.0
        var magB = 0.0

        // compute dot using keys of a
        for ((k, va) in a) {
            val vb = b[k] ?: 0.0
            dot += va * vb
            magA += va * va
        }
        // include keys only in b for magB and dot (dot already covered a's keys)
        for ((k, vb) in b) {
            magB += vb * vb
            // dot already counted for keys in a; if key in b but not a, contribution to dot is zero
        }
        // compute magnitude of a properly (already accumulated magA), and of b (magB)
        val denom = sqrt(magA) * sqrt(magB)
        return if (denom == 0.0) 0.0 else dot / denom
    }
}
