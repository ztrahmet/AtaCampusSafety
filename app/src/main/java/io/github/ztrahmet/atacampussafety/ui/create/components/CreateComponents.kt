package io.github.ztrahmet.atacampussafety.ui.create.components

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import io.github.ztrahmet.atacampussafety.data.model.NotificationType
import io.github.ztrahmet.atacampussafety.ui.home.components.getTypeColor
import io.github.ztrahmet.atacampussafety.ui.home.components.getTypeIcon

// Form structure
@Composable
fun ReportFormContent(
    paddingValues: PaddingValues,
    selectedType: NotificationType,
    onTypeSelected: (NotificationType) -> Unit,
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    hasLocation: Boolean,
    selectedImageUri: Uri?,
    onLocationClick: () -> Unit,
    onImageClick: () -> Unit,
    isLoading: Boolean,
    onSubmitClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // A. Incident Type Selection
        IncidentTypeSelector(selectedType, onTypeSelected)

        // B. Text Inputs
        ReportFormFields(title, onTitleChange, description, onDescriptionChange)

        // C. Attachments (Location, Camera)
        AttachmentButtons(
            hasLocation = hasLocation,
            hasImage = selectedImageUri != null,
            onLocationClick = onLocationClick,
            onImageClick = onImageClick
        )

        // D. Image Preview
        if (selectedImageUri != null) {
            ImagePreviewCard(uri = selectedImageUri)
        }

        Spacer(modifier = Modifier.weight(1f))

        // E. Submit Action
        SubmitButton(isLoading = isLoading, onClick = onSubmitClick)
    }
}

// Dialog for selecting the image source
@Composable
fun ImageSourceDialog(
    onDismiss: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Image Source") },
        text = { Text("Take a new photo or select from gallery?") },
        confirmButton = {
            TextButton(onClick = onCameraClick) { Text("Camera") }
        },
        dismissButton = {
            TextButton(onClick = onGalleryClick) { Text("Gallery") }
        }
    )
}

// A Horizontal Selector for choosing the type of incident (Fire, Theft, etc.)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidentTypeSelector(
    selectedType: NotificationType,
    onTypeSelected: (NotificationType) -> Unit
) {
    Text(
        "Select Incident Type",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    // Horizontal list container
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(NotificationType.values().filter { it != NotificationType.OTHER }) { type ->
            val isSelected = selectedType == type
            val color = getTypeColor(type.name)
            InputChip(
                selected = isSelected,
                onClick = { onTypeSelected(type) },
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
}

// Input fields for the Report Title and Description
@Composable
fun ReportFormFields(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit
) {
    // Title Input
    OutlinedTextField(
        value = title, onValueChange = onTitleChange, label = { Text("Title") },
        modifier = Modifier.fillMaxWidth(), singleLine = true
    )
    // Description Input
    OutlinedTextField(
        value = description, onValueChange = onDescriptionChange, label = { Text("Description") },
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp), maxLines = 5
    )
}

// Buttons to attach Location and Photos for visual feedback
@Composable
fun AttachmentButtons(
    hasLocation: Boolean,
    hasImage: Boolean,
    onLocationClick: () -> Unit,
    onImageClick: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        // Location Button
        OutlinedButton(
            onClick = onLocationClick, modifier = Modifier.weight(1f),
            colors = if (hasLocation) ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else ButtonDefaults.outlinedButtonColors()
        ) {
            Icon(Icons.Default.LocationOn, null)
            Spacer(Modifier.width(8.dp))
            Text(if (hasLocation) "Attached" else "Location")
        }
        // Camera or Photo Button
        OutlinedButton(
            onClick = onImageClick, modifier = Modifier.weight(1f),
            colors = if (hasImage) ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else ButtonDefaults.outlinedButtonColors()
        ) {
            Icon(Icons.Default.PhotoCamera, null)
            Spacer(Modifier.width(8.dp))
            Text(if (hasImage) "Selected" else "Photo")
        }
    }
}

// Displays the preview of the selected image
@Composable
fun ImagePreviewCard(uri: Uri) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp), shape = RoundedCornerShape(12.dp)
    ) {
        Image(
            painter = rememberAsyncImagePainter(uri),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// The primary action button to save the report
@Composable
fun SubmitButton(isLoading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick, modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp), enabled = !isLoading
    ) {
        if (isLoading) CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            color = Color.White
        )
        else Text("SUBMIT REPORT", fontWeight = FontWeight.Bold)
    }
}