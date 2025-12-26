package io.github.ztrahmet.atacampussafety.ui.admin

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.functions.FirebaseFunctions
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ztrahmet.atacampussafety.data.model.Notification
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.data.repository.FirestoreRepository
import io.github.ztrahmet.atacampussafety.utils.Resource
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val repository: FirestoreRepository
) : ViewModel() {

    // Stats State (Map of Status -> Count)
    private val _stats = MutableStateFlow<Map<NotificationStatus, Int>>(emptyMap())
    val stats: StateFlow<Map<NotificationStatus, Int>> = _stats.asStateFlow()

    // Work Queue State (In Review items only)
    private val _inReviewNotifications =
        MutableStateFlow<Resource<List<Notification>>>(Resource.Loading())
    val inReviewNotifications: StateFlow<Resource<List<Notification>>> =
        _inReviewNotifications.asStateFlow()

    // Firebase Functions Instance
    private val functions = FirebaseFunctions.getInstance()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            repository.getNotifications().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val list = result.data ?: emptyList()

                        // Calculate Stats
                        val statsMap = list.groupingBy { it.status }.eachCount()
                        _stats.value = statsMap

                        // Filter for "In Review" list
                        val inReview = list.filter { it.status == NotificationStatus.IN_REVIEW }
                        _inReviewNotifications.value = Resource.Success(inReview)
                    }

                    is Resource.Error -> {
                        _inReviewNotifications.value =
                            Resource.Error(result.message ?: "Error loading data")
                    }

                    is Resource.Loading -> {
                        _inReviewNotifications.value = Resource.Loading()
                    }
                }
            }
        }
    }

    /**
     * Calls the 'sendEmergencyBroadcast' Cloud Function.
     */
    fun sendBroadcast(message: String, onResult: (String) -> Unit) {
        val data = hashMapOf("message" to message)

        functions
            .getHttpsCallable("sendEmergencyBroadcast")
            .call(data)
            .addOnSuccessListener {
                onResult("Broadcast Sent!")
            }
            .addOnFailureListener { e ->
                onResult("Broadcast Failed: ${e.message}")
            }
    }
}