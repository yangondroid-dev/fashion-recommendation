package com.mdy.consumer.ui.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mdy.consumer.databinding.FragmentSaveBinding
import com.mdy.consumer.ui.activities.FashionDetailsActivity
import com.mdy.consumer.ui.adapters.FashionListAdapter
import com.mdy.consumer.ui.delegate.FoodDelegate
import com.mdy.shared.data.model.FashionModel
import com.mdy.shared.data.model.FashionModelImpl
import com.mdy.shared.data.vo.ProductVo

class SaveFragment : Fragment(), FoodDelegate {

    private lateinit var mFoodListAdapter : FashionListAdapter
    private lateinit var mBinding : FragmentSaveBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private var userId = ""
    private val mFashionModel : FashionModel = FashionModelImpl

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = FragmentSaveBinding.inflate(layoutInflater)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        userId = sharedPreferencesHelper.getLocalData()?.id ?: ""

        setUpRecyclerView()
        getWishListFromNetwork()
    }

    override fun onResume() {
        super.onResume()
        getWishListFromNetwork()
    }

    private fun setUpRecyclerView(){
        mFoodListAdapter = FashionListAdapter(this)
        mBinding.rvWishList.adapter = mFoodListAdapter
        mBinding.rvWishList.layoutManager = GridLayoutManager(requireContext(),2,RecyclerView.VERTICAL,false)
    }

    override fun onTapFood(food: ProductVo) {
        startActivity(FashionDetailsActivity.newIntent(requireContext(),food.id,food.restaurantId,food.imageUrl))
    }

    private fun getWishListFromNetwork(){
        mFashionModel.getWishListItems(
            userId,
            onSuccess = {
                mFoodListAdapter.setNewData(it)
            },
            onFailure = {

            }
        )
    }
}