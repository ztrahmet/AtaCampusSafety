package io.github.ztrahmet.atacampussafety.ui.create

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ztrahmet.atacampussafety.data.model.Notification
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.data.model.NotificationType
import io.github.ztrahmet.atacampussafety.data.repository.FirestoreRepository
import io.github.ztrahmet.atacampussafety.utils.CampusBoundaries
import io.github.ztrahmet.atacampussafety.utils.Resource
import io.github.ztrahmet.atacampussafety.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreateViewModel @Inject constructor(
    private val repository: FirestoreRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    // MutableStateFlow to hold the input values in real-time.

    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()

    private val _selectedType = MutableStateFlow(NotificationType.OTHER)
    val selectedType = _selectedType.asStateFlow()

    // The path (URI) of the selected image on the phone
    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri = _selectedImageUri.asStateFlow()

    // Location (Latitude, Longitude)
    private val _locationCoordinates = MutableStateFlow<Pair<Double, Double>?>(null)
    val locationCoordinates = _locationCoordinates.asStateFlow()
    private val _locationError = MutableStateFlow<String?>(null)
    val locationError = _locationError.asStateFlow()

    // Status of the submission process (Idle, Loading, Success, Error)
    private val _submissionState = MutableStateFlow<Resource<Boolean>>(Resource.Success(false))
    val submissionState = _submissionState.asStateFlow()

    // Holds the temporary URI of the photo to be taken by the camera.
    var tempImageUri: Uri? = null

    // --- Events ---
    fun onTitleChanged(newTitle: String) {
        _title.value = newTitle
    }

    fun onDescriptionChanged(newDesc: String) {
        _description.value = newDesc
    }

    fun onTypeSelected(type: NotificationType) {
        _selectedType.value = type
    }

    fun onImageSelected(uri: Uri?) {
        _selectedImageUri.value = uri
    }

    //Location with Boundary Check
    fun onLocationSelected(lat: Double, lng: Double) {
        if (CampusBoundaries.isInsideCampus(lat, lng)) {
            _locationCoordinates.value = lat to lng
            _locationError.value = null
        } else {
            _locationCoordinates.value = null
            _locationError.value =
                "You are outside campus boundaries. Reports are limited to the campus area."
        }
    }

    fun clearLocation() {
        _locationCoordinates.value = null
        _locationError.value = null
    }

    fun submitReport() {
        val loc = _locationCoordinates.value
        // Check Mandatory Location
        if (loc == null) {
            _locationError.value = "Location is mandatory."
            return
        }
        val currentTitle = _title.value.trim()
        val currentDesc = _description.value.trim()
        val userId = sessionManager.getCurrentUserId()
        val imageUri = _selectedImageUri.value

        if (currentTitle.length < 10) {
            _submissionState.value = Resource.Error("Title must be at least 5 characters.")
            return
        }
        if (currentDesc.length < 25) {
            _submissionState.value = Resource.Error("Description must be at least 10 characters.")
            return
        }

        if (userId == null) {
            _submissionState.value = Resource.Error("User session expired. Please login again.")
            return
        }

        viewModelScope.launch {
            _submissionState.value = Resource.Loading()

            var uploadedImageUrl: String? = null

            // Upload Image (If selected)
            if (imageUri != null) {
                when (val uploadResult = repository.uploadImage(imageUri)) {
                    is Resource.Success -> {
                        uploadedImageUrl = uploadResult.data
                    }

                    is Resource.Error -> {
                        _submissionState.value =
                            Resource.Error("Image upload failed: ${uploadResult.message}")
                        return@launch
                    }

                    else -> {}
                }
            }

            // Create Notification Object
            val newNotification = Notification(
                id = UUID.randomUUID().toString(),
                userId = userId,
                title = currentTitle,
                description = currentDesc,
                type = _selectedType.value,
                status = NotificationStatus.OPEN,
                timestamp = Date(),
                imageUrl = uploadedImageUrl,
                latitude = loc.first,
                longitude = loc.second,
                followers = listOf(userId)
            )

            // Save to Firestore
            val result = repository.addNotification(newNotification)
            _submissionState.value = if (result is Resource.Success) Resource.Success(true)
            else Resource.Error(result.message ?: "Failed.")
        }
    }

    // Reset state after successful navigation
    fun resetState() {
        _submissionState.value = Resource.Success(false)
        _title.value = ""
        _description.value = ""
        _selectedType.value = NotificationType.OTHER
        _selectedImageUri.value = null
        _locationCoordinates.value = null
        _locationError.value = null
    }
}