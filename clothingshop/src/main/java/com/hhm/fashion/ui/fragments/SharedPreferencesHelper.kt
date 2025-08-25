package com.hhm.fashion.ui.fragments

import android.content.Context
import android.content.SharedPreferences
import com.mdy.shared.data.vo.RestaurantVo

class SharedPreferencesHelper(context : Context) {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "name"
        private const val ID = "id"
        private const val FCMTOKEN = "token"
        private const val KEY_EMAIL = "email"
        private const val KEY_PASSWORD = "password"
    }

    fun saveToLocal(name : String,id : String,email : String,password : String,fcmToken: String) {
        with(sharedPreferences.edit()) {
            putString(PREFS_NAME, name)
            putString(ID, id)
            putString(FCMTOKEN,fcmToken)
            putString(KEY_EMAIL, email)
            putString(KEY_PASSWORD,password)
            apply()
        }
    }

    fun changeName(name: String){
        with(sharedPreferences.edit()){
            putString(PREFS_NAME,name)
            apply()
        }
    }
    fun getLocalData(): RestaurantVo? {
        val id = sharedPreferences.getString(ID, null)
        val fcmToken = sharedPreferences.getString(FCMTOKEN,null)
        val username = sharedPreferences.getString(PREFS_NAME, null)
        val email = sharedPreferences.getString(KEY_EMAIL, null)
        val password = sharedPreferences.getString(KEY_PASSWORD,null)
        return if (id != null && username != null && email != null&& password != null) {
            RestaurantVo(id = id, name = username, email = email, password = password)
        } else {
            null
        }
    }

    fun clearUser() {
        sharedPreferences.edit().clear().apply()
    }
}