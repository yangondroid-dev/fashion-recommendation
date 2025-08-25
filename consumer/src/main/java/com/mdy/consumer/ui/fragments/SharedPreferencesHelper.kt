package com.mdy.consumer.ui.fragments

import android.content.Context
import android.content.SharedPreferences
import com.mdy.shared.data.vo.UserVo

class SharedPreferencesHelper(context : Context) {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "name"
        private const val ID = "id"
        private const val FCMTOKEN = "token"
        private const val KEY_EMAIL = "email"
        private const val KEY_PASSWORD = "password"
        private const val ADDRESS = "address"
        private const val PHONE = "phone"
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

    fun saveAddressAndPhone(phone : String,address : String){
        with(sharedPreferences.edit()){
            putString(ADDRESS,address)
            putString(PHONE,phone)
            apply()
        }
    }

    fun getLocalData(): UserVo? {
        val id = sharedPreferences.getString(ID, null)
        val fcmToken = sharedPreferences.getString(FCMTOKEN,null)
        val username = sharedPreferences.getString(PREFS_NAME, null)
        val email = sharedPreferences.getString(KEY_EMAIL, null)
        val password = sharedPreferences.getString(KEY_PASSWORD,null)
        val phone = sharedPreferences.getString(PHONE,"")
        val address = sharedPreferences.getString(ADDRESS,"")
        return if (id != null && username != null && email != null&& password != null) {
            UserVo(
                id = id, name = username, email = email,
                password = password, fcmKey = fcmToken.toString(),
                phoneNo = phone.toString(), address = address.toString()
            )
        } else {
            null
        }
    }

    fun clearUser() {
        sharedPreferences.edit().clear().apply()
    }
}