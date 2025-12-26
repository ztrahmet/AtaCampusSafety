package io.github.ztrahmet.atacampussafety.data.model

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: Role = Role.USER,
    val department: String = "",
    val notifyEmergency: Boolean = true
)

/**
 * Defines the user roles in the system.
 */
enum class Role {
    USER,
    ADMIN
}