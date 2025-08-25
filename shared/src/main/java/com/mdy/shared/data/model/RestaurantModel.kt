package com.mdy.shared.data.model

import android.net.Uri
import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.data.vo.RestaurantVo
import com.mdy.shared.data.vo.ReviewVo
import com.mdy.shared.data.vo.UserVo
import com.mdy.shared.network.CloudFireStoreApi

interface RestaurantModel {

    var mFirebaseApi : CloudFireStoreApi

    fun addNewRestaurant(
        restaurantVo: RestaurantVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun addNewUser(
        user: UserVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun addNewDish(
        productVo: ProductVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun updateAndUploadImage(imageUri: Uri, onSuccess: (String) -> Unit, onFailure: (String) -> Unit)

    fun getDishListById(
        dishId : String,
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

    fun updateConsumerData(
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

    fun getRestaurants(
        onSuccess: (dish: List<RestaurantVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun addNewReview(
        reviewVo: ReviewVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getReviews(
        restaurantId: String,
        onSuccess: (List<ReviewVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getReviewsForUser(
        userId: String,
        fashionId: String,
        onSuccess: (List<ReviewVo>) -> Unit,
        onFailure: (String) -> Unit
    )
}