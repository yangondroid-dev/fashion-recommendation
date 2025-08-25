package com.mdy.shared.data.model

import android.net.Uri
import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.data.vo.RestaurantVo
import com.mdy.shared.data.vo.ReviewVo
import com.mdy.shared.data.vo.UserVo
import com.mdy.shared.network.CloudFireStoreApi
import com.mdy.shared.network.CloudFireStoreApiImpl

object RestaurantModelImpl : RestaurantModel {

    override var mFirebaseApi: CloudFireStoreApi = CloudFireStoreApiImpl

    override fun addNewRestaurant(
        restaurantVo: RestaurantVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.addNewRestaurant(
            restaurantVo,onSuccess,onFailure
        )
    }

    override fun addNewUser(
        user: UserVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.addNewUser(user,onSuccess,onFailure)
    }

    override fun addNewDish(
        productVo: ProductVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.addNewDish(
            productVo,
            onSuccess,
            onFailure
        )
    }

    override fun updateAndUploadImage(
        imageUri: Uri,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.updateAndUploadCoverImage(
            imageUri,
            onSuccess,
            onFailure
        )
    }

    override fun getDishListById(
        dishId : String,
        restaurantId: String,
        onSuccess: (List<ProductVo?>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getDishListById(
            restaurantId,
            onSuccess={ foodList ->
                if(dishId.isNotEmpty()) {
                    val sortedList = foodList.sortedByDescending { it?.id  == dishId }
                    onSuccess(sortedList)
                }
                else{
                    onSuccess(foodList)
                }
            },
            onFailure
        )
    }

    override fun getSpecificRestaurant(
        userId: String,
        onSuccess: (users: RestaurantVo) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getSpecificRestaurant(
            userId,
            onSuccess,
            onFailure
        )
    }

    override fun getSpecificRestaurantOnce(
        userId: String,
        onSuccess: (users: RestaurantVo) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getSpecificRestaurantOnce(
            userId,
            onSuccess,
            onFailure
        )
    }

    override fun getSpecificUser(
        userId: String,
        onSuccess: (user: UserVo) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getSpecificUser(
            userId,
            onSuccess,
            onFailure
        )
    }

    override fun getSpecificUserOnce(
        userId: String,
        onSuccess: (user: UserVo) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getSpecificUserOnce(
            userId,
            onSuccess,
            onFailure
        )
    }

    override fun updateRestaurantData(
        restaurantId: String,
        updatedTextFields: Map<String, Any>,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.updateRestaurantData(
            restaurantId,
            updatedTextFields,
            onSuccess,
            onFailure
        )
    }

    override fun updateConsumerData(
        userId: String,
        updatedTextFields: Map<String, Any>,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.updateConsumerAddress(userId,updatedTextFields,onSuccess,onFailure)
    }

    override fun updateProfile(
        restaurantId: String,
        imageUrl: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.updateProfile(
            restaurantId,
            imageUrl,
            onSuccess,
            onFailure
        )
    }

    override fun getRestaurants(
        onSuccess: (dish: List<RestaurantVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getRestaurants(onSuccess,onFailure)
    }

    override fun addNewReview(
        reviewVo: ReviewVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.addNewReview(
            reviewVo,onSuccess,onFailure
        )
    }

    override fun getReviews(
        restaurantId: String,
        onSuccess: (List<ReviewVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getReviews(
            restaurantId,
            onSuccess,
            onFailure)
    }

    override fun getReviewsForUser(
        userId: String,
        fashionId: String,
        onSuccess: (List<ReviewVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getReviews(
            fashionId,
            onSuccess = { reviews ->
                onSuccess(reviews)
            },
            onFailure)

    }
}