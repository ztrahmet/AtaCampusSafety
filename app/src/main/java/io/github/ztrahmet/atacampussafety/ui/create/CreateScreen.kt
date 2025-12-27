package io.github.ztrahmet.atacampussafety.ui.create

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import io.github.ztrahmet.atacampussafety.ui.create.components.ImageSourceDialog
import io.github.ztrahmet.atacampussafety.ui.create.components.ReportFormContent
import io.github.ztrahmet.atacampussafety.utils.Resource
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateViewModel = hiltViewModel()
) {
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val selectedType by viewModel.selectedType.collectAsState()
    val submissionState by viewModel.submissionState.collectAsState()
    val selectedImageUri by viewModel.selectedImageUri.collectAsState()
    val locationCoordinates by viewModel.locationCoordinates.collectAsState()

    var showImageSourceDialog by remember { mutableStateOf(false) }
    val locationError by viewModel.locationError.collectAsState()

    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    LaunchedEffect(locationError) {
        locationError?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    val galleryLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            viewModel.onImageSelected(uri)
        }

    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && viewModel.tempImageUri != null) viewModel.onImageSelected(viewModel.tempImageUri)
        }

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) {
                Toast.makeText(context, "Location permission needed.", Toast.LENGTH_SHORT).show()
            }
        }

    val getLocationAction = {
        try {
            Toast.makeText(context, "Fetching current location...", Toast.LENGTH_SHORT).show()
            val tokenSource = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                tokenSource.token
            )
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        viewModel.onLocationSelected(loc.latitude, loc.longitude)
                    } else {
                        Toast.makeText(context, "Unable to determine location.", Toast.LENGTH_LONG)
                            .show()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, "GPS Error: ${e.localizedMessage}", Toast.LENGTH_LONG)
                        .show()
                }
        } catch (e: SecurityException) {
            Toast.makeText(context, "Permission Error: ${e.localizedMessage}", Toast.LENGTH_LONG)
                .show()
        }
    }

    LaunchedEffect(submissionState) {
        if (submissionState is Resource.Success && submissionState.data == true) {
            Toast.makeText(context, "Report Sent!", Toast.LENGTH_SHORT).show()
            viewModel.resetState()
            onNavigateBack()
        } else if (submissionState is Resource.Error) {
            Toast.makeText(context, submissionState.message, Toast.LENGTH_LONG).show()
        }
    }

    if (showImageSourceDialog) {
        ImageSourceDialog(
            onDismiss = { showImageSourceDialog = false },
            onCameraClick = {
                showImageSourceDialog = false
                try {
                    val uri = createImageFile(context)
                    viewModel.tempImageUri = uri
                    cameraLauncher.launch(uri)
                } catch (e: Exception) {
                    Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG)
                        .show()
                }
            },
            onGalleryClick = {
                showImageSourceDialog = false
                galleryLauncher.launch("image/*")
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Report") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        ReportFormContent(
            paddingValues = padding,
            selectedType = selectedType,
            onTypeSelected = viewModel::onTypeSelected,
            title = title,
            onTitleChange = viewModel::onTitleChanged,
            description = description,
            onDescriptionChange = viewModel::onDescriptionChanged,
            hasLocation = locationCoordinates != null,
            selectedImageUri = selectedImageUri,
            isLoading = submissionState is Resource.Loading,
            onSubmitClick = viewModel::submitReport,
            onImageClick = { showImageSourceDialog = true },
            onImageRemoveClick = { viewModel.onImageSelected(null) },
            locationError = locationError,
            onLocationClick = {
                if (locationCoordinates != null) {
                    viewModel.clearLocation()
                    Toast.makeText(context, "Location removed", Toast.LENGTH_SHORT).show()
                } else {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        getLocationAction()
                    } else {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                }
            }
        )
    }
}

fun createImageFile(context: Context): Uri {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val file = File.createTempFile("JPEG_${timeStamp}_", ".jpg", context.externalCacheDir)
    return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
}