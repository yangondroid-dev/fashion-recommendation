package com.mdy.shared.data.model

import android.content.Context
import com.google.firebase.auth.FirebaseUser
import com.mdy.shared.network.AuthManager

interface AuthModel {

    var mAuthManager : AuthManager

    fun initialize(context: Context)

    fun login(
        email: String,
        password: String,
        onSuccess: (userId : String) -> Unit,
        onFailure: (String) -> Unit)

    fun registerRestaurant(
        email: String,
        password: String,
        onSuccess: (userId: String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun registerCustomer(
        email: String,
        password: String,
        onSuccess: (userId: String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getCurrentUserId() : String?

    fun isEmailVerified() : Boolean

    fun firebaseAuthSignOut()

    fun sendPasswordResetEmail(email : String,onSuccess: (String) -> Unit,onFailure: (String) -> Unit)
}