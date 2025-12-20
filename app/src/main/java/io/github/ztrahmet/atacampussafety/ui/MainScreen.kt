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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import io.github.ztrahmet.atacampussafety.data.model.Role
import io.github.ztrahmet.atacampussafety.ui.navigation.BottomNavigationBar
import io.github.ztrahmet.atacampussafety.ui.navigation.Screen
import io.github.ztrahmet.atacampussafety.ui.auth.LoginScreen
import io.github.ztrahmet.atacampussafety.ui.auth.RegisterScreen
import io.github.ztrahmet.atacampussafety.ui.home.HomeScreen
import io.github.ztrahmet.atacampussafety.ui.create.AddScreen

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // User Control (Remember Me)
    // If the user is already logged in, start from the Home screen
    val currentUser = FirebaseAuth.getInstance().currentUser
    val startDestination = if (currentUser != null) Screen.Home.route else Screen.Login.route
    // Temporary State for testing UI (Will come from ViewModel later)
    val userRole = remember { mutableStateOf(Role.USER) }
    //If the user is logged in, learn their role from Firestore
    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val roleString = document.getString("role")
                        if (roleString == "ADMIN") {
                            userRole.value = Role.ADMIN
                        }
                    }
                }
        }
    }

    Scaffold(
        bottomBar = {
            // Hide the bottom navigation bar in Login and Register screen
            if (currentRoute != Screen.Login.route && currentRoute != Screen.Register.route) {
                BottomNavigationBar(navController, userRole.value)
            }
        }) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Login Screen Route
            composable(Screen.Login.route) {
                LoginScreen(onLoginSuccess = {
                    // Once login is successful, go to Home, delete Login history
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }, onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                })
            }
            // Register Screen Route
            composable(Screen.Register.route) {
                RegisterScreen(onRegisterSuccess = {
                    // After register, go to the Home screen.
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }, onNavigateToLogin = {
                    // If the user clicks on "Login", they will be redirected.
                    navController.popBackStack()
                })
            }

            // App Flow
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToCreateReport = {
                        navController.navigate(Screen.CreateReport.route)
                    }
                )
            }
            composable(Screen.CreateReport.route) {
                AddScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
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