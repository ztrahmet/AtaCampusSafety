package io.github.ztrahmet.atacampussafety.ui.profile

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ztrahmet.atacampussafety.data.model.Notification
import io.github.ztrahmet.atacampussafety.data.repository.FirestoreRepository
import io.github.ztrahmet.atacampussafety.utils.Resource
import io.github.ztrahmet.atacampussafety.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: FirestoreRepository,
    private val sessionManager: SessionManager,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    // Current User Data
    val currentUser = sessionManager.currentUser

    // Followed Notifications State
    private val _followedNotifications =
        MutableStateFlow<Resource<List<Notification>>>(Resource.Loading())
    val followedNotifications: StateFlow<Resource<List<Notification>>> =
        _followedNotifications.asStateFlow()

    init {
        loadFollowedNotifications()
    }

    private fun loadFollowedNotifications() {
        val userId = currentUser.value?.uid
        if (userId != null) {
            viewModelScope.launch {
                repository.getFollowedNotifications(userId).collect { result ->
                    _followedNotifications.value = result
                }
            }
        } else {
            _followedNotifications.value = Resource.Error("User not logged in")
        }
    }

    /**
     * Toggles the "Emergency Alerts" setting.
     */
    fun toggleEmergencyAlerts(isEnabled: Boolean) {
        val user = currentUser.value ?: return

        // Update Session
        val updatedUser = user.copy(notifyEmergency = isEnabled)
        sessionManager.setUser(updatedUser)

        // Manage FCM Subscription
        if (isEnabled) {
            FirebaseMessaging.getInstance().subscribeToTopic("emergency")
        } else {
            FirebaseMessaging.getInstance().unsubscribeFromTopic("emergency")
        }

        // Sync with Firestore
        viewModelScope.launch {
            repository.updateUserPreferences(user.uid, isEnabled)
        }
    }

    fun logout() {
        firebaseAuth.signOut()
        sessionManager.clearSession()
    }
}