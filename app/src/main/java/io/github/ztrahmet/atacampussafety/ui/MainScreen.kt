package io.github.ztrahmet.atacampussafety.ui

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.ztrahmet.atacampussafety.data.model.Role
import io.github.ztrahmet.atacampussafety.ui.navigation.BottomNavigationBar
import io.github.ztrahmet.atacampussafety.ui.navigation.Screen
import io.github.ztrahmet.atacampussafety.ui.auth.LoginScreen
import io.github.ztrahmet.atacampussafety.ui.auth.RegisterScreen

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Temporary State for testing UI (Will come from ViewModel later)
    val userRole = remember { mutableStateOf(Role.ADMIN) }

    Scaffold(
        bottomBar = {
            if (currentRoute != Screen.Login.route && currentRoute != Screen.Register.route) {
                BottomNavigationBar(navController, userRole.value)
            }
        }) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Login Screen Route
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        // Once login is successful, go to Home, don't come back (clear stack).
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }
            // Register Screern Route
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        // After register, go back to the login screen.
                        navController.popBackStack()
                    },
                    onNavigateToLogin = {
                        // If the user clicks on "Login", they will be redirected.
                        navController.popBackStack()
                    }
                )
            }

            // App Flow
            composable(Screen.Home.route) { PlaceholderScreen("Home Screen") }
            composable(Screen.Map.route) { PlaceholderScreen("Map Screen") }
            composable(Screen.Profile.route) { PlaceholderScreen("Profile Screen") }

            // Admin Flow
            composable(Screen.AdminDashboard.route) {
                if (userRole.value == Role.ADMIN) PlaceholderScreen("Admin Dashboard")
                else PlaceholderScreen("Access Denied")
            }
        }
    }
}

// Temporary Composable to avoid errors until screens are created
@Composable
fun PlaceholderScreen(text: String, onClick: (() -> Unit)? = null) {
    Box(contentAlignment = Alignment.Center) {
        androidx.compose.material3.Button(onClick = { onClick?.invoke() }) {
            Text(text = text)
        }
    }
}