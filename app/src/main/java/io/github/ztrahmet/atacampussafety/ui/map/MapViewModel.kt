package io.github.ztrahmet.atacampussafety.ui.map

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ztrahmet.atacampussafety.data.model.Notification
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.data.repository.FirestoreRepository
import io.github.ztrahmet.atacampussafety.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val repository: FirestoreRepository
) : ViewModel() {

    private val _mapState = MutableStateFlow<Resource<List<Notification>>>(Resource.Loading())
    val mapState: StateFlow<Resource<List<Notification>>> = _mapState.asStateFlow()

    init {
        loadMapData()
    }

    private fun loadMapData() {
        viewModelScope.launch {
            repository.getNotifications().collect { result ->
                if (result is Resource.Success) {
                    // Filters
                    val validLocations = result.data?.filter {
                        it.latitude != null &&
                                it.longitude != null &&
                                it.status != NotificationStatus.RESOLVED
                    } ?: emptyList()

                    _mapState.value = Resource.Success(validLocations)
                } else {
                    _mapState.value = result
                }
            }
        }
    }
}