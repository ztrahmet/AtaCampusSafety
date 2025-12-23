package io.github.ztrahmet.atacampussafety.utils

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.content.SharedPreferences
import io.github.ztrahmet.atacampussafety.data.model.Role
import io.github.ztrahmet.atacampussafety.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val prefs: SharedPreferences // Injected from AppModule
) {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        // Try to load user from local storage
        val loadedUser = loadUserFromPrefs()
        if (loadedUser != null) {
            _currentUser.value = loadedUser
        }
    }

    fun setUser(user: User) {
        _currentUser.value = user
        saveUserToPrefs(user) // Save to storage whenever we set the user
    }

    fun clearSession() {
        _currentUser.value = null
        prefs.edit().clear().apply() // Wipe storage on logout
    }

    fun getCurrentUserId(): String? = _currentUser.value?.uid

    fun isAdmin(): Boolean = _currentUser.value?.role == Role.ADMIN

    // PRIVATE HELPERS

    private fun saveUserToPrefs(user: User) {
        prefs.edit().apply {
            putString("uid", user.uid)
            putString("name", user.name)
            putString("email", user.email)
            putString("role", user.role.name) // Save Enum as String
            putString("department", user.department)
            putBoolean("notifyFollowed", user.notifyFollowed)
            putBoolean("notifyEmergency", user.notifyEmergency)
            apply()
        }
    }

    private fun loadUserFromPrefs(): User? {
        val uid = prefs.getString("uid", null)
        val name = prefs.getString("name", null)
        val email = prefs.getString("email", null)
        val roleStr = prefs.getString("role", "USER")
        val department = prefs.getString("department", "")
        val notifyFollowed = prefs.getBoolean("notifyFollowed", true)
        val notifyEmergency = prefs.getBoolean("notifyEmergency", true)

        if (uid == null || name == null || email == null) return null

        return User(
            uid = uid,
            name = name,
            email = email,
            role = try {
                Role.valueOf(roleStr!!)
            } catch (e: Exception) {
                Role.USER
            },
            department = department ?: "",
            notifyFollowed = notifyFollowed,
            notifyEmergency = notifyEmergency
        )
    }
}