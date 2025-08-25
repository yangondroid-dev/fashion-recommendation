package com.mdy.consumer.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityOptionsCompat
import androidx.core.view.children
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.hhm.consumer.ui.viewmodel.FoodViewModel
import com.mdy.consumer.databinding.BottomSheetFilterBinding
import com.mdy.consumer.databinding.FragmentHomeBinding
import com.mdy.consumer.ui.activities.FashionDetailsActivity
import com.mdy.consumer.ui.activities.ShopDetailsActivity
import com.mdy.consumer.ui.activities.SearchActivity
import com.mdy.consumer.ui.adapters.FashionListAdapter
import com.mdy.consumer.ui.delegate.FoodDelegate
import com.mdy.consumer.ui.delegate.RestaurantDelegate
import com.mdy.shared.data.model.FashionModel
import com.mdy.shared.data.model.FashionModelImpl
import com.mdy.shared.data.model.RestaurantModel
import com.mdy.shared.data.model.RestaurantModelImpl
import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.data.vo.RecommendationResult
import com.mdy.shared.location.LocationModel
import com.mdy.shared.recommendation.RecommendationService
import kotlinx.coroutines.launch

class HomeFragment : Fragment() , FoodDelegate, RestaurantDelegate {
    private lateinit var viewModel: FoodViewModel
    private lateinit var mBinding : FragmentHomeBinding
    private val mFoodModel : FashionModel = FashionModelImpl
    private lateinit var mPopularFashionListAdapter : FashionListAdapter
    private lateinit var mFashionListAdapter : FashionListAdapter
    private val mRestaurantModel : RestaurantModel = RestaurantModelImpl
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private lateinit var locationUtil : LocationModel
    private var userId = ""
    private var mPhone = ""
    private var mName = ""
    private var address : String = ""
    private var fcmKey = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = FragmentHomeBinding.inflate(layoutInflater)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        locationUtil = LocationModel(requireContext())
        userId = sharedPreferencesHelper.getLocalData()?.id ?: ""
        fcmKey = sharedPreferencesHelper.getLocalData()?.fcmKey ?: ""
        setUpRecyclerView()
        initializeViewModel()
        loadRecommendations()
        getNetworkCall()
        setUpListeners()
    }

    private fun initializeViewModel(){
        viewModel = ViewModelProvider(this)[FoodViewModel::class.java]
        viewModel.resetFilters()
    }

    private fun setUpRecyclerView(){
        mFashionListAdapter = FashionListAdapter(this)
        mBinding.rvFoodList.adapter = mFashionListAdapter
        mBinding.rvFoodList.layoutManager = GridLayoutManager(requireContext(), 2)

        mPopularFashionListAdapter = FashionListAdapter(this)
        mBinding.rvPopular.adapter = mPopularFashionListAdapter
        mBinding.rvPopular.layoutManager = LinearLayoutManager(requireContext(),LinearLayoutManager.HORIZONTAL,false)
    }

    private fun getNetworkCall(){
        mBinding.shimmerFilter.visibility = View.VISIBLE
        mBinding.shimmerFilter.startShimmer()

        mBinding.shimmerPopular.visibility = View.VISIBLE
        mBinding.shimmerPopular.startShimmer()
        mFoodModel.getPopularFashion(
            onSuccess = {
                mBinding.shimmerPopular.stopShimmer()
                mBinding.shimmerPopular.visibility = View.GONE
                mPopularFashionListAdapter.setNewData(it)
            },
            onFailure = {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        )
        //get user phone, name and address
        mRestaurantModel.getSpecificUser(
            userId,
            onSuccess = { userData ->
                address = userData.address
                mName = userData.name
                mPhone = userData.phoneNo
                mBinding.tvLocation.text = address
                sharedPreferencesHelper.saveAddressAndPhone(mPhone,address)
            },
            onFailure = {
                Toast.makeText(requireContext(), "Check connection", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun loadRecommendations() {
        lifecycleScope.launch {
            // try ထဲက code တွေလုပ်‌နေတဲ့ချိန် error တက်ရင် catch က အလုပ်ထလုပ်မယ်
            try {
                val recommendationService = RecommendationService(userId)
                val recommendedProducts: List<RecommendationResult> =
                    recommendationService.getContentBasedRecommendations()
                val productList = recommendedProducts.map { it.toProductVo() }
                mBinding.shimmerFilter.stopShimmer()
                mBinding.shimmerFilter.visibility = View.GONE
                mFashionListAdapter.setNewData(productList)

            } catch (e: Exception) {
                e.printStackTrace()
                // Show error message or empty state
            }
        }
    }

    private fun RecommendationResult.toProductVo(): ProductVo {
        return ProductVo(
            id = this.product.id, // Map fields accordingly
            name = this.product.name,
            price = this.product.price,
            description = this.product.description,
            category = this.product.category,
            style = this.product.style,
            gender = this.product.gender,
            averageRating = this.product.averageRating,
            viewCount = this.product.viewCount,
            ratingCount = this.product.ratingCount,
            imageUrl = this.product.imageUrl
        )
    }

    private fun setUpListeners(){

        mBinding.rlSearch.setOnClickListener {
            val intent = Intent(requireContext(), SearchActivity::class.java)

            val pairs = arrayOf(
                androidx.core.util.Pair.create(mBinding.rlSearch as View, "shared_search_container"),
                androidx.core.util.Pair.create(mBinding.ivSearch as View, "shared_search_icon")
            )

            val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                requireActivity(),  // Must use Activity, not Context
                *pairs  // Spread operator for varargs
            )

            startActivity(intent, options.toBundle())
        }
    }

    override fun onTapFood(food: ProductVo) {
        startActivity(FashionDetailsActivity.newIntent(requireContext(),food.id,food.restaurantId,food.imageUrl))
    }

    override fun onTapRestaurant(restaurantId: String) {
        startActivity(ShopDetailsActivity.newIntent(requireContext(),"",restaurantId))
    }
}
