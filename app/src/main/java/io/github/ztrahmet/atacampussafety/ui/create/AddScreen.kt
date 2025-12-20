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
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.location.LocationServices
import coil.compose.rememberAsyncImagePainter
import io.github.ztrahmet.atacampussafety.data.model.NotificationType
import io.github.ztrahmet.atacampussafety.ui.home.components.getTypeColor
import io.github.ztrahmet.atacampussafety.ui.home.components.getTypeIcon
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddViewModel = hiltViewModel()
) {
    // State Collection
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val selectedType by viewModel.selectedType.collectAsState()
    val selectedImageUri by viewModel.selectedImageUri.collectAsState()
    val locationCoordinates by viewModel.locationCoordinates.collectAsState()

    // Dialog for selecting between Camera and Gallery

    var showImageSourceDialog by remember { mutableStateOf(false) }

    // Launcher to pick an image from the Gallery
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        viewModel.onImageSelected(uri)
    }

    // Launcher to capture an image using the System Camera
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && viewModel.tempImageUri != null) {
            viewModel.onImageSelected(viewModel.tempImageUri)
        }
    }


    val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            // When permission is granted get location
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) viewModel.onLocationSelected(loc.latitude, loc.longitude)
                    else Toast.makeText(context, "No location found. Open Maps first.", Toast.LENGTH_LONG).show()
                }
            } catch (_: SecurityException) {}
        } else {
            Toast.makeText(context, "Location permission is required to attach GPS data.", Toast.LENGTH_SHORT).show()
        }
    }

    // Dialog for selecting the image source
    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Choose Image Source") },
            text = { Text("Take a new photo or select from gallery?") },
            confirmButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    try {
                        val uri = createImageFile(context)
                        viewModel.tempImageUri = uri
                        cameraLauncher.launch(uri)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Camera Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
                }) { Text("Camera") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    galleryLauncher.launch("image/*")
                }) { Text("Gallery") }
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // A. Incident Type Selector
            Text("Select Incident Type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(NotificationType.values().filter { it != NotificationType.OTHER }) { type ->
                    val isSelected = selectedType == type
                    val color = getTypeColor(type.name)
                    InputChip(
                        selected = isSelected,
                        onClick = { viewModel.onTypeSelected(type) },
                        label = { Text(type.name) },
                        leadingIcon = {
                            if (isSelected) Icon(Icons.Default.Check, null)
                            else Icon(getTypeIcon(type.name), null, tint = color)
                        },
                        colors = InputChipDefaults.inputChipColors(
                            selectedContainerColor = color.copy(alpha = 0.2f),
                            selectedLabelColor = color,
                            selectedLeadingIconColor = color
                        )
                    )
                }
            }

            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { viewModel.onTitleChanged(it) },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            // Description Input
            OutlinedTextField(
                value = description,
                onValueChange = { viewModel.onDescriptionChanged(it) },
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                maxLines = 5
            )

            // Buttons to attach Location and Photos for visual feedback
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Location button
                OutlinedButton(
                    onClick = {
                        if (locationCoordinates != null) {
                            viewModel.clearLocation()
                            Toast.makeText(context, "Location detached", Toast.LENGTH_SHORT).show()
                        } else {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                                // Permission exists, try to get last known location
                                fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                                    if (loc != null) viewModel.onLocationSelected(loc.latitude, loc.longitude)
                                    else Toast.makeText(context, "Location could not be determined. Try opening Maps.", Toast.LENGTH_LONG).show()
                                }
                            } else {
                                // Request permission
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.LocationOn, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (locationCoordinates != null) "Attached" else "Location")
                }

                // Camera Button
                OutlinedButton(
                    onClick = { showImageSourceDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PhotoCamera, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (selectedImageUri != null) "Selected" else "Photo")
                }
            }

            // Displays the preview of the selected image
            if (selectedImageUri != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(selectedImageUri),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Submit Button
            Button(
                onClick = { viewModel.submitReport() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("SUBMIT REPORT", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Creates a temporary file to store the image captured by the camera.
fun createImageFile(context: Context): Uri {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val storageDir = context.externalCacheDir
    val file = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
}