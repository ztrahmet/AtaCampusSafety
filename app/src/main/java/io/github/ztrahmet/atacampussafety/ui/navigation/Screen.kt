package io.github.ztrahmet.atacampussafety.ui.navigation

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

/**
 * Defines all possible screens in the app and their route arguments.
 */
sealed class Screen(val route: String) {
    // Auth Features
    data object Login : Screen("login_screen")
    data object Register : Screen("register_screen")

    object ForgotPassword : Screen("forgot_password")

    // Core Features
    data object Home : Screen("home_screen")
    data object Map : Screen("map_screen")

    // Operations
    data object CreateNotification : Screen("create_notification_screen")

    // Detail with argument
    data object NotificationDetail : Screen("notification_detail_screen/{notificationId}") {
        fun createRoute(notificationId: String) = "notification_detail_screen/$notificationId"
    }

    // User & Admin
    data object Admin : Screen("admin_dashboard_screen")
    data object Profile : Screen("profile_screen")
    object CreateReport : Screen("create_report")
}