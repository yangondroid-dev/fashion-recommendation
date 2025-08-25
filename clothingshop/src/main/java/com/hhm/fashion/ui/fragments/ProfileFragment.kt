package com.hhm.fashion.ui.fragments

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mdy.shared.data.model.AuthModel
import com.mdy.shared.data.model.AuthModelImpl
import com.mdy.shared.data.model.RestaurantModel
import com.mdy.shared.data.model.RestaurantModelImpl
import com.mdy.shared.data.vo.RestaurantVo
import com.mdy.shared.location.LocationModel
import com.hhm.fashion.R
import com.hhm.fashion.databinding.BottomSheetUpdatePhotoBinding
import com.hhm.fashion.databinding.DialogEditProfileBinding
import com.hhm.fashion.databinding.FragmentProfileBinding
import com.hhm.fashion.ui.activities.LoginActivity
import com.hhm.fashion.ui.activities.ReviewsActivity
import java.util.Locale

class ProfileFragment : Fragment() {

    private lateinit var binding : FragmentProfileBinding
    private val mAuthModel : AuthModel = AuthModelImpl
    private lateinit var locationUtility : LocationModel
    private val mRestaurantModel : RestaurantModel = RestaurantModelImpl
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private lateinit var imageUri : Uri
    private var mRestaurantId : String = ""
    private var status : Boolean = false
    private var latitude : Double = 0.0
    private var longitude: Double = 0.0
    private var averageRating = 0f
    private var totalRating = 0
    private lateinit var locationPermissionLauncher: ActivityResultLauncher<String>

