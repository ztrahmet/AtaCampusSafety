package io.github.ztrahmet.atacampussafety

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

/**
 * Base Application class.
 * 1. Triggers Hilt code generation via @HiltAndroidApp.
 * 2. Creates Notification Channels for API 26+ (Required for the project).
 */
@HiltAndroidApp
class CampusApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        // Create notification channels for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            // Channel 1: Emergency Alerts (High Importance)
            val emergencyChannel = NotificationChannel(
                "channel_emergency",
                "Emergency Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Urgent security and health alerts"
            }

            // Channel 2: General Updates (Default Importance)
            val generalChannel = NotificationChannel(
                "channel_general",
                "General Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Updates about reported issues"
            }

            // Register channels
            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(emergencyChannel)
            notificationManager.createNotificationChannel(generalChannel)
        }
    }
}