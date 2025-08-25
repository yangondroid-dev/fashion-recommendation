package com.mdy.consumer.ui.delegate

import com.mdy.shared.data.vo.OrderItemVo

interface CartItemDelegate {

    fun onTapAddButton(cartItem : OrderItemVo)
    fun onTapMinusButton(cartItem: OrderItemVo)
    fun onTapDeleteButton(cartItem: OrderItemVo)
}