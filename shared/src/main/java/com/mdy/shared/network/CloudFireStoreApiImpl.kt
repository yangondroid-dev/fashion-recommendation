package com.mdy.shared.network

import android.net.Uri
import android.util.Log
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.mdy.shared.data.vo.CartItemVo
import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.data.vo.FavoriteItemVo
import com.mdy.shared.data.vo.OrderItemVo
import com.mdy.shared.data.vo.OrderVo
import com.mdy.shared.data.vo.RestaurantVo
import com.mdy.shared.data.vo.ReviewVo
import com.mdy.shared.data.vo.UserVo
import java.util.UUID

object CloudFireStoreApiImpl : CloudFireStoreApi{

    private val database by lazy { FireStoreInstance.database }
    private val storageRef = FirebaseStorage.getInstance().reference
    private const val SHOP = "Shop"
    private const val CLIENT = "clients"
    private const val FASHION = "Fashion"
    private const val CART = "cart"
    private const val FAVORITE = "favorite"
    private const val ORDERS = "orders"
    private const val REVIEWS = "reviews"
    const val COMPLETE = "COMPLETE"
    const val ORDERCANCEL = "ORDERCANCEL"

    override fun addNewRestaurant(
        restaurantVo: RestaurantVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(SHOP)
            .document(restaurantVo.id)
            .set(restaurantVo)
            .addOnSuccessListener {
                onSuccess("$it")
            }
            .addOnFailureListener {
                Log.d("r error",it.message.toString())
                onFailure("Try again,${it.localizedMessage}")
            }
    }

    override fun addNewUser(
        user: UserVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(user.id)
            .set(user)
            .addOnSuccessListener {
                onSuccess("$it")
            }
            .addOnFailureListener {
                onFailure("New User Error: ,${it.localizedMessage}")
            }
    }

    override fun addNewDish(
        productVo: ProductVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(FASHION)
            .document(productVo.id)
            .set(productVo)
            .addOnCompleteListener {
                onSuccess("success")
            }
            .addOnFailureListener {
                Log.d("r error",it.message.toString())
                onFailure("Try again,${it.localizedMessage}")
            }
    }

    override fun updateAndUploadCoverImage(
        imageUri: Uri,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val imagesRef: StorageReference = storageRef.child("images/${UUID.randomUUID()}")

        imagesRef.putFile(imageUri).addOnSuccessListener {
            val urlTask = it.task.continueWithTask {
                return@continueWithTask imagesRef.downloadUrl
            }
            urlTask.addOnCompleteListener {
                onSuccess(urlTask.result.toString())
            }
        }.addOnFailureListener {
            it.localizedMessage?.let { it1 -> onFailure(it1.toString()) }
            }
    }

    override fun getDishListById(
        restaurantId: String,
        onSuccess: (List<ProductVo?>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(FASHION)
            .whereEqualTo("restaurantId",restaurantId)
            .get()
            .addOnSuccessListener { query ->
                val documentList = query.documents.map {document ->
                    document.toObject(ProductVo::class.java)
                }
                if(documentList.isNotEmpty())
                    onSuccess(documentList)
                else
                    onFailure("empty")
            }
            .addOnFailureListener {
                onFailure(it.message.toString())
            }
    }

    override fun getSpecificRestaurant(
        userId: String,
        onSuccess: (users: RestaurantVo) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(SHOP)
            .document(userId)
            .addSnapshotListener { value, error ->
                error?.let {
                    onFailure(it.localizedMessage ?: "Check Internet Connection")
                } ?: run {
                    val document = value?.toObject(RestaurantVo::class.java)
                    if (document != null) {
                        onSuccess(document)
                    }
                    else{
                        onFailure("empty")
                    }
                }
            }
    }

    override fun getSpecificRestaurantOnce(
        userId: String,
        onSuccess: (users: RestaurantVo) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(SHOP)
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                val restaurant = document.toObject(RestaurantVo::class.java)
                if (restaurant != null) {
                    onSuccess(restaurant)
                } else {
                    onFailure("User not found")
                }
            }
            .addOnFailureListener { exception ->
                onFailure(exception.message ?: "Error fetching user data")
            }
    }

    override fun getSpecificUser(
        userId: String,
        onSuccess: (user: UserVo) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(userId)
            .addSnapshotListener { value, error ->
                error?.let {
                    onFailure(it.localizedMessage ?: "Check Internet Connection")
                } ?: run {
                    val document = value?.toObject(UserVo::class.java)
                    if (document != null) {
                        onSuccess(document)
                    }
                    else{
                        onFailure("empty")
                    }
                }
            }
    }

