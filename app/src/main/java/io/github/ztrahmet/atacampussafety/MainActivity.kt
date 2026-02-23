package io.github.ztrahmet.atacampussafety

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import io.github.ztrahmet.atacampussafety.ui.MainScreen
import io.github.ztrahmet.atacampussafety.ui.theme.AtaCampusSafetyTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FirebaseMessaging.getInstance().subscribeToTopic("emergency")
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("FCM", "Subscribe failed", task.exception)
                } else {
                    Log.d("FCM", "Subscribed to emergency topic successfully")
                }
            }

        askPermissions()

        setContent {
            AtaCampusSafetyTheme { MainScreen() }
        }
    }

    private fun askPermissions() {
        // Register the launcher
        val launcher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { }

        // Permissions
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ permission
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        // Launch
        launcher.launch(permissions.toTypedArray())
    }
}