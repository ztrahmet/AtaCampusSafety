package io.github.ztrahmet.atacampussafety.ui.home

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ztrahmet.atacampussafety.data.model.Notification
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.data.repository.FirestoreRepository
import io.github.ztrahmet.atacampussafety.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ViewModel responsible for managing the UI state of the Home Screen.
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: FirestoreRepository,
    private val auth: FirebaseAuth // Needed to check if the current user follows a notification
) : ViewModel() {
    // The UI State of View (Loading, Success, or Error)
    private val _homeState = MutableStateFlow<Resource<List<Notification>>>(Resource.Loading())
    val homeState = _homeState.asStateFlow()

    // Local cache of raw data from Firestore.
    private var allNotifications: List<Notification> = emptyList()

    // State for the Search Bar input
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    // State for the selected Filter (example: "All", "Open", "FIRE")
    private val _activeFilter = MutableStateFlow("All")
    val activeFilter = _activeFilter.asStateFlow()

    init {
        // Start listening to real-time updates as soon as the ViewModel is created
        listenToNotifications()
    }

    private fun listenToNotifications() {
        viewModelScope.launch {
            repository.getNotifications().collect { resource ->
                if (resource is Resource.Success) {
                    allNotifications = resource.data ?: emptyList()
                    // Re-apply filters immediately when new data arrives
                    applyFiltersAndSearch()
                }
                if (resource !is Resource.Loading) {
                    // Update state only if not loading to prevent flickering
                    if (resource is Resource.Error) _homeState.value =
                        Resource.Error(resource.message ?: "Error")
                }
            }
        }
    }

    // Called when the user types in the search bar.
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        applyFiltersAndSearch()
    }

    // Called when the user selects a filter
    fun onFilterChanged(filter: String) {
        _activeFilter.value = filter
        applyFiltersAndSearch()
    }

    private fun applyFiltersAndSearch() {
        val query = _searchQuery.value.trim()
        val filter = _activeFilter.value
        val userId = auth.currentUser?.uid

        // 1. Filtering Logic
        val filtered = allNotifications.filter { note ->
            // Search Match: Checks if Title or Description contains the query (Case-Insensitive)
            val matchesSearch = query.isEmpty() ||
                    note.title.contains(query, true) ||
                    note.description.contains(query, true)

            // Filter Match: Checks against Status, Followers, or Notification Type
            val matchesFilter = when (filter) {
                "All" -> true
                "Open" -> note.status == NotificationStatus.OPEN
                "Followed" -> userId != null && note.followers.contains(userId)
                else -> note.type.name == filter // Type filtering (FIRE, THEFT etc.)
            }
            // Both conditions must be true
            matchesSearch && matchesFilter
        }.sortedByDescending { it.timestamp }
        // Update the UI state with the processed list
        _homeState.value = Resource.Success(filtered)
    }
}