package com.hhm.consumer.ui.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mdy.shared.data.model.FashionModel
import com.mdy.shared.data.model.FashionModelImpl
import com.mdy.shared.data.vo.ProductVo

class FoodViewModel : ViewModel() {
    private val _dishes = MutableLiveData<List<ProductVo>>()
    val dishes: LiveData<List<ProductVo>> = _dishes
    private val mFashionModel : FashionModel = FashionModelImpl
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    var popular : Boolean = false
    var minCalories : Int = 100
    var maxCalories : Int = 600
    var selectedTaste: String? = null
    var minPrice: Int = 2000  // Default minimum
    var maxPrice: Int = 50000

    fun applyFilters() {
        Log.d("Switch", "$popular")
        // Call your existing interface implementation
        mFashionModel.filterDishes(
            popular = popular,
            selectedTaste = selectedTaste ?: "",
            minPrice = minPrice,
            maxPrice = maxPrice,
            minCal = minCalories,
            maxCal = maxCalories,
            onSuccess = { filteredDishes ->
                _dishes.postValue(filteredDishes)
            },
            onFailure = { error ->
                _errorMessage.postValue(error)
            }
        )
    }

    fun resetFilters() {
        popular = false
        selectedTaste = null
        minPrice = 2000
        maxPrice = 50000
        minCalories = 100
        maxCalories = 600
        mFashionModel.filterDishes(
            popular = popular,
            selectedTaste = "",
            minPrice = 0,
            maxPrice = Int.MAX_VALUE,
            minCal = 100,
            maxCal = 600,
            onSuccess = { allDishes ->
                _dishes.postValue(allDishes)
            },
            onFailure = { error ->
                _errorMessage.postValue(error)
            }
        )
    }
}