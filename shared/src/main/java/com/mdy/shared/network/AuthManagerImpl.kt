package com.mdy.shared.network

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException

object AuthManagerImpl : AuthManager {

    //private var database = Firebase.firestore
    private val mFirebaseAuth = FirebaseAuth.getInstance()
    //private val storageRef = FirebaseStorage.getInstance().reference
    override fun login(
        email: String,
        password: String,
        onSuccess: (userId: String) -> Unit,
        onFailure: (String) -> Unit
    ){
        mFirebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener {
            if (it.isSuccessful && it.isComplete) {
                val user = mFirebaseAuth.currentUser

                user?.reload()?.addOnCompleteListener { reloadTask ->  // Refresh user data
                    if (reloadTask.isSuccessful) {
                        onSuccess(getCurrentUserId() ?: "")

                    } else {
                        onFailure("Failed to refresh user data. Try again.")
                    }
                }
            } else {
                val errorMessage = when (it.exception) {
                    is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException -> "Incorrect email or password."
                    is com.google.firebase.auth.FirebaseAuthInvalidUserException -> "Account not found. Please check your email."
                    is com.google.firebase.auth.FirebaseAuthException -> "Authentication error. Please try again."
                    else -> "Check your internet connection."
                }
                onFailure(errorMessage)
            }
        }
    }

    override fun register(
        email: String,
        password: String,
        onSuccess: (userId: String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener {
            if (it.isSuccessful && it.isComplete) {
                val user = mFirebaseAuth.currentUser
                user?.sendEmailVerification()
                    ?.addOnCompleteListener { task ->
                        if (task.isSuccessful){
                            onSuccess(getCurrentUserId() ?: "")
                        }else{
                            val errorMessage = when (task.exception) {
                                is FirebaseAuthUserCollisionException ->
                                    "This email is already registered. Please log in or use a different email."
                                is FirebaseAuthInvalidCredentialsException ->
                                    "Invalid email format. Please enter a valid email address."
                                else -> "Registration failed. Please try again."
                            }
                            onFailure(errorMessage)
                        }
                    }

            } else {
                print("Login $it")
                onFailure(it.exception?.message ?: "Check Internet Connection")
            }
        }
    }

    override fun getCurrentUserId(): String? {
        return mFirebaseAuth.currentUser?.uid
    }

    override fun verifyEmail(): Boolean {
        val user = mFirebaseAuth.currentUser
        user?.reload()?.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("VerifyEmail", "User data reloaded")
            } else {
                Log.e("VerifyEmail", "Failed to reload user data", task.exception)
            }
        }
        return user?.isEmailVerified == true
    }

    override fun authLogout() {
        FirebaseAuth.getInstance().signOut()
    }

    override fun sendPasswordResetEmail(
        email: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        mFirebaseAuth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess("Password reset email sent")
                } else {
                    onFailure("Failed to send password reset email")
                }
            }
    }

}