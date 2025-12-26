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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.ztrahmet.atacampussafety.data.model.Role
import io.github.ztrahmet.atacampussafety.ui.admin.AdminScreen
import io.github.ztrahmet.atacampussafety.ui.auth.ForgotPasswordScreen
import io.github.ztrahmet.atacampussafety.ui.auth.LoginScreen
import io.github.ztrahmet.atacampussafety.ui.auth.RegisterScreen
import io.github.ztrahmet.atacampussafety.ui.create.CreateScreen
import io.github.ztrahmet.atacampussafety.ui.home.HomeScreen
import io.github.ztrahmet.atacampussafety.ui.map.MapScreen
import io.github.ztrahmet.atacampussafety.ui.navigation.BottomNavigationBar
import io.github.ztrahmet.atacampussafety.ui.navigation.Screen
import io.github.ztrahmet.atacampussafety.ui.profile.ProfileScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import io.github.ztrahmet.atacampussafety.ui.detail.NotificationDetailScreen

@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel() // Inject ViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Observe Session Manager
    val currentUser by viewModel.currentUser.collectAsState()

    // Decide start screen based on session
    val startDestination = if (currentUser != null) Screen.Home.route else Screen.Login.route

    // Get Role directly from memory
    val userRole = currentUser?.role ?: Role.USER

    Scaffold(
        bottomBar = {
            if (currentRoute != Screen.Login.route && currentRoute != Screen.Register.route && currentRoute != Screen.ForgotPassword.route) {
                BottomNavigationBar(navController, userRole)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            // AUTH
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    },
                    onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }, onNavigateToLogin = {
                    navController.popBackStack()
                })
            }

            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // HOME & CREATE
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToCreateReport = { navController.navigate(Screen.CreateReport.route) },
                    onNavigateToDetail = { id ->
                        navController.navigate(Screen.NotificationDetail.createRoute(id))
                    }
                )
            }
            composable(Screen.CreateReport.route) {
                CreateScreen(onNavigateBack = { navController.popBackStack() })
            }

            // PROFILE & ADMIN
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onLogout = {
                        // Navigate back to Login and clear backstack
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateToDetail = { notificationId ->
                        navController.navigate(Screen.NotificationDetail.createRoute(notificationId))
                    }
                )
            }
            composable(Screen.Admin.route) {
                AdminScreen(
                    onNavigateToDetail = { id ->
                        navController.navigate(Screen.NotificationDetail.createRoute(id))
                    }
                )
            }

            // MAP
            composable(
                route = "${Screen.Map.route}?focusId={focusId}",
                arguments = listOf(
                    navArgument("focusId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                // Extract the ID
                val focusId = backStackEntry.arguments?.getString("focusId")

                MapScreen(
                    onNavigateToDetail = { id ->
                        navController.navigate(Screen.NotificationDetail.createRoute(id))
                    },
                    focusNotificationId = focusId // Pass it to MapScreen
                )
            }

            // NOTIFICATION DETAILS
            composable(
                route = Screen.NotificationDetail.route,
                arguments = listOf(navArgument("notificationId") { type = NavType.StringType })
            ) {
                NotificationDetailScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToMap = { id ->
                        // Pass the ID to the Map route
                        navController.navigate("${Screen.Map.route}?focusId=$id")
                    }
                )
            }
        }
    }
}

@Composable
fun PlaceholderScreen(text: String) {
    Box(contentAlignment = Alignment.Center) {
        androidx.compose.material3.Button(onClick = { }) { Text(text = text) }
    }
}