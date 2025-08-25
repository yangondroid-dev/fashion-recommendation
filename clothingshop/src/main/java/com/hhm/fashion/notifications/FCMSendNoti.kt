package com.hhm.fashion.notifications

import android.content.Context
import android.util.Log
import com.google.auth.oauth2.ServiceAccountCredentials
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStreamReader

fun getServiceAccountJson(context: Context): String {
    val inputStream = context.assets.open("smart-food-service.json")
    val reader = InputStreamReader(inputStream)
    return reader.readText()
}

fun getAccessToken(context: Context, callback: (String) -> Unit) {
    Thread {
        try {
            val json = getServiceAccountJson(context)
            val credentials = ServiceAccountCredentials.fromStream(ByteArrayInputStream(json.toByteArray()))
            val googleCredentials = credentials.createScoped(listOf("https://www.googleapis.com/auth/cloud-platform"))
            googleCredentials.refreshIfExpired()
            val accessToken = googleCredentials.accessToken.tokenValue
            callback(accessToken)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }.start()
}

fun sendMessageToCustomer(accessToken: String, receiverKey: String, title: String, body: String) {
    val client = OkHttpClient()

    val json = """
        {
          "message": {
            "token": "$receiverKey",
            "notification": {
              "title": "$title",
              "body": "$body"
            }
          }
        }
    """.trimIndent()

    val requestBody = json.toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())
    val request = Request.Builder()
        .url("https://fcm.googleapis.com/v1/projects/yoga-17703/messages:send")
        .addHeader("Authorization", "Bearer $accessToken")
        .addHeader("Content-Type", "application/json; UTF-8")
        .post(requestBody)
        .build()

    client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
            throw IOException("Unexpected code $response")
        }
        Log.d("notiTest",response.body.toString())
    }
}