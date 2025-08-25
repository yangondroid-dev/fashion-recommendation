package com.hhm.fashion.ui.activities

import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.mdy.shared.data.model.AuthModel
import com.mdy.shared.data.model.AuthModelImpl
import com.mdy.shared.data.model.RestaurantModel
import com.mdy.shared.data.model.RestaurantModelImpl
import com.mdy.shared.data.vo.RestaurantVo
import com.hhm.fashion.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private var mRestaurantModel : RestaurantModel = RestaurantModelImpl
    private lateinit var mBinding: ActivityRegisterBinding
    private var mAuthModel : AuthModel = AuthModelImpl
    private var fcmToken : String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }
            fcmToken = task.result
        })
        setUpListeners()
    }

    private fun setUpListeners(){
        mBinding.btnRegister.setOnClickListener {
            if (validateInputs()){

                mBinding.progressLoading.visibility = View.VISIBLE
                mBinding.llSaveCancel.visibility = View.GONE

                mAuthModel.registerRestaurant(
                    email = mBinding.etEmail.text.toString(),
                    password = mBinding.etPassword.text.toString(),
                    onSuccess = { userId ->
                        val restaurant = RestaurantVo(
                            id = userId,
                            name = mBinding.etUserName.text.toString(),
                            phoneNo = mBinding.etPhoneNumber.text.toString(),
                            email = mBinding.etEmail.text.toString(),
                            password = mBinding.etPassword.text.toString(),
                            address = mBinding.etAddress.text.toString(),
                            fcmKey = fcmToken
                        )
                        mRestaurantModel.addNewRestaurant(
                            restaurant,
                            onSuccess = {
                                navigateToLoginPage()
                            }, onFailure = {
                                hideLoading()
                                showToastMessage(it)
                            })
                    },
                    onFailure = {
                        hideLoading()
                        showToastMessage(it)
                    }
                )
            }
        }

        mBinding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun showToastMessage(message: String){
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun navigateToLoginPage(){
        Toast.makeText(this, "Please verify your email", Toast.LENGTH_LONG).show()
        val intent = Intent(this,LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun hideLoading(){
        mBinding.progressLoading.visibility = View.GONE
        mBinding.llSaveCancel.visibility = View.VISIBLE
    }

    //validate inputs before register
    private fun validateInputs() : Boolean{
        return when{
            mBinding.etEmail.text.toString().isEmpty() -> {
                mBinding.etEmail.error = "this field is require"
                return false
            }mBinding.etPassword.text.toString().isEmpty() -> {
                mBinding.etPassword.error = "this field is require"
                return false
            }mBinding.etPhoneNumber.text.toString().isEmpty() -> {
                mBinding.etPhoneNumber.error = "this field is require"
                return false
            }mBinding.etAddress.text.toString().isEmpty() -> {
                mBinding.etAddress.error = "this field is require"
                return false
            }
            else -> true
        }
    }
}