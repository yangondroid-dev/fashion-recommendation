package com.mdy.consumer.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.mdy.consumer.databinding.ActivityRestaurantDetailsBinding
import com.mdy.consumer.ui.adapters.FoodOrderListAdapter
import com.mdy.consumer.ui.delegate.FoodOrderDelegate
import com.mdy.shared.data.model.RestaurantModel
import com.mdy.shared.data.model.RestaurantModelImpl
import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.data.vo.RestaurantVo
import java.util.Locale
import kotlin.text.*

class ShopDetailsActivity : AppCompatActivity() , FoodOrderDelegate {
    private lateinit var mBinding : ActivityRestaurantDetailsBinding
    private lateinit var mOrderFoodAdapter : FoodOrderListAdapter
    private val mRestaurantModel : RestaurantModel = RestaurantModelImpl
    private var averageRating = 0f
    private var totalRating = 0
    private var dishId = ""
    private var restaurantId = ""
    private var restaurantName = ""

    companion object{
        private const val FOODID = "food id"
        private const val RESTID = "rest id"
        fun newIntent(context: Context, foodId : String,restaurantId : String): Intent{
            val intent = Intent(context,ShopDetailsActivity::class.java)
            intent.putExtra(FOODID,foodId)
            intent.putExtra(RESTID,restaurantId)
            return  intent
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityRestaurantDetailsBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        restaurantId = intent.getStringExtra(RESTID).toString()
        dishId = intent.getStringExtra(FOODID).toString()
        setUpRecyclerView()
        getFoodListFromNetwork()
        setUpListeners()
    }

    private fun setUpRecyclerView(){
        mOrderFoodAdapter = FoodOrderListAdapter(this)
        mBinding.rvFoodOrder.adapter = mOrderFoodAdapter
        mBinding.rvFoodOrder.layoutManager = GridLayoutManager(this,2,LinearLayoutManager.VERTICAL,false)

    }

    private fun setUpListeners(){
        mBinding.tvNavigateReviews.setOnClickListener {
            startActivity(ReviewsActivity.newReviewIntent(
                this,restaurantId,
                restName = restaurantName,
                totalRating = totalRating,
                average = averageRating
            ))
        }
    }

    private fun getFoodListFromNetwork(){
        mRestaurantModel.getDishListById(
            dishId,
            restaurantId,
            onSuccess = {
                mOrderFoodAdapter.setNewData(it)
            },
            onFailure = {

            }
        )

        mRestaurantModel.getSpecificRestaurant(
            restaurantId,
            onSuccess = { restaurant ->
                bindRestaurantData(restaurant)
            },
            onFailure = {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun bindRestaurantData(restaurant : RestaurantVo){
        totalRating = restaurant.totalRatings
        averageRating = restaurant.totalRatings.toFloat() / restaurant.totalReviews.toFloat()
        val roundedRating = when {
            averageRating.isNaN() -> "0.0"
            averageRating == 0f -> "0.0"
            else -> String.format(Locale.US, "%.1f", averageRating)
        }
        restaurantName = restaurant.name
        mBinding.tvPhone.text = restaurant.phoneNo
        mBinding.tvRestaurantName.text = restaurant.name
        mBinding.tvAddress.text = restaurant.address
        mBinding.ratingStar.rating = averageRating
        if (isDestroyed || isFinishing) return
        Glide.with(this)
            .load(restaurant.imageUrl)
            .into(mBinding.ivProfileImage)
        mBinding.tvAverageRating.text = roundedRating
        if (restaurant.open){
            mBinding.tvIsOpen.visibility = View.GONE
        }else{
            mBinding.tvIsOpen.visibility = View.VISIBLE
            mBinding.tvIsOpen.text = "Temporarily Closed"
        }
    }

    override fun onTapFoodOrder(productVo: ProductVo) {
        startActivity(
            FashionDetailsActivity.newIntent(
            this,
            id = productVo.id,
            restaurantId = restaurantId,
            dishImage = productVo.imageUrl,
        ))
    }
}