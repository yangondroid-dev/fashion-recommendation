package com.mdy.consumer.ui.fragments

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mdy.consumer.R
import com.mdy.consumer.databinding.DialogChangeAddressBinding
import com.mdy.consumer.databinding.DialogEditProfileBinding
import com.mdy.consumer.databinding.FragmentProfileBinding
import com.mdy.consumer.ui.activities.LoginActivity
import com.mdy.shared.data.model.AuthModel
import com.mdy.shared.data.model.AuthModelImpl
import com.mdy.shared.data.model.RestaurantModelImpl
import com.mdy.shared.location.LocationModel

class ProfileFragment : Fragment() {

    private val mRestaurantModel = RestaurantModelImpl
    private lateinit var mBinding : FragmentProfileBinding
    private val mAuthModel : AuthModel = AuthModelImpl
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private var userId = ""
    private lateinit var locationPermissionLauncher: ActivityResultLauncher<String>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
       mBinding = FragmentProfileBinding.inflate(layoutInflater)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        userId = sharedPreferencesHelper.getLocalData()?.id ?: ""
        getNetworkCall()
        locationPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                if (isGranted) {
                    onTapChangeAddress()
                } else {
                    Toast.makeText(requireContext(), "Permission Denied", Toast.LENGTH_SHORT).show()
                }
            }
        setUpListeners()
    }

    private fun getNetworkCall(){
        mRestaurantModel.getSpecificUser(
            userId,
            onSuccess = { user ->
                mBinding.tvEmail.text = user.email
                mBinding.tvAddress.text = user.address
                mBinding.tvUserName.text = user.name
                mBinding.phone.text = user.phoneNo
            }, onFailure = {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun setUpListeners(){
        mBinding.btnLogout.setOnClickListener {
            onTapLogout()
        }

        mBinding.llContactUs.setOnClickListener {
            showContactUsDialog()
        }

        mBinding.llUpdateProfile.setOnClickListener{
            onTapEditProfile()
        }

        mBinding.llChangeLocation.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
                onTapChangeAddress()
            } else {
                requestLocationPermission()
            }
        }
    }

    private fun onTapEditProfile(){
        val editDialogBuilder = AlertDialog.Builder(requireContext(), R.style.RoundedDialog)
        val editBinding = DialogEditProfileBinding.inflate(layoutInflater)
        editDialogBuilder.setView(editBinding.root)

        editBinding.nameDialog.setText(mBinding.tvUserName.text)
        editBinding.phoneNumberDialog.setText(mBinding.phone.text)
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
                "phoneNo" to editBinding.phoneNumberDialog.text.toString(),
            )
            mRestaurantModel.updateConsumerData(
                userId = userId,
                updatedFields,
                onSuccess = {
                    showToastMessage("Your Data updated successfully")
                },
                onFailure = {
                    showToastMessage("Failed to update your data!")
                }
            )
            editDialog.dismiss()
        }
        editBinding.btnCancelDialog.setOnClickListener {
            editDialog.dismiss()
        }
        editDialog.show()
    }

    private fun showToastMessage(message: String){
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showContactUsDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Contact Us")
            .setMessage("""
            Thank you for using our app! 
            We're here to help with any questions or concerns you may have.
            
            📞 Phone: 09669013950
            📧 Email: mszw712@gmail.com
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

    private fun onTapChangeAddress(){
        val builder = MaterialAlertDialogBuilder(requireContext()) // Use 'requireContext()' if in a Fragment
        val editBinding = DialogChangeAddressBinding.inflate(layoutInflater)
        builder.setView(editBinding.root)
        editBinding.etAddress.setText(mBinding.tvAddress.text)
        val editDialog = builder.create()
        editDialog.setOnShowListener {
            val dialogWindow = editDialog.window
            val layoutParams = dialogWindow?.attributes
            layoutParams?.width = (resources.displayMetrics.widthPixels * 0.90).toInt() // 85% of screen width
            dialogWindow?.attributes = layoutParams
        }
        editBinding.btnCancel.setOnClickListener {
            editDialog.dismiss()
        }
        editBinding.btnUpdate.setOnClickListener {
            updateAddressToServer(editBinding.etAddress.text.toString()){
                editDialog.dismiss()
            }
        }
        editDialog.show()
    }

    private fun updateAddressToServer(address : String, onSuccess: () -> Unit){

        val locationUtility = LocationModel(requireContext())
        locationUtility.fetchCurrentLocation(
            onSuccess = {
                val updatedFields = mapOf(
                    "address" to address,
                    "latitude" to it.first,
                    "longitude" to it.second,
                )

                mRestaurantModel.updateConsumerData(
                    userId = userId,
                    updatedFields,
                    onSuccess = {
                        onSuccess()
                        Toast.makeText(requireContext(), "Updated Location", Toast.LENGTH_SHORT)
                            .show()
                    },
                    onFailure = {
                        Toast.makeText(requireContext(), "Check you connection", Toast.LENGTH_SHORT).show()
                    }
                )
            }, onFailure = {
                openLocationSettings()
            }
        )
    }

    private fun onTapLogout() {
        val dialogBuilder = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure to Logout?")
            .setPositiveButton("OK") { _, _ ->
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

    private fun openLocationSettings() {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        startActivity(intent)
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private fun navigateToLogin(){
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}