package com.mdy.shared.network

import android.net.Uri
import com.mdy.shared.data.vo.CartItemVo
import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.data.vo.FavoriteItemVo
import com.mdy.shared.data.vo.OrderItemVo
import com.mdy.shared.data.vo.OrderVo
import com.mdy.shared.data.vo.RestaurantVo
import com.mdy.shared.data.vo.ReviewVo
import com.mdy.shared.data.vo.UserVo

interface CloudFireStoreApi {

    fun addNewRestaurant(
        restaurantVo: RestaurantVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun addNewUser(
        user : UserVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun addNewDish(
        productVo: ProductVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun updateAndUploadCoverImage(imageUri: Uri, onSuccess: (String) -> Unit, onFailure: (String) -> Unit)

    fun getDishListById(
        restaurantId : String,
        onSuccess: (List<ProductVo?>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getSpecificRestaurant(
        userId: String,
        onSuccess: (users: RestaurantVo) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getSpecificRestaurantOnce(
        userId: String,
        onSuccess: (users: RestaurantVo) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getSpecificUser(
        userId: String,
        onSuccess: (user: UserVo) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getSpecificUserOnce(
        userId: String,
        onSuccess: (user: UserVo) -> Unit,
        onFailure: (String) -> Unit
    )

    fun updateRestaurantData(
        restaurantId : String,
        updatedTextFields: Map<String, Any>,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun updateConsumerAddress(
        userId : String,
        updatedTextFields: Map<String, Any>,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun updateProfile(
        restaurantId: String,
        imageUrl: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getSpecificFashion(
        dishId : String,
        onSuccess: (dish: ProductVo) -> Unit,
        onFailure: (String) -> Unit
    )

    fun deleteDishById(
        dishId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getPopularity(
        onSuccess: (dish: List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getRestaurants(
        onSuccess: (dish: List<RestaurantVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun addItemToCart(
        userId: String,
        item: CartItemVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getFoodCartItems(
        userId: String,
        onSuccess: (List<OrderItemVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getWishListItems(
        userId: String,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun addItemToWishList(
        userId: String,
        item: FavoriteItemVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun removeItemFromWishList(
        userId: String,
        fashionId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getShoppingCartItemsCount(
        userId: String,
        onSuccess: (List<CartItemVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getWishListItemsCount(
        userId: String,
        onSuccess: (List<FavoriteItemVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun updateFoodCartItems(
        userId: String,
        dishId: String,
        quantity: Int,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun deleteFoodCartItem(
        userId: String,
        dishId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun saveUserProfile(
        order : ProductVo,
        userId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )


    fun updateOrderStatus(
        orderId: String,
        orderStatus: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun searchDishesByName(
        name : String,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun filterDishes(
        selectedTaste: String,
        minPrice: Int,
        maxPrice: Int,
        minCal : Int,
        maxCal : Int,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun addNewReview(
        reviewVo: ReviewVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getReviews(
        fashionId: String,
        onSuccess: (List<ReviewVo>) -> Unit,
        onFailure: (String) -> Unit
    )
}