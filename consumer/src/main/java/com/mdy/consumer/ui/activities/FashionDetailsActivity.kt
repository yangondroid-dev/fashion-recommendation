package com.mdy.consumer.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.mdy.consumer.databinding.ActivityFoodDetailsBinding
import com.mdy.consumer.ui.fragments.SharedPreferencesHelper
import com.mdy.shared.data.model.FashionModel
import com.mdy.shared.data.model.FashionModelImpl
import com.mdy.shared.data.vo.CartItemVo
import com.mdy.shared.data.vo.FavoriteItemVo
import com.mdy.consumer.R
import com.mdy.consumer.ui.fragments.LoadingDialogFragment
import com.mdy.shared.data.model.OrderModel
import com.mdy.shared.data.model.OrderModelImpl
import com.mdy.shared.data.model.RestaurantModel
import com.mdy.shared.data.model.RestaurantModelImpl
import com.mdy.shared.data.vo.ProductVo
import com.mdy.shared.data.vo.ReviewVo

class FashionDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFoodDetailsBinding
    private val mFashionModel : FashionModel = FashionModelImpl
    private val restaurantModel : RestaurantModel = RestaurantModelImpl
    private val mOrderModel : OrderModel = OrderModelImpl
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private lateinit var loadingDialog: LoadingDialogFragment
    private var isFilled = false
    private var mDishId = ""
    private var userId = ""
    private var mRestId = ""
    private var dishImage = ""
    private var itemCount = 1
    private var available = true

    companion object{
        private const val ID = "id"
        private const val RESTID = "restaurant id"
        private const val IMAGE = "image"
        fun newIntent(
            context: Context,id : String,restaurantId : String,dishImage : String): Intent{
            val intent = Intent(context,FashionDetailsActivity::class.java)
            intent.putExtra(ID,id)
            intent.putExtra(RESTID,restaurantId)
            intent.putExtra(IMAGE,dishImage)
            return  intent
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFoodDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sharedPreferencesHelper = SharedPreferencesHelper(this)
        loadingDialog = LoadingDialogFragment()
        userId = sharedPreferencesHelper.getLocalData()?.id ?: ""
        mDishId = intent.getStringExtra(ID).toString()
        mRestId = intent.getStringExtra(RESTID).toString()
        dishImage = intent.getStringExtra(IMAGE).toString()
        getFoodById()
        setUpListeners()
        getReviews()
    }

    private fun getFoodById(){
        Glide.with(this)
            .load(dishImage)
            .into(binding.ivDishImage)

        mFashionModel.getSpecificProduct(
            mDishId,
            onSuccess = {
                //saveUserProfile(it)
                available = it.available
                if (!available){
                    binding.btnAddToCart.apply {
                        background = ContextCompat.getDrawable(context, R.drawable.background_disabled_button)
                        isEnabled = false
                    }
                }
                else{
                    binding.btnAddToCart.apply {
                        isEnabled = true
                    }
                }
                binding.tvStyle.text = it.style
                binding.tvTitle.text = it.name
                binding.tvFoodPrice.text = buildString {
                    append("MMK ")
                    append(it.price)
                }
                binding.tvCategory.text = it.category
                binding.tvDescription.text = it.description
                Glide.with(this)
                    .load(dishImage)
                    .into(binding.ivDishImage)

                if(it.available){
                    binding.flNotAvailable.visibility = View.GONE
                }else{
                    binding.flNotAvailable.visibility = View.VISIBLE
                }
            },
            onFailure = {
                Toast.makeText(this, "Check your internet connection", Toast.LENGTH_SHORT).show()
            }
        )

        mFashionModel.getWishListItemsCount(
            userId,
            onSuccess = { wishlist ->
                if(wishlist.isNotEmpty()){
                    val isDishInWishlist = wishlist.any { it.dishId == mDishId }
                    if (isDishInWishlist) {
                        isFilled = true
                        binding.ivFavorite.setImageResource(R.drawable.filled_heart)
                    } else {
                        isFilled = false
                        binding.ivFavorite.setImageResource(R.drawable.empty_heart)

                    }
                }
            },
            onFailure = {

            }
        )
    }

    private fun getReviews(){
        restaurantModel.getReviewsForUser(
            userId = userId,
            fashionId = mDishId,
            onSuccess = { reviews ->
                val hasUserReviewed = reviews.any { it.userId == userId }
                binding.llAddReview.visibility = if (hasUserReviewed) View.GONE else View.VISIBLE
            }, onFailure = {
                Toast.makeText(this, "Failed $it", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun saveUserProfile(product : ProductVo){
        mOrderModel.saveUserProfile(product,userId, onSuccess = {}, onFailure = {})
    }

    private fun setUpListeners(){
        binding.ivBackButton.setOnClickListener {
            finish()
        }

        binding.ivAdd.setOnClickListener{
            itemCount += 1
            binding.tvItemCount.text = itemCount.toString()
        }

        binding.btnAddReview.setOnClickListener {
            loadingDialog.show(supportFragmentManager, "LoadingDialog")

            restaurantModel.addNewReview(
                getReviewVo(),
                onSuccess = {
                    loadingDialog.dismiss()
                    binding.llAddReview.visibility = View.GONE
                    Toast.makeText(this, "Rating added!", Toast.LENGTH_SHORT).show()
                },
                onFailure = { message ->
                    loadingDialog.dismiss()
                    Toast.makeText(this, "Fail $message", Toast.LENGTH_SHORT).show()
                }
            )
        }

        binding.ivRemove.setOnClickListener {
            if(itemCount > 1){
                itemCount -= 1
                binding.tvItemCount.text = itemCount.toString()
            }
        }

        binding.ivFavorite.setOnClickListener {
            if (isFilled) {
                removeItemFromWishList()
                binding.ivFavorite.setImageResource(R.drawable.empty_heart) // Set to empty heart
            } else {
                addToWishList()
                binding.ivFavorite.setImageResource(R.drawable.filled_heart) // Set to filled heart
            }
            isFilled = !isFilled
        }

        binding.btnAddToCart.setOnClickListener {

            mFashionModel.getFoodCartItems(
                userId,
                onSuccess = { items ->

                },
                onFailure = {
                    Toast.makeText(this, "Food Cart Item Error", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun addToWishList(){
        val favoriteItem  = FavoriteItemVo(dishId = mDishId, restaurantId = mRestId)
        mFashionModel.addItemToWishList(
            userId,
            favoriteItem,
            onSuccess = {
                Toast.makeText(this, "Added to Wishlist", Toast.LENGTH_SHORT).show()
            }, onFailure = {
                Toast.makeText(this, "Failed to add", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun getReviewVo() : ReviewVo {
        return ReviewVo(
            mDishId,
            userId = userId,
            binding.newRating.rating.toInt(),
            userName = "Moe",
            "",
            System.currentTimeMillis()
        )
    }

    private fun removeItemFromWishList(){
        mFashionModel.removeItemFromWishList(
            userId,
            mDishId,
            onSuccess = {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            },
            onFailure = {
                Toast.makeText(this, "Failed to remove", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun getOrderItem() : CartItemVo{
        return CartItemVo(
            dishId = mDishId,
            restaurantId = mRestId,
            quantity = itemCount,
            addedAt = System.currentTimeMillis()
        )
    }
}