package com.hhm.fashion.ui.activities

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.hhm.fashion.R
import com.hhm.fashion.databinding.ActivityAddItemBinding
import com.mdy.shared.data.model.FashionModel
import com.mdy.shared.data.model.FashionModelImpl
import com.mdy.shared.data.model.RestaurantModel
import com.mdy.shared.data.model.RestaurantModelImpl
import com.mdy.shared.data.vo.ProductVo

class AddItemActivity : AppCompatActivity() {

    private lateinit var mBinding : ActivityAddItemBinding
    private lateinit var imageUri : Uri
    private var imageUrlForUpdate = ""
    private val mRestaurantModel : RestaurantModel = RestaurantModelImpl
    private var restaurantId = ""
    private var restaurantName = ""
    private var dishId = ""
    private var mIsUpdate = false
    private var isImageSelected = false
    private val mFashionModel : FashionModel = FashionModelImpl
    private var selectedStyle = ""
    private var selectedCategory = ""
    private var mAverageRating = 0.0
    private var mRatingCount = 0
    private var mViewCount = 0
    private var mSelectedGender = true
    private var mOrderCount = 0

    private lateinit var categoryList : List<String>

    companion object{
        private const val ISUPDATE = "isUpdate"
        private const val DISHID = "dishId"
        private const val RESTNAME = "restaurantName"
        private const val RESTAURANT = "restaurantId"
        fun newIntent(
            context:Context,
            restaurantId: String,
            isUpdate : Boolean,
            dishId: String,
            restaurantName : String
        ) : Intent{
            val intent = Intent(context,AddItemActivity::class.java)
            intent.putExtra(RESTAURANT,restaurantId)
            intent.putExtra(ISUPDATE,isUpdate)
            intent.putExtra(DISHID,dishId)
            intent.putExtra(RESTNAME,restaurantName)
            return intent
        }
    }

