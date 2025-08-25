package com.mdy.shared.data.model

import android.content.Context
import com.google.firebase.FirebaseApp
import com.mdy.shared.network.AuthManager
import com.mdy.shared.network.AuthManagerImpl
import com.mdy.shared.data.model.AuthModel

object AuthModelImpl : AuthModel {

    override var mAuthManager: AuthManager = AuthManagerImpl

    override fun initialize(context: Context) {
        FirebaseApp.initializeApp(context)
    }

    override fun login(
        email: String,
        password: String,
        onSuccess: (userId: String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mAuthManager.login(email,password,onSuccess,onFailure)
    }

    override fun registerRestaurant(
        email: String,
        password: String,
        onSuccess: (userId: String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mAuthManager.register(
            email,
            password,
            onSuccess,
            onFailure
        )
    }

    override fun registerCustomer(
        email: String,
        password: String,
        onSuccess: (userId: String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mAuthManager.register(
            email,
            password,
            onSuccess,
            onFailure
        )
    }

    override fun getCurrentUserId(): String? {
        return mAuthManager.getCurrentUserId()
    }

    override fun isEmailVerified(): Boolean {
        return mAuthManager.verifyEmail()
    }

    override fun firebaseAuthSignOut() {
        mAuthManager.authLogout()
    }

    override fun sendPasswordResetEmail(
        email: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mAuthManager.sendPasswordResetEmail(
            email,
            onSuccess,
            onFailure
        )
    }
}