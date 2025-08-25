package com.mdy.consumer.ui.activities

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout
import com.mdy.consumer.databinding.ActivityRegisterBinding
import com.mdy.shared.data.model.AuthModel
import com.mdy.shared.data.model.AuthModelImpl
import com.mdy.shared.data.model.RestaurantModel
import com.mdy.shared.data.model.RestaurantModelImpl
import com.mdy.shared.data.vo.UserVo
import com.mdy.shared.location.LocationModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var mBinding : ActivityRegisterBinding
    private val auth : AuthModel = AuthModelImpl
    private val mRestaurantModel : RestaurantModel = RestaurantModelImpl
    private lateinit var locationUtility : LocationModel
    private var latitude : Double = 0.0
    private var longitude: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        locationUtility = LocationModel(this)

        setUpClickListeners()
    }

    private fun setUpClickListeners(){
        mBinding.btnRegister.setOnClickListener {
            if (validateInputs()) {

                auth.registerCustomer(
                    mBinding.etEmail.text.toString(),
                    mBinding.etPassword.text.toString(),
                    onSuccess = { userId ->
                        updateUserDataToFireStore(userId)
                    },
                    onFailure = {
                        Toast.makeText(this, "Failed to register", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        mBinding.navigateToLogin.setOnClickListener {
            finish()
        }
    }

    private fun updateUserDataToFireStore(userId : String){
        val user = UserVo(
            userId,
            name = mBinding.etUserName.text.toString(),
            email = mBinding.etEmail.text.toString(),
            phoneNo = mBinding.etPhoneNumber.text.toString(),
            password = mBinding.etPassword.text.toString(),
            address = mBinding.etAddress.text.toString(),
            createdAt = System.currentTimeMillis().toString()
        )
        mRestaurantModel.addNewUser(
            user,
            onSuccess = {
                navigateToLoginPage()
            },
            onFailure = {

            }
        )
    }

    private fun fetchLocation(){
        locationUtility.fetchCurrentLocation(
            onSuccess = {
                latitude = it.first
                longitude = it.second
            }, onFailure = {
                openLocationSettings()
            }
        )
    }

    private fun openLocationSettings() {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        startActivity(intent)
    }

    private fun navigateToLoginPage(){
        Toast.makeText(this, "Please verify your email", Toast.LENGTH_LONG).show()
        val intent = Intent(this,LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun validateInputs(): Boolean {
        val name = mBinding.etUserName.text.toString().trim()
        val email = mBinding.etEmail.text.toString().trim()
        val phone = mBinding.etPhoneNumber.text.toString().trim()
        val password = mBinding.etPassword.text.toString().trim()
        val address = mBinding.etAddress.text.toString().trim()

        if (name.isEmpty()) {
            mBinding.tlUserName.error = "Name is required"
            return false
        } else {
            mBinding.tlUserName.error = null
        }

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mBinding.tlEmail.error = "Enter a valid email"
            return false
        } else {
            mBinding.tlEmail.error = null
        }

        if (phone.isEmpty() || phone.length != 9 && phone.length != 11) {
            mBinding.tlPhoneNumber.error = "Enter a valid phone number"
            return false
        } else {
            mBinding.tlPhoneNumber.error = null
        }

        val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$"
        if (password.isEmpty() || !password.matches(Regex(passwordPattern))) {
            mBinding.tlPassword.error = "Password must be at least 8 characters long and include uppercase, lowercase, digit, and special character"
            mBinding.tlPassword.isErrorEnabled = true
            mBinding.tlPassword.endIconMode = TextInputLayout.END_ICON_PASSWORD_TOGGLE
            return false
        } else {
            mBinding.tlPassword.error = null
        }

        if (address.isEmpty()) {
            mBinding.tlAddress.error = "Address is required"
            return false
        } else {
            mBinding.tlAddress.error = null
        }

        return true
    }
}