    override fun getSpecificUserOnce(
        userId: String,
        onSuccess: (user: UserVo) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                val user = document.toObject(UserVo::class.java)
                if (user != null) {
                    onSuccess(user)
                } else {
                    onFailure("User not found")
                }
            }
            .addOnFailureListener { exception ->23
                onFailure(exception.message ?: "Error fetching user data")
            }
    }

    override fun updateRestaurantData(
        restaurantId: String,
        updatedTextFields: Map<String, Any>,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(SHOP)
            .document(restaurantId)
            .update(updatedTextFields)
            .addOnCompleteListener {
                onSuccess("Profile updated successfully")
            }
            .addOnFailureListener {
                onFailure(it.localizedMessage ?: "failed to update")
            }
    }

    override fun updateConsumerAddress(
        userId: String,
        updatedTextFields: Map<String, Any>,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(userId)
            .update(updatedTextFields)
            .addOnCompleteListener {
                onSuccess("Address updated successfully")
            }
            .addOnFailureListener {
                onFailure(it.localizedMessage ?: "failed to update")
            }
    }

    override fun updateProfile(
        restaurantId: String,
        imageUrl: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(SHOP)
            .document(restaurantId)
            .update("imageUrl",imageUrl)
            .addOnSuccessListener {
                onSuccess("Profile updated successfully")
            }
            .addOnFailureListener {
                onFailure(it.localizedMessage ?: "failed to update")
            }
    }

    override fun getSpecificFashion(
        dishId: String,
        onSuccess: (dish: ProductVo) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(FASHION)
            .document(dishId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val dish = document.toObject(ProductVo::class.java)
                    onSuccess(dish!!)
                } else {
                    onFailure("Empty")
                }
            }
            .addOnFailureListener {
                it.localizedMessage?.let { it1 -> onFailure(it1) }
            }
    }

    override fun deleteDishById(
        dishId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(FASHION)
            .document(dishId)
            .delete()
            .addOnCompleteListener {
                onSuccess("Delete successful")
            }
            .addOnFailureListener {
                onFailure("Failed to delete")
            }
    }

    override fun getPopularity(
        onSuccess: (dish: List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(FASHION)
            .get()
            .addOnSuccessListener { documents ->
                val products = documents.mapNotNull { it.toObject(ProductVo::class.java) }

                // Compute weighted popularity score
                val scored = products.map { product ->
                    val viewScore = (product.viewCount.coerceAtMost(1000)) / 1000.0  // normalize 0–1
                    val ratingScore = (product.averageRating / 5.0)                  // normalize 0–1
                    val favScore = (product.favCount.coerceAtMost(1000)) / 1000.0    // normalize 0–1

                    val popularity = (viewScore * 0.2) + (ratingScore * 0.4) + (favScore * 0.4)

                    product to popularity
                }

                // Sort by popularity descending & take top 10
                val topProducts = scored
                    .sortedByDescending { it.second }
                    .take(10)
                    .map { it.first }

                onSuccess(topProducts)
            }
            .addOnFailureListener { exception ->
                onFailure(exception.localizedMessage ?: "Error fetching popular products")
            }
    }


    override fun getRestaurants(
        onSuccess: (dish: List<RestaurantVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(SHOP)
            .get()
            .addOnSuccessListener { documents ->
                val restaurants = documents.mapNotNull { it.toObject(RestaurantVo::class.java) }
                onSuccess(restaurants)
            }
            .addOnFailureListener { exception ->
                onFailure(exception.localizedMessage ?: "Error fetching popular foods")
            }
    }

    override fun addItemToCart(
        userId: String,
        item: CartItemVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(userId)
            .collection(CART)
            .document(item.dishId)
            .set(item)
            .addOnSuccessListener {
                onSuccess("$it")
            }
            .addOnFailureListener {
                Log.d("r error",it.message.toString())
                onFailure("Try again,${it.localizedMessage}")
            }
    }

    override fun getFoodCartItems(
        userId: String,
        onSuccess: (List<OrderItemVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val cartItems : MutableList<CartItemVo> = arrayListOf()

        //Fetch cart items
        database.collection(CLIENT)
            .document(userId)
            .collection(CART)
            .orderBy("addedAt")
            .get()
            .addOnSuccessListener { cartSnapshot ->
                val documentList = cartSnapshot.documents
                if (documentList.isEmpty()) {
                    onSuccess(emptyList()) // No items in cart
                    return@addOnSuccessListener
                }

                for (document in documentList) {
                    val data = document.data
                    val foodId = data?.get("dishId") as String
                    val restaurantId = data["restaurantId"] as String
                    val quantity = data["quantity"] as Long
                    val addedAt = data["addedAt"] as Long
                    cartItems.add(CartItemVo(foodId, restaurantId, quantity.toInt(), addedAt = addedAt))
                }

                print(cartItems)
                // Step 2: Fetch food details after cart items are retrieved
                fetchFashionDetails(cartItems, onSuccess, onFailure)
            }
            .addOnFailureListener { error ->
                onFailure(error.localizedMessage ?: "Error fetching cart")
            }
    }

    override fun getWishListItems(
        userId: String,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val favoriteItems : MutableList<FavoriteItemVo> = arrayListOf()

        //Fetch cart items
        database.collection(CLIENT)
            .document(userId)
            .collection(FAVORITE)
            .get()
            .addOnSuccessListener { cartSnapshot ->
                val documentList = cartSnapshot.documents
                if (documentList.isEmpty()) {
                    onSuccess(emptyList()) // No items in cart
                    return@addOnSuccessListener
                }

                for (document in documentList) {
                    val data = document.data
                    val foodId = data?.get("dishId") as String
                    val restaurantId = data["restaurantId"] as String

                    favoriteItems.add(FavoriteItemVo(foodId, restaurantId))
                }

                // Step 2: Fetch food details after cart items are retrieved
                fetchFoodDetailsForWishList(favoriteItems, onSuccess, onFailure)
            }
            .addOnFailureListener { error ->
                onFailure(error.localizedMessage ?: "Error fetching cart")
            }
    }

    override fun addItemToWishList(
        userId: String,
        item: FavoriteItemVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(userId)
            .collection(FAVORITE)
            .document(item.dishId)
            .set(item)
            .addOnSuccessListener {
                onSuccess("Added to WishList")
            }
            .addOnFailureListener {
                onFailure("Try again,${it.localizedMessage}")
            }

        database.collection(FASHION)
            .document(item.dishId)
            .update(
                "favCount", FieldValue.increment(1),
                )
            .addOnSuccessListener {}
            .addOnFailureListener {}
    }

    override fun removeItemFromWishList(
        userId: String,
        fashionId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(userId)
            .collection(FAVORITE)
            .document(fashionId)
            .delete()
            .addOnSuccessListener {
                onSuccess("Removed from wishlist")
            }
            .addOnFailureListener { exception ->
                onFailure(exception.localizedMessage ?: "Failed to delete dish")
            }

        database.collection(FASHION)
            .document(fashionId)
            .update(
                "favCount", FieldValue.increment(1),
            )
            .addOnSuccessListener {}
            .addOnFailureListener {}
    }

    override fun getShoppingCartItemsCount(
        userId: String,
        onSuccess: (List<CartItemVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(userId)
            .collection(CART)
            .addSnapshotListener { value, error ->
                error?.let {
                onFailure(it.localizedMessage ?: "Check Internet Connection")
            } ?: run {
                val documentList = value?.documents ?: emptyList()

                val items = documentList.mapNotNull { document ->
                    document.toObject(CartItemVo::class.java)
                }
                    onSuccess(items)
            }}
    }

    override fun getWishListItemsCount(
        userId: String,
        onSuccess: (List<FavoriteItemVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(userId)
            .collection(FAVORITE)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val documentList = querySnapshot.documents

                val items = documentList.mapNotNull { document ->
                    document.toObject(FavoriteItemVo::class.java)
                }

                onSuccess(items)
            }
            .addOnFailureListener { exception ->
                onFailure(exception.localizedMessage ?: "Check Internet Connection")
            }
    }

    override fun updateFoodCartItems(
        userId: String,
        dishId: String,
        quantity: Int,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(userId)
            .collection(CART)
            .document(dishId)
            .update("quantity",quantity)
            .addOnSuccessListener {
                onSuccess("Updated Successful")
            }
            .addOnFailureListener {
                onFailure(it.localizedMessage ?: "failed to update")
            }
    }

    override fun deleteFoodCartItem(
        userId: String,
        dishId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(userId)
            .collection(CART)
            .document(dishId)
            .delete()
            .addOnSuccessListener {
                onSuccess("Item Removed")
            }
            .addOnFailureListener { exception ->
                onFailure(exception.localizedMessage ?: "Failed to delete dish")
            }
    }

    override fun saveUserProfile(
        order: ProductVo,
        userId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(CLIENT)
            .document(userId)
            .collection("profile")
            .document(order.id)
            .set(order)
            .addOnSuccessListener {
                onSuccess("$it")
            }
            .addOnFailureListener {
                onFailure("Try again,${it.localizedMessage}")
            }
            database.collection(FASHION)
                .document(order.id)
                .update("viewCount", FieldValue.increment(1))
                .addOnSuccessListener {}
                .addOnFailureListener {}
    }

    override fun updateOrderStatus(
        orderId: String,
        orderStatus: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        var active = true
        if(orderStatus == ORDERCANCEL || orderStatus == COMPLETE){
            active = false
        }
        database.collection(ORDERS)
            .document(orderId)
            .update("orderStatus",orderStatus,"active",active)
            .addOnSuccessListener {
                onSuccess("Updated Successful")
            }
            .addOnFailureListener {
                onFailure(it.localizedMessage ?: "failed to update")
            }
    }

    override fun searchDishesByName(
        name: String,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(FASHION)
            .orderBy("name")
            .startAt(name)
            .endAt(name + "\uf8ff")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val filteredDishes = querySnapshot.toObjects(ProductVo::class.java)
                onSuccess(filteredDishes)
            }
            .addOnFailureListener { exception ->
                print(exception.toString())
                onFailure("Failed to filter dishes: ${exception.message}")
            }
    }

    override fun filterDishes(
        selectedTaste: String,
        minPrice: Int,
        maxPrice: Int,
        minCal : Int,
        maxCal : Int,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        var query: Query = database.collection(FASHION)

        if (selectedTaste != "") {
            query = query.whereEqualTo("taste", selectedTaste)
        }

        query = query.whereGreaterThanOrEqualTo("price", minPrice)
            .whereLessThanOrEqualTo("price", maxPrice)

        query.get()
            .addOnSuccessListener { querySnapshot ->
                val filteredDishes = querySnapshot.toObjects(ProductVo::class.java)
                onSuccess(filteredDishes)
            }
            .addOnFailureListener { exception ->
                Log.d("Filter",exception.toString())
                onFailure("Failed to filter dishes: ${exception.message}")
            }
    }

    override fun addNewReview(
        reviewVo: ReviewVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(FASHION)
            .document(reviewVo.fashionId)
            .collection(REVIEWS)
            .document(reviewVo.timestamp.toString())
            .set(reviewVo)
            .addOnSuccessListener {
                onSuccess("$it")
            }
            .addOnFailureListener {
                onFailure("Try again,${it.localizedMessage}")
            }

        database.collection(FASHION)
            .document(reviewVo.fashionId)
            .update(
                "ratingCount", FieldValue.increment(1),
                "averageRating",FieldValue.increment(reviewVo.rating.toDouble()))
            .addOnSuccessListener {}
            .addOnFailureListener {}
    }

    override fun getReviews(
        fashionId: String,
        onSuccess: (List<ReviewVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        database.collection(FASHION)
            .document(fashionId)
            .collection(REVIEWS)
            .orderBy(FieldPath.documentId())
            .get()
            .addOnSuccessListener { snapshot ->
                val documentList = snapshot.documents
                val reviews = documentList.mapNotNull { document ->
                    document.toObject(ReviewVo::class.java)
                }
                val reversedReviews = reviews.reversed()
                onSuccess(reversedReviews)
            }.addOnFailureListener {
                Log.d("Reviews",it.localizedMessage)
                onFailure(it.localizedMessage ?: "Unknown Error")
            }
    }

    private fun fetchFashionDetails(
        cartList: List<CartItemVo>,
        onSuccess: (List<OrderItemVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val foodList: MutableList<OrderItemVo> = arrayListOf()
        var fetchedCount = 0

        for (cartItem in cartList) {
            database.collection(FASHION)
                .document(cartItem.dishId)
                .get()
                .addOnSuccessListener { foodSnapshot ->
                    val data = foodSnapshot.data
                    if (data != null) {
                        val foodItem = OrderItemVo(
                            dishId = data["id"] as String,
                            itemName = data["name"] as String,
                            calories = (data["calories"] as? Long)?.toInt() ?: 0,
                            price = (data["price"] as? Long)?.toInt() ?: 0,
                            restaurantId = data["restaurantId"] as String,
                            itemImage = data["imageUrl"] as String,
                            quantity = cartItem.quantity,
                            addedAt = cartItem.addedAt
                        )

                        foodList.add(foodItem)
                    }

                    fetchedCount++
                    if (fetchedCount == cartList.size) {
                        val sortedList = foodList.sortedBy { it.addedAt }
                        onSuccess(sortedList) // Call success when all food items are fetched
                    }
                }
                .addOnFailureListener { error ->
                    onFailure(error.localizedMessage ?: "Error fetching food data")
                }
        }
    }

    private fun fetchFoodDetailsForWishList(
        wishList: List<FavoriteItemVo>,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val dishList: MutableList<ProductVo> = arrayListOf()
        var fetchedCount = 0

        for (favoriteItem in wishList) {
            database.collection(FASHION)
                .document(favoriteItem.dishId)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val dish = document.toObject(ProductVo::class.java)
                        if (dish != null) {
                            dishList.add(dish)
                        }
                    }
                    fetchedCount++
                    if (fetchedCount == wishList.size) {
                        onSuccess(dishList) // Call success when all food items are fetched
                    }
                }
                .addOnFailureListener { error ->
                    onFailure(error.localizedMessage ?: "Error fetching food data")
                }
        }
    }
}