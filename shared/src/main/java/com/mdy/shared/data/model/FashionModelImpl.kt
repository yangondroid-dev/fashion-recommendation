package com.mdy.shared.data.model

import com.mdy.shared.data.vo.CartItemVo
import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.data.vo.FavoriteItemVo
import com.mdy.shared.data.vo.OrderItemVo
import com.mdy.shared.data.vo.OrderVo
import com.mdy.shared.network.CloudFireStoreApi
import com.mdy.shared.network.CloudFireStoreApiImpl

object FashionModelImpl : FashionModel {

    override var mFirebaseApi: CloudFireStoreApi = CloudFireStoreApiImpl

    override fun getSpecificProduct(
        dishId: String,
        onSuccess: (dish: ProductVo) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getSpecificFashion(
            dishId,
            onSuccess,
            onFailure
        )
    }

    override fun deleteDishById(
        dishId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.deleteDishById(
            dishId,
            onSuccess,
            onFailure
        )
    }

    override fun getPopularFashion(onSuccess: (dish: List<ProductVo>) -> Unit, onFailure: (String) -> Unit) {
        mFirebaseApi.getPopularity(
            onSuccess,
            onFailure
        )
    }

    override fun addItemToCart(
        userId: String,
        item: CartItemVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.addItemToCart(
            userId,
            item,
            onSuccess,
            onFailure
        )
    }

    override fun addItemToWishList(
        userId: String,
        item: FavoriteItemVo,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.addItemToWishList(userId,item,onSuccess,onFailure)
    }

    override fun removeItemFromWishList(
        userId: String,
        dishId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.removeItemFromWishList(userId,dishId,onSuccess,onFailure)
    }

    override fun getFoodCartItems(
        userId: String,
        onSuccess: (List<OrderItemVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getFoodCartItems(
            userId,
            onSuccess,
            onFailure
        )
    }

    override fun getWishListItems(
        userId: String,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getWishListItems(userId,onSuccess,onFailure)
    }

    override fun getShoppingCartItemsCount(
        userId: String,
        onSuccess: (List<CartItemVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getShoppingCartItemsCount(userId,onSuccess,onFailure)
    }

    override fun getWishListItemsCount(
        userId: String,
        onSuccess: (List<FavoriteItemVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.getWishListItemsCount(userId,onSuccess,onFailure)
    }

    override fun updateFoodCartItems(
        userId: String,
        dishId: String,
        quantity: Int,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.updateFoodCartItems(
            userId,
            dishId,
            quantity,
            onSuccess,
            onFailure
        )
    }

    override fun deleteFoodCartItem(
        userId: String,
        dishId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.deleteFoodCartItem(
            userId,
            dishId,
            onSuccess,
            onFailure
        )
    }

    override fun searchDishesByName(
        name: String,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.searchDishesByName(
            name,
            onSuccess,
            onFailure
        )
    }

    override fun filterDishes(
        popular: Boolean,
        selectedTaste: String,
        minPrice: Int,
        maxPrice: Int,
        minCal : Int,
        maxCal : Int,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.filterDishes(
            selectedTaste,
            minPrice,
            maxPrice,
            minCal,
            maxCal,
            onSuccess = { allDishes ->
//                val filteredDishes =
//                    allDishes.filter { dish -> dish. in minCal..maxCal
//                }
//                val calSortedDish = filteredDishes.sortedBy { it.calories }
//                val sortedDishes = if (popular) {
//                    calSortedDish.sortedByDescending { it.orderCount }
//                } else {
//                    calSortedDish.sortedBy { it.calories }
//                }
                onSuccess(allDishes)
            },
            onFailure
        )
    }
}