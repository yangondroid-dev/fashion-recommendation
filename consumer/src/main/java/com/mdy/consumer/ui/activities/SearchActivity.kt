package com.mdy.consumer.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mdy.consumer.R
import com.mdy.consumer.databinding.ActivitySearchBinding
import com.mdy.consumer.ui.adapters.FashionListAdapter
import com.mdy.consumer.ui.delegate.FoodDelegate
import com.mdy.shared.data.model.FashionModel
import com.mdy.shared.data.model.FashionModelImpl
import com.mdy.shared.data.vo.ProductVo
import java.util.concurrent.TimeUnit
import com.jakewharton.rxbinding4.widget.textChanges
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers

class SearchActivity : AppCompatActivity() , FoodDelegate {

    private lateinit var mBinding : ActivitySearchBinding
    private val mFashionModel : FashionModel = FashionModelImpl
    private lateinit var mFoodListAdapter: FashionListAdapter
    private val disposables = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivitySearchBinding.inflate(layoutInflater)
        postponeEnterTransition()
        setContentView(mBinding.root)
        setUpToolbar()
        setUpRecyclerView()
        setUpListeners()
        mBinding.rlSearch.viewTreeObserver.addOnPreDrawListener {
            startPostponedEnterTransition()
            true
        }
    }

    override fun onResume() {
        super.onResume()
        mBinding.etSearch.requestFocus()
    }

    override fun finishAfterTransition() {
        val data = Intent()
        setResult(RESULT_OK, data)
        super.finishAfterTransition()
    }

    private fun setUpToolbar() {
        setSupportActionBar(mBinding.toolBar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        val icon = ContextCompat.getDrawable(this, R.drawable.back_ios_black)?.mutate()
        icon?.setTintList(
            ContextCompat.getColorStateList(this, R.color.icon_black)
        )
        supportActionBar?.setHomeAsUpIndicator(icon)
    }

    private fun setUpListeners(){
        mBinding.etSearch.textChanges()
            .debounce(800L, TimeUnit.MILLISECONDS)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { text ->
                    if(text.isNotEmpty())
                        searchDishesByName(text.toString())
                },
                { error ->
                    Toast.makeText(this, error.message, Toast.LENGTH_SHORT).show()
                }
            )
            .let { disposables.add(it) }
    }

    private fun setUpRecyclerView(){
        mFoodListAdapter = FashionListAdapter(this)
        mBinding.rvDishes.adapter = mFoodListAdapter
        mBinding.rvDishes.layoutManager = GridLayoutManager(this,2,
            RecyclerView.VERTICAL,false)
    }

    private fun searchDishesByName(text: String){
        mFashionModel.searchDishesByName(
            text,
            onSuccess = {
                mFoodListAdapter.setNewData(it)
            },
            onFailure = {

            }
        )
    }

    override fun onTapFood(food: ProductVo) {
        startActivity(ShopDetailsActivity.newIntent(this,food.id,food.restaurantId))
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
}