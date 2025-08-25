package com.mdy.consumer.ui.delegate

import com.mdy.shared.data.vo.ProductVo

interface FoodOrderDelegate {

    fun onTapFoodOrder(dishVo: ProductVo)
}