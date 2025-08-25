package com.mdy.shared.data.model

import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.network.CloudFireStoreApi
import com.mdy.shared.network.CloudFireStoreApiImpl

object OrderModelImpl : OrderModel{
    override var mFirebaseApi: CloudFireStoreApi = CloudFireStoreApiImpl

    override fun saveUserProfile(
        order: ProductVo,
        userId: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.saveUserProfile(order, userId,onSuccess, onFailure)
    }


    override fun updateOrderStatus(
        orderId: String,
        orderStatus: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseApi.updateOrderStatus(orderId, orderStatus, onSuccess, onFailure)
    }
}