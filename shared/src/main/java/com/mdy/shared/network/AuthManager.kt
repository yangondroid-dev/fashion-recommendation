package com.mdy.shared.network

import com.google.firebase.auth.FirebaseUser

interface AuthManager {

    fun login(email: String, password: String, onSuccess: (userId : String) -> Unit, onFailure: (String) -> Unit)

    fun register(
        email: String,
        password: String,
        onSuccess: (userId : String) -> Unit,
        onFailure: (String) -> Unit
    )

    fun getCurrentUserId() : String?

    fun verifyEmail() : Boolean

    fun authLogout()

    fun sendPasswordResetEmail(email : String,onSuccess: (String) -> Unit,onFailure: (String) -> Unit)
}
