import com.google.firebase.firestore.DocumentSnapshot

// Category.kt
data class Category(
    val categoryId: String = "",
    val name: String,                    // e.g., "Dresses"
    val description: String = "",
    val parentCategory: String? = null,  // For hierarchical categories
    val imageUrl: String = "",
    val featured: Boolean = false,
    val styles: List<String> = emptyList(), // Common styles in this category

) {
    fun toDocument(): Map<String, Any> {
        return mapOf(
            "name" to name,
            "description" to description,
            "parentCategory" to (parentCategory ?: ""),
            "imageUrl" to imageUrl,
            "featured" to featured,
            "styles" to styles,
        )
    }

    companion object {
        fun fromDocument(document: DocumentSnapshot): Category? {
            return document.toObject(Category::class.java)?.copy(
                categoryId = document.id
            )
        }
    }
}