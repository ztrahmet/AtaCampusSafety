package io.github.ztrahmet.atacampussafety.ui.detail

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ztrahmet.atacampussafety.data.model.Notification
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.data.model.Role
import io.github.ztrahmet.atacampussafety.data.model.User
import io.github.ztrahmet.atacampussafety.data.repository.FirestoreRepository
import io.github.ztrahmet.atacampussafety.utils.Resource
import io.github.ztrahmet.atacampussafety.utils.SessionManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationDetailViewModel @Inject constructor(
    private val repository: FirestoreRepository,
    private val sessionManager: SessionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val notificationId: String = checkNotNull(savedStateHandle["notificationId"])

    private val _notificationState = MutableStateFlow<Resource<Notification>>(Resource.Loading())
    val notificationState: StateFlow<Resource<Notification>> = _notificationState.asStateFlow()

    private val _reporterState = MutableStateFlow<Resource<User>?>(null)
    val reporterState: StateFlow<Resource<User>?> = _reporterState.asStateFlow()

    private val _updateStatusState = MutableStateFlow<Resource<Boolean>>(Resource.Success(false))
    val updateStatusState: StateFlow<Resource<Boolean>> = _updateStatusState.asStateFlow()

    private val _deleteState = MutableStateFlow<Resource<Boolean>?>(null)
    val deleteState: StateFlow<Resource<Boolean>?> = _deleteState.asStateFlow()

    // User & Role Logic
    private val currentUserId: StateFlow<String?> = sessionManager.currentUser
        .map { it?.uid }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val isAdmin: StateFlow<Boolean> = sessionManager.currentUser
        .map { it?.role == Role.ADMIN }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isOwner: StateFlow<Boolean> = combine(_notificationState, currentUserId) { resource, uid ->
        val notification = resource.data
        notification != null && uid != null && notification.userId == uid
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isFollowing: StateFlow<Boolean> = combine(_notificationState, currentUserId) { resource, uid ->
        val notification = resource.data
        notification != null && uid != null && notification.followers.contains(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)


    init {
        loadNotification()
    }
    // Fetch the specific report from Firestore
    fun loadNotification() {
        viewModelScope.launch {
            _notificationState.value = Resource.Loading()
            val result = repository.getNotification(notificationId)
            _notificationState.value = result
            if (result is Resource.Success && result.data != null) {
                loadReporterInfo(result.data.userId)
            }
        }
    }
    // Fetch user details
    private fun loadReporterInfo(userId: String) {
        viewModelScope.launch {
            _reporterState.value = repository.getUser(userId)
        }
    }

    fun updateStatus(newStatus: NotificationStatus) {
        viewModelScope.launch {
            _updateStatusState.value = Resource.Loading()
            val result = repository.updateNotificationStatus(notificationId, newStatus)
            _updateStatusState.value = result
            // Refresh data to show new status on screen
            if (result is Resource.Success) loadNotification()
        }
    }

    fun deleteNotification() {
        viewModelScope.launch {
            _deleteState.value = Resource.Loading()
            _deleteState.value = repository.deleteNotification(notificationId)
        }
    }

    fun toggleFollow() {
        viewModelScope.launch {
            val uid = currentUserId.value ?: return@launch
            val currentlyFollowing = isFollowing.value
            repository.toggleFollowNotification(notificationId, uid, !currentlyFollowing)
            loadNotification()
        }
    }
}

