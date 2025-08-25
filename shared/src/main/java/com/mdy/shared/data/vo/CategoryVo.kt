import com.google.firebase.firestore.DocumentSnapshot

data class CategoryVo(
    val categoryId: String = "",
    val name: String,                    // e.g., "Dresses"
) {
    fun toDocument(): Map<String, Any> {
        return mapOf(
            "name" to name,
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