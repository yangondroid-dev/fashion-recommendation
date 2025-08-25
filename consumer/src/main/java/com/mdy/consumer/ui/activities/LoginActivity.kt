package com.mdy.consumer.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.mdy.consumer.databinding.ActivityLoginBinding
import com.mdy.consumer.ui.fragments.SharedPreferencesHelper
import com.mdy.shared.data.model.AuthModel
import com.mdy.shared.data.model.AuthModelImpl
import com.mdy.shared.data.model.RestaurantModel
import com.mdy.shared.data.model.RestaurantModelImpl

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
        val currentUser = sharedPreferencesHelper.getLocalData()?.id
        val verifyEmail = mAuthModel.isEmailVerified()
        if(currentUser != null ){
            navigateToMain()
        }
        getFcmToken()
        setUpListeners()
    }

    private fun setUpListeners(){
        mBinding.tvRegister.setOnClickListener {
            val intent = Intent(this,RegisterActivity::class.java)
            startActivity(intent)
        }

        mBinding.tvForgetPassword.setOnClickListener {
            val intent = Intent(this, ResetPasswordActivity::class.java)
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
                       // getUserDatAndNavigate(currentUserId)
                        sharedPreferencesHelper.saveToLocal(
                            "Moe Shwe",
                            currentUserId,
                            mBinding.etUserName.text.toString(),
                            mBinding.etPassword.text.toString(),
                            fcmToken
                        )
                        navigateToMain()
                        //updateUserDataToServer(currentUserId,password)
                    }, onFailure = {
                        hideLoading()
                        Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }

    ///saved restaurant data to local storage
    private fun getUserDatAndNavigate(currentUserId : String){
        mRestaurantModel.getSpecificUserOnce(
            currentUserId,
            onSuccess = { user ->
                sharedPreferencesHelper.saveToLocal(
                    user.name,
                    user.id,
                    user.email,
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

    private fun updateUserDataToServer(currentUserId: String,password: String){
        val updatedFields = mapOf(
            "password" to password
        )
        mRestaurantModel.updateConsumerData(
            userId = currentUserId,
            updatedFields,
            onSuccess = {},
            onFailure = {}
        )
    }

    private fun navigateToMain(){
        val intent = Intent(this, MainActivity::class.java)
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