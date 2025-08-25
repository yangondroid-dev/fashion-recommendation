package com.hhm.fashion.notifications

import android.app.PendingIntent
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.hhm.fashion.ui.activities.MainActivity

class FCMService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

//        message.data.isNotEmpty().let {
//            val title = message.data["title"] ?: "Title"
//            val bodyMessage = message.data["body"] ?: "Message"
//            NotificationUtils.sendNotification(
//                this,
//                bodyMessage,
//                title,
//                pendingIntent = PendingIntent.getActivity(
//                    this,
//                    0,
//                    MainActivity.newIntent(this),
//                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_ONE_SHOT
//                )
//            )
//        }

        message.notification?.let {
            NotificationUtils.sendNotification(
                this,
                it.body ?: "null",
                it.title ?: "null",
                pendingIntent = PendingIntent.getActivity(
                    this,
                    0,
                    MainActivity.newIntent(this),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_ONE_SHOT
                )
            )
        }
    }
}