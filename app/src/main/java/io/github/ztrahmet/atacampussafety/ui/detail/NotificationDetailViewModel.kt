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
import io.github.ztrahmet.atacampussafety.data.repository.FirestoreRepository
import io.github.ztrahmet.atacampussafety.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationDetailViewModel @Inject constructor(
    private val repository: FirestoreRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Get the ID passed from navigation automatically
    private val notificationId: String = checkNotNull(savedStateHandle["notificationId"])

    private val _notificationState = MutableStateFlow<Resource<Notification>>(Resource.Loading())
    val notificationState: StateFlow<Resource<Notification>> = _notificationState.asStateFlow()

    init {
        loadNotification()
    }

    // Fetch the specific report from Firestore
    fun loadNotification() {
        viewModelScope.launch {
            _notificationState.value = Resource.Loading()
            _notificationState.value = repository.getNotification(notificationId)
        }
    }
}