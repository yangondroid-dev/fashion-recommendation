package com.hhm.fashion.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.mdy.shared.data.model.AuthModel
import com.mdy.shared.data.model.AuthModelImpl
import com.mdy.shared.data.model.RestaurantModel
import com.mdy.shared.data.model.RestaurantModelImpl
import com.hhm.fashion.databinding.ActivityLoginBinding
import com.hhm.fashion.ui.fragments.SharedPreferencesHelper

class LoginActivity : AppCompatActivity() {

    private var mAuthModel : AuthModel = AuthModelImpl
    private val mRestaurantModel : RestaurantModel = RestaurantModelImpl
    private lateinit var mBinding: ActivityLoginBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private lateinit var fcmToken: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        sharedPreferencesHelper = SharedPreferencesHelper(this)
        val currentUser = mAuthModel.getCurrentUserId()
        if(currentUser != null && sharedPreferencesHelper.getLocalData() != null){
            navigateToMain()
        }
        getFcmToken()
        setUpListeners()
    }

    private fun setUpListeners(){

        mBinding.tvForgetPassword.setOnClickListener {
            val intent = Intent(this,ResetPasswordActivity::class.java)
            startActivity(intent)
        }

        mBinding.btnLogin.setOnClickListener {
            val username = mBinding.etUserName.text.toString()
            val password = mBinding.etPassword.text.toString()
            if(username.isEmpty()){
                mBinding.etUserName.error = "Require"
            }else if(password.isEmpty()){
                mBinding.etUserName.error = null
                mBinding.etPassword.error = "Require"
            }
            else{
                mBinding.progressLoading.visibility = View.VISIBLE
                mBinding.btnLogin.visibility = View.GONE
                mAuthModel.login(
                    username,
                    password,
                    onSuccess = {
                        val currentUserId = mAuthModel.getCurrentUserId() ?: ""
                        getRestaurantDataAndNavigate(currentUserId)
                    }, onFailure = {
                        hideLoading()
                        Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }

    ///saved restaurant data to local storage
    private fun getRestaurantDataAndNavigate(currentUserId : String){
        updateFcmKeyAndPasswordToServer(currentUserId)
        mRestaurantModel.getSpecificRestaurantOnce(
            currentUserId,
            onSuccess = { restaurant ->
                sharedPreferencesHelper.saveToLocal(
                    restaurant.name,
                    restaurant.id,
                    restaurant.password,
                    mBinding.etPassword.text.toString(),
                    fcmToken
                )
                navigateToMain()
            },
            onFailure = {
                hideLoading()
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun updateFcmKeyAndPasswordToServer(currentUserId: String){
        val updatedFcm = mapOf(
            "fcmKey" to fcmToken,
            "password" to mBinding.etPassword.text.toString()
        )

        mRestaurantModel.updateRestaurantData(
            currentUserId,
            updatedFcm,
            onSuccess = {},
            onFailure = {}
        )
    }

    private fun navigateToMain(){
        val intent = Intent(this,MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun hideLoading(){
        mBinding.progressLoading.visibility = View.GONE
        mBinding.btnLogin.visibility = View.VISIBLE
    }

    private fun getFcmToken(){
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                return@OnCompleteListener
            }
            fcmToken = task.result
        })
    }
}