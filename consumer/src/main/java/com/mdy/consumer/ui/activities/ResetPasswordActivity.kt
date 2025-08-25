package com.mdy.consumer.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.mdy.consumer.databinding.ActivityResetPasswordBinding
import com.mdy.shared.data.model.AuthModel
import com.mdy.shared.data.model.AuthModelImpl

class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var mBinding : ActivityResetPasswordBinding
    private val mAuthModel : AuthModel = AuthModelImpl

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        setUpListeners()
    }

    private fun setUpListeners(){
        mBinding.btnResetPassword.setOnClickListener {
            if (mBinding.etResetEmail.text.toString().isNotEmpty()){
                mAuthModel.sendPasswordResetEmail(
                    mBinding.etResetEmail.text.toString(),
                    onSuccess = {
                        Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                        navigateToLogin()
                    },
                    onFailure = {
                        Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                    }
                )
            }
            else{
                mBinding.etResetEmail.error = "Please enter your email"

            }
        }
    }

    private fun navigateToLogin(){
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}