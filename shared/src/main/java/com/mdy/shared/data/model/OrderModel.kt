package com.mdy.shared.data.model

import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.network.CloudFireStoreApi

interface OrderModel {

    var mFirebaseApi : CloudFireStoreApi

    fun saveUserProfile(
        order : ProductVo,
        userId : String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun updateOrderStatus(
        orderId : String,
        orderStatus : String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    )
}