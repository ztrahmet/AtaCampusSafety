package io.github.ztrahmet.atacampussafety.service

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.RemoteMessage
import io.github.ztrahmet.atacampussafety.R
import kotlin.random.Random

@SuppressLint("MissingFirebaseInstanceTokenRefresh")
class FirebaseMessagingService : com.google.firebase.messaging.FirebaseMessagingService() {

    // Force show notification if app is in the foreground
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Check if message contains a notification payload
        remoteMessage.notification?.let {
            showNotification(it.title, it.body)
        }
    }

    private fun showNotification(title: String?, message: String?) {
        val channelId = "emergency_channel"

        // Build the notification UI
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_MAX) // Heads-up display
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC) // Show on lock screen

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create Channel
        val channel = NotificationChannel(
            channelId,
            "Emergency Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Critical emergency broadcasts"
            enableVibration(true)
        }
        notificationManager.createNotificationChannel(channel)

        notificationManager.notify(Random.nextInt(), notificationBuilder.build())
    }
}