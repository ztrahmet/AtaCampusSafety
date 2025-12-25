package io.github.ztrahmet.atacampussafety

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import io.github.ztrahmet.atacampussafety.ui.MainScreen
import io.github.ztrahmet.atacampussafety.ui.theme.AtaCampusSafetyTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Subscribe to Emergency Channel on startup
        FirebaseMessaging.getInstance().subscribeToTopic("emergency")
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("FCM", "Subscribe failed")
                }
            }

        setContent {
            AtaCampusSafetyTheme { MainScreen() }
        }
    }
}