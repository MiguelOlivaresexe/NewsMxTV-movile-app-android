package com.newsmxtv.app.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.newsmxtv.app.MainActivity
import com.newsmxtv.app.R
import com.newsmxtv.app.data.local.TokenStorage
import com.newsmxtv.app.data.remote.NotificationsApi
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NewsMxTvFirebaseService : FirebaseMessagingService() {

    @Inject lateinit var tokenStorage: TokenStorage
    @Inject lateinit var notificationsApi: NotificationsApi

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Enviar el token al backend si el usuario esta autenticado
        if (tokenStorage.hasTokens()) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    notificationsApi.registerDevice(mapOf("token" to token, "platform" to "android"))
                } catch (_: Exception) { }
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        createNotificationChannel()

        val articleSlug = message.data["articleSlug"]

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (articleSlug != null) {
                putExtra("articleSlug", articleSlug)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(message.notification?.title ?: message.data["title"] ?: "News MX TV")
            .setContentText(message.notification?.body ?: message.data["body"] ?: "")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Noticias",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Notificaciones de noticias y breaking news"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "news_channel"
    }
}
