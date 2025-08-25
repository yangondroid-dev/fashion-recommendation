package com.hhm.fashion.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.mdy.shared.data.model.AuthModel
import com.mdy.shared.data.model.AuthModelImpl
import com.mdy.shared.data.model.RestaurantModel
import com.mdy.shared.data.model.RestaurantModelImpl
import com.mdy.shared.data.vo.ReviewVo
import com.hhm.fashion.R
import com.hhm.fashion.databinding.ActivityReviewsBinding
import com.hhm.fashion.ui.adapters.ReviewListAdapter
import com.hhm.fashion.ui.fragments.SharedPreferencesHelper
import java.util.Locale

class ReviewsActivity : AppCompatActivity() {

    private lateinit var mReviewsBinding: ActivityReviewsBinding
    private lateinit var mReviewAdapter : ReviewListAdapter
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private val restaurantModel : RestaurantModel = RestaurantModelImpl
    private val mAuthModel : AuthModel = AuthModelImpl
    private var currentUserId = ""
    private var averageRating : Float = 0f
    private var totalRating = 0
    private var mRestaurantId : String = ""

    companion object{
        private const val RESTID = "restId"
        private const val TOTAL_RATING = "total rating"
        private const val AVERAGE = "average rating"

        fun newReviewIntent(context: Context, restaurantId: String, average : Float, totalRating : Int) : Intent {
            val intent = Intent(context,ReviewsActivity::class.java)
            intent.putExtra(RESTID,restaurantId)
            intent.putExtra(AVERAGE,average)
            intent.putExtra(TOTAL_RATING,totalRating)
            return intent
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mReviewsBinding = ActivityReviewsBinding.inflate(layoutInflater)
        setContentView(mReviewsBinding.root)
        sharedPreferencesHelper = SharedPreferencesHelper(this)

        mRestaurantId = intent.getStringExtra(RESTID).toString()
        totalRating = intent.getIntExtra(TOTAL_RATING,0)
        averageRating = intent.getFloatExtra(AVERAGE,0f)
        currentUserId = mAuthModel.getCurrentUserId().toString()
        val roundedRating = when {
            averageRating.isNaN() -> "0.0"
            averageRating == 0f -> "0.0"
            else -> String.format(Locale.US, "%.1f", averageRating)
        }
        mReviewsBinding.tvRatingInCard.text = roundedRating
        mReviewsBinding.tvStarInCard.rating = averageRating
        mReviewsBinding.tvAllRatings.text = buildString {
            append("All Ratings")
            append("(")
            append(totalRating)
            append(")")
        }
        setUpToolbar()
        setUpReviewRecycler()
        setUpListeners()
        setUpNetworkCall()
    }

    private fun setUpToolbar() {
        setSupportActionBar(mReviewsBinding.toolBar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.cross)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            android.R.id.home -> {
                onBackPressed()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setUpNetworkCall(){
        getReviews()
    }

    private fun getReviews(){
        restaurantModel.getReviews(
            restaurantId = mRestaurantId,
            onSuccess = { reviews ->
                calculateRatingDistribution(reviews)
                mReviewAdapter.setNewReviews(reviews)
            }, onFailure = {
                Toast.makeText(this, "Failed $it", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun setUpListeners(){

    }

    private fun calculateRatingDistribution(reviews: List<ReviewVo>) {
        val totalReviews = reviews.size

        if (totalReviews == 0) return // Avoid division by zero

        // Get counts for each rating, defaulting to 0 if not found
        val count5 = reviews.filter { review -> review.rating == 5 }
        val count4 = reviews.filter { review -> review.rating == 4 }
        val count3 = reviews.filter { review -> review.rating == 3 }
        val count2 = reviews.filter { review -> review.rating == 2 }
        val count1 = reviews.filter { review -> review.rating == 1 }

        mReviewsBinding.ratingProgressBar5.max = totalReviews
        mReviewsBinding.ratingProgressBar4.max = totalReviews
        mReviewsBinding.ratingProgressBar3.max = totalReviews
        mReviewsBinding.ratingProgressBar2.max = totalReviews
        mReviewsBinding.ratingProgressBar1.max = totalReviews

        mReviewsBinding.ratingProgressBar5.progress = count5.size
        mReviewsBinding.ratingProgressBar4.progress = count4.size
        mReviewsBinding.ratingProgressBar3.progress = count3.size
        mReviewsBinding.ratingProgressBar2.progress = count2.size
        mReviewsBinding.ratingProgressBar1.progress = count1.size
    }

    private fun setUpReviewRecycler(){
        mReviewAdapter = ReviewListAdapter()
        mReviewsBinding.rvReviews.adapter = mReviewAdapter
        mReviewsBinding.rvReviews.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)
    }

}