    private val requestGalleryPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            openImageFromGallery()
        } else {
            Toast.makeText(requireContext(), "Permission error", Toast.LENGTH_SHORT).show()
        }
    }

    private val openGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val selectedImageUri: Uri? = data?.data
            if (selectedImageUri != null) {
                imageUri = selectedImageUri
                binding.loadingProgress.visibility = View.VISIBLE
                mRestaurantModel.updateAndUploadImage(
                    imageUri,
                    onSuccess = {
                        mRestaurantModel.updateProfile(
                            mRestaurantId,
                            it,
                            onSuccess = { value ->
                                binding.loadingProgress.visibility = View.GONE
                                showToastMessage(value)
                            },
                            onFailure = { error ->
                                binding.loadingProgress.visibility = View.GONE
                                showToastMessage(error)
                            }
                        )
                    }, onFailure = {
                        binding.loadingProgress.visibility = View.GONE
                        showToastMessage(it)
                    }
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        locationPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                if (isGranted) {
                    updateLocationToFireBase()
                } else {
                    // Handle permission denied case
                }
            }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(layoutInflater)
        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        locationUtility = LocationModel(requireContext())
        mRestaurantId = sharedPreferencesHelper.getLocalData()?.id ?: ""
        return  binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        getNetworkCall()
        setUpListeners()
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private fun showContactUsDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Contact Us")
            .setMessage("""
            Thank you for using our app! 
            We're here to help with any questions or concerns you may have.
            
            📞 Phone: 09420705060
            📧 Email: htethtetmon.tph@gmail.com
            🌐 Website: www.example.com
            
            Our customer support team is available to assist you.
            Please don't hesitate to reach out to us through any of the following channels.
            """.trimIndent())
            .setPositiveButton("Call") { _, _ ->
                val phoneIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:09420705060"))
                startActivity(phoneIntent)
            }
            .setNegativeButton("Email") { _, _ ->
                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:htethtetmon.tph@gmail.com")
                }
                startActivity(emailIntent)
            }
            .setNeutralButton("Close", null)
            .show()
    }

    private fun getNetworkCall() {
        mRestaurantModel.getSpecificRestaurant(
            mRestaurantId,
            onSuccess = {
                if(isAdded){
                    bindData(it)
                }
            },
            onFailure = {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun bindData(restaurant : RestaurantVo) {
        totalRating = restaurant.totalRatings
        averageRating = restaurant.totalRatings.toFloat() / restaurant.totalReviews.toFloat()
        binding.tvRestaurantName.text = restaurant.name
        binding.tvPhone.text = restaurant.phoneNo
        binding.tvEmail.text = restaurant.email
        binding.tvAddress.text = restaurant.address
        latitude = restaurant.latitude
        longitude = restaurant.longitude
        binding.tvLat.text = String.format(Locale.getDefault(), "%.5f", latitude)
        binding.tvLong.text = String.format(Locale.getDefault(),"%.5f",longitude)
        status = restaurant.open
        Glide.with(requireContext())
            .load(restaurant.imageUrl)
            .placeholder(R.drawable.placeholder)
            .into(binding.ivProfileImage)
        if(!status){
            binding.ivOpenStatus.setImageResource(R.drawable.close_now)
        }else{
            binding.ivOpenStatus.setImageResource(R.drawable.open_now)
        }
        if(latitude != 0.0 && longitude != 0.0)
            binding.navigateToMap.visibility = View.VISIBLE
        else
            binding.navigateToMap.visibility = View.GONE
    }

    override fun onResume() {
        super.onResume()
        getNetworkCall()
    }

    private fun setUpListeners(){
        binding.ivProfileImage.setOnClickListener {
            showPhotoUpdateBottomSheet()
        }

        binding.ivOpenStatus.setOnClickListener {
            val isCurrentlyOpen = status

            val message = if (isCurrentlyOpen) {
                "Do you want to close the shop?"
            } else {
                "Do you want to open the shop?"
            }

            AlertDialog.Builder(requireContext())
                .setTitle("Confirmation")
                .setMessage(message)
                .setPositiveButton("Yes") { dialog, _ ->
                    status = !isCurrentlyOpen
                    toggleLoading(true)
                    val updatedFields = mapOf(
                        "open" to status,
                    )
                    mRestaurantModel.updateRestaurantData(
                        restaurantId = mRestaurantId,
                        updatedFields,
                        onSuccess = {
                            if (status) {
                                binding.ivOpenStatus.setImageResource(R.drawable.open_now)
                            } else {
                                binding.ivOpenStatus.setImageResource(R.drawable.close_now)
                            }
                            toggleLoading(false)
                            showToastMessage("Successfully changed")
                        },
                        onFailure = {
                            showToastMessage(it)
                            toggleLoading(false)
                        }
                    )
                    dialog.dismiss()
                }
                .setNegativeButton("No") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        binding.llContactUs.setOnClickListener {
            showContactUsDialog()
        }
        binding.navigateToMap.setOnClickListener {
            showLocationInGoogleMaps(latitude,longitude)
        }
        binding.llUpdateProfile.setOnClickListener {
            onTapEditProfile()
        }
        binding.btnLogout.setOnClickListener {
            onTapLogout()
        }
        binding.llChangeLocatoin.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
                onTapChangeLocation()
            } else {
                requestLocationPermission()
            }
        }
    }

    private fun openImageFromGallery(){
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        openGalleryLauncher.launch(galleryIntent)
    }

    private fun updateLocationToFireBase(){
        locationUtility.fetchCurrentLocation(
            onSuccess = {
                val updatedFields = mapOf(
                    "latitude" to it.first,
                    "longitude" to it.second,
                )
                mRestaurantModel.updateRestaurantData(
                    restaurantId = mRestaurantId,
                    updatedFields,
                    onSuccess = {
                        Log.d("update rest",it)
                        showToastMessage("Location updated to Server")
                    },
                    onFailure = { fail ->
                        Log.d("update rest",fail)
                        showToastMessage(fail)
                    }
                )
            }, onFailure = {
                openLocationSettings()
            }
        )
    }

    private fun showPhotoUpdateBottomSheet() {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val dialogBinding = BottomSheetUpdatePhotoBinding.inflate(layoutInflater)
        bottomSheetDialog.setContentView(dialogBinding.root)

        dialogBinding.btnGallery.setOnClickListener {
            bottomSheetDialog.dismiss()
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                // Permission already granted, open the gallery
                openImageFromGallery()
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                    requestGalleryPermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
                }else{
                    requestGalleryPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                }
            }
        }

        bottomSheetDialog.show()
    }

    private fun openLocationSettings() {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        startActivity(intent)
    }

    private fun onTapChangeLocation(){
        val dialogBuilder = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Change Location")
            .setMessage("Are you sure to update restaurant location?")
            .setPositiveButton("OK") { dialog, _ ->
               updateLocationToFireBase()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
        val alertDialog = dialogBuilder.create()
        alertDialog.show()
    }

    private fun onTapLogout() {
        val dialogBuilder = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure to Logout?")
            .setPositiveButton("OK") { dialog, _ ->
                mAuthModel.firebaseAuthSignOut()
                sharedPreferencesHelper.clearUser()
                navigateToLogin()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
        val alertDialog = dialogBuilder.create()
        alertDialog.show()
    }

    private fun onTapEditProfile(){
        val editDialogBuilder = AlertDialog.Builder(requireContext(),R.style.RoundedDialog)
        val editBinding = DialogEditProfileBinding.inflate(layoutInflater)
        editDialogBuilder.setView(editBinding.root)

        editBinding.nameDialog.setText(binding.tvRestaurantName.text)
        editBinding.addressDialog.setText(binding.tvAddress.text)
        editBinding.phoneNumberDialog.setText(binding.tvPhone.text)
        val editDialog = editDialogBuilder.create()

        //custom dialog width
        editDialog.setOnShowListener {
            val dialogWindow = editDialog.window
            val layoutParams = dialogWindow?.attributes
            layoutParams?.width = (resources.displayMetrics.widthPixels * 0.90).toInt() // 85% of screen width
            dialogWindow?.attributes = layoutParams
        }

        editBinding.btnUpdateDialog.setOnClickListener {
            val updatedFields = mapOf(
                "name" to editBinding.nameDialog.text.toString(),
                "address" to editBinding.addressDialog.text.toString(),
                "phoneNo" to editBinding.phoneNumberDialog.text.toString(),
            )
            mRestaurantModel.updateRestaurantData(
                restaurantId = mRestaurantId,
                updatedFields,
                onSuccess = {
                    sharedPreferencesHelper.changeName(editBinding.nameDialog.text.toString())
                },
                onFailure = {
                    showToastMessage(it)
                }
            )
            editDialog.dismiss()
        }
        editBinding.btnCancelDialog.setOnClickListener {
            editDialog.dismiss()
        }

        editDialog.show()
    }

    private fun toggleLoading(show: Boolean) {
        binding.ivOpenStatus.visibility = if(show) View.GONE else View.VISIBLE
        binding.progressStatus.visibility = if (show) View.VISIBLE else View.GONE
    }

    @SuppressLint("QueryPermissionsNeeded")
    private fun showLocationInGoogleMaps(latitude: Double,longitude: Double) {
            // Create a Uri with the geo scheme and the coordinates
            val gmmIntentUri = Uri.parse("geo:0,0?q=$latitude,$longitude")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            // Check if Google Maps is available
            if (requireContext().packageManager.queryIntentActivities(mapIntent, 0).isNotEmpty()) {
                startActivity(mapIntent)
            } else {
                Toast.makeText(requireContext(), "No Map application found", Toast.LENGTH_LONG).show()
            }
    }

    private fun navigateToLogin(){
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun showToastMessage(message: String){
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}