    private val requestGalleryPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            openImageFromGallery()
        } else {
            Toast.makeText(this, "Permission error", Toast.LENGTH_SHORT).show()
        }
    }

    private val openGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            val selectedImageUri: Uri? = data?.data
            if (selectedImageUri != null) {
                if(!mIsUpdate){
                    imageUri = selectedImageUri
                    isImageSelected = true
                    mBinding.ivDishImage.setImageURI(imageUri)
                }
                else{
                    imageUri = selectedImageUri
                    mRestaurantModel.updateAndUploadImage(
                        imageUri,
                        onSuccess = {
                            imageUrlForUpdate = it
                            mBinding.ivDishImage.setImageURI(imageUri)
                        }, onFailure = {
                            Toast.makeText(this, "Failed to update image", Toast.LENGTH_SHORT)
                                .show()
                        }
                    )
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityAddItemBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        categoryList = resources.getStringArray(R.array.category_list).toList()
        restaurantId = intent.getStringExtra(RESTAURANT).toString()
        dishId = intent.getStringExtra(DISHID).toString()
        mIsUpdate = intent.getBooleanExtra(ISUPDATE,false)
        restaurantName = intent.getStringExtra(RESTNAME).toString()
        if(mIsUpdate){
            mBinding.btnSave.visibility = View.GONE
            mBinding.btnUpdate.visibility = View.VISIBLE
            fetchAndDisplayDishData(dishId)
        }
        bindSpinner()
        setUpListeners()
        bindRadioGroup()
    }

    private fun setUpListeners(){
        mBinding.ivDishImage.setOnClickListener {
            if(!mIsUpdate){
                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.READ_MEDIA_IMAGES
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    // Permission already granted, open gallery
                    openImageFromGallery()
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                        requestGalleryPermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
                    }else{
                        requestGalleryPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                    }
                }
            }
            else{
                openImageFromGallery()
            }
        }

        mBinding.btnSave.setOnClickListener {
            if(validateInputs()){
                showLoading()
                mRestaurantModel.updateAndUploadImage(
                    imageUri,
                    onSuccess = { imageUrl ->
                        val dish = getDishVo()
                        dish.imageUrl = imageUrl
                        mRestaurantModel.addNewDish(
                            dish,
                            onSuccess = {
                                showToastMessage(it)
                                finish()
                            },
                            onFailure = {
                                hideLoading()
                                showToastMessage(it)
                            }
                        )
                    },
                    onFailure = {
                        hideLoading()
                        showToastMessage(it)
                    }
                )

            }
        }

        mBinding.btnUpdate.setOnClickListener {
            showLoading()
            val dish = getUpdatedDishVo()
            mRestaurantModel.addNewDish(
                dish,
                onSuccess = {
                    showToastMessage(it)
                    finish()
                },
                onFailure = {
                    hideLoading()
                    showToastMessage(it)
                }
            )
        }
        mBinding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun fetchAndDisplayDishData(dishId: String) {
        mFashionModel.getSpecificProduct(
            dishId,
            onSuccess = { dish -> updateUiWithDishData(dish) },
            onFailure = {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun updateUiWithDishData(dish: ProductVo) {
        with(mBinding) {
            etDishName.setText(dish.name)
            mBinding.activeCheckbox.isChecked = dish.available
            mSelectedGender = dish.gender
            etPrice.setText(dish.price.toString())
            etColor.setText(dish.color)
            etSize.setText(dish.size)
            etDescription.setText(dish.description)
            activeCheckbox.isChecked = dish.available
            imageUrlForUpdate = dish.imageUrl
            updateSpinnerSelection(dish.category)
            loadDishImage(dish.imageUrl)
            mOrderCount = dish.orderCount
            bindRadioGroup()
        }
    }

    private fun updateSpinnerSelection(taste: String?) {
        val position = categoryList.indexOf(taste)
        if (position >= 0) {
            mBinding.spinnerCategory.setSelection(position)
        } else {
            showToastMessage("Taste not found in list")
        }
    }

    private fun bindRadioGroup() {
        if(mSelectedGender){
            mBinding.rgGender.check(mBinding.rbMen.id)
        }else{
            mBinding.rgGender.check(mBinding.rbWomen.id)
        }

        mBinding.rgGender.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbMen -> {
                    mSelectedGender = true
                }

                R.id.rbWomen -> {
                    mSelectedGender = false
                }
            }
        }
    }

    private fun loadDishImage(imageUrl: String?) {
        imageUrl?.let { url ->
            Glide.with(this)
                .load(url)
                .placeholder(R.drawable.placeholder) // Add placeholder
                .into(mBinding.ivDishImage)
        } ?: mBinding.ivDishImage.setImageResource(R.drawable.placeholder)
    }

    private fun bindSpinner(){
        ArrayAdapter.createFromResource(
            this,
            R.array.category_list,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            mBinding.spinnerCategory.adapter = adapter
        }

        ArrayAdapter.createFromResource(
            this,
            R.array.style_list,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            mBinding.spinnerStyle.adapter = adapter
        }

        mBinding.spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedCategory = parent.getItemAtPosition(position).toString()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {

            }
        }

        mBinding.spinnerStyle.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedStyle = parent.getItemAtPosition(position).toString()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {

            }
        }
    }

    private fun openImageFromGallery(){
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        openGalleryLauncher.launch(galleryIntent)
    }

    private fun getDishVo() : ProductVo {
        return ProductVo(
            System.currentTimeMillis().toString(),
            mBinding.etDishName.text.toString(),
            restaurantId,
            description = mBinding.etDescription.text.toString(),
            price = mBinding.etPrice.text.toString().toInt(),
            imageUrl = "",
            restaurantName = restaurantName,
            available = mBinding.activeCheckbox.isChecked,
            orderCount = 0,
            category = selectedCategory,
            color = mBinding.etColor.text.toString(),
            size = mBinding.etSize.text.toString(),
            style = selectedStyle,
            gender = mSelectedGender,
            averageRating = 0.0,
            ratingCount = 0,
            viewCount = 0
        )
    }

    private fun getUpdatedDishVo() : ProductVo{
        return ProductVo(
            dishId,
            mBinding.etDishName.text.toString(),
            restaurantId,
            available = mBinding.activeCheckbox.isChecked,
            description = mBinding.etDescription.text.toString(),
            price = mBinding.etPrice.text.toString().toInt(),
            imageUrl = imageUrlForUpdate,
            restaurantName = restaurantName,
            orderCount = mOrderCount,
            category = selectedCategory,
            color = mBinding.etColor.text.toString(),
            size = mBinding.etSize.text.toString(),
            gender = mSelectedGender,
            style = selectedStyle,
            averageRating = mAverageRating,
            ratingCount = mRatingCount,
            viewCount = mViewCount,
        )
    }

    private fun validateInputs() : Boolean{
         when{
             !isImageSelected -> {
                 showToastMessage("Please select photo")
                 return false
             }
             mBinding.etDishName.text.toString().isEmpty() -> {
                 mBinding.tlDishName.error = "require"
                 return false
             }
             mBinding.etColor.text.toString().isEmpty() -> {
                 mBinding.tlCalories.error = "require"
                 return false
             }
             mBinding.etPrice.text.toString().isEmpty() -> {
                 mBinding.tlPrice.error = "require"
                 return false
             }

            else -> return true
        }
    }

    private fun showToastMessage(message: String){
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showLoading(){
        mBinding.progressLoading.visibility = View.VISIBLE
        mBinding.llSaveCancel.visibility = View.GONE
    }

    private fun hideLoading(){
        mBinding.progressLoading.visibility = View.GONE
        mBinding.llSaveCancel.visibility = View.VISIBLE
    }
}