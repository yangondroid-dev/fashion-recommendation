package com.mdy.shared.data.model

import com.mdy.shared.data.vo.CartItemVo
import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.data.vo.FavoriteItemVo
import com.mdy.shared.data.vo.OrderItemVo
import com.mdy.shared.data.vo.OrderVo
import com.mdy.shared.network.CloudFireStoreApi

interface FashionModel {

    var mFirebaseApi : CloudFireStoreApi

    fun getSpecificProduct(
        dishId : String,
        onSuccess: (dish: ProductVo) -> Unit,
        onFailure: (String) -> Unit
    )

    fun deleteDishById(
        dishId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getPopularFashion(
        onSuccess: (dish: List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun addItemToCart(
        userId : String,
        item: CartItemVo,
        onSuccess: (String) -> Unit,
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
        dishId: String,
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

    fun searchDishesByName(
        name : String,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    )

    fun filterDishes(
        popular : Boolean,
        selectedTaste: String,
        minPrice: Int,
        maxPrice: Int,
        minCal : Int,
        maxCal : Int,
        onSuccess: (List<ProductVo>) -> Unit,
        onFailure: (String) -> Unit
    )
}