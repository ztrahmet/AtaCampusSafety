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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import io.github.ztrahmet.atacampussafety.data.model.NotificationType
import io.github.ztrahmet.atacampussafety.ui.components.getNotificationColor
import io.github.ztrahmet.atacampussafety.ui.components.getNotificationIcon

// FORM STRUCTURE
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
    locationError: String? = null,
    selectedImageUri: Uri?,
    onLocationClick: () -> Unit,
    onImageClick: () -> Unit,
    onImageRemoveClick: () -> Unit,
    isLoading: Boolean,
    onSubmitClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = paddingValues.calculateTopPadding())
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top Spacing
        Spacer(modifier = Modifier.height(16.dp))

        // Incident Type Selection
        IncidentTypeSelector(selectedType, onTypeSelected)

        // Text Inputs
        ReportFormFields(title, onTitleChange, description, onDescriptionChange)

        // Attachments (Location, Camera)
        AttachmentButtons(
            hasLocation = hasLocation,
            hasImage = selectedImageUri != null,
            onLocationClick = onLocationClick,
            onImageClick = onImageClick
        )
        // If user is not in the campus boundaries
        if (locationError != null) {
            Text(
                text = locationError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // Image Preview
        if (selectedImageUri != null) {
            ImagePreviewCard(
                uri = selectedImageUri,
                onRemoveClick = onImageRemoveClick
            )
        }
        // Title must be at least 10 chars
        // Description must be at least 25 chars
        // Location is mandatory
        val isTitleValid = title.trim().length >= 10
        val isDescValid = description.trim().length >= 25
        val isFormValid = isTitleValid && isDescValid && hasLocation

        // Submit Action
        SubmitButton(isLoading = isLoading, onClick = onSubmitClick, enabled = isFormValid)

        if (!isFormValid && title.isNotEmpty()) {
            if (!isTitleValid) {
                Text(
                    "Title must be at least 10 characters.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            } else if (!isDescValid) {
                Text(
                    "Description must be at least 25 characters.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            } else if (!hasLocation) {
                Text(
                    "Location is mandatory. Please attach coordinates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        // Bottom Spacing for scrolling
        Spacer(modifier = Modifier.height(32.dp))
    }
}

// SUB-COMPONENTS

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

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(NotificationType.entries) { type ->
            val isSelected = selectedType == type
            val typeColor = getNotificationColor(type)
            val typeIcon = getNotificationIcon(type)

            InputChip(
                selected = isSelected,
                onClick = { onTypeSelected(type) },
                label = { Text(type.name.replace("_", " ")) },
                leadingIcon = {
                    if (isSelected) {
                        Icon(Icons.Default.Check, null)
                    } else {
                        Icon(typeIcon, null, tint = typeColor)
                    }
                },
                colors = InputChipDefaults.inputChipColors(
                    selectedContainerColor = typeColor.copy(alpha = 0.2f),
                    selectedLabelColor = typeColor,
                    selectedLeadingIconColor = typeColor,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun ReportFormFields(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit
) {

    val TITLE_LIMIT = 50
    val DESC_LIMIT = 500

    OutlinedTextField(
        value = title,
        onValueChange = {
            if (it.length <= TITLE_LIMIT) onTitleChange(it)
        },
        label = { Text("Title") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        // Adding Counter
        supportingText = {
            Text(
                text = "${title.length} / $TITLE_LIMIT",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodySmall
            )
        }
    )
    OutlinedTextField(
        value = description,
        onValueChange = {
            if (it.length <= DESC_LIMIT) onDescriptionChange(it)
        },
        label = { Text("Description") },
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        maxLines = 5,
        shape = RoundedCornerShape(12.dp),
        // Adding Counter
        supportingText = {
            Text(
                text = "${description.length} / $DESC_LIMIT",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodySmall
            )
        }
    )
}

@Composable
fun AttachmentButtons(
    hasLocation: Boolean,
    hasImage: Boolean,
    onLocationClick: () -> Unit,
    onImageClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AttachmentToggleButton(
            isActive = hasLocation,
            label = if (hasLocation) "Attached" else "Location",
            icon = Icons.Default.LocationOn,
            onClick = onLocationClick,
            modifier = Modifier.weight(1f)
        )

        AttachmentToggleButton(
            isActive = hasImage,
            label = if (hasImage) "Selected" else "Photo",
            icon = Icons.Default.PhotoCamera,
            onClick = onImageClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AttachmentToggleButton(
    isActive: Boolean,
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isActive) {
        FilledTonalButton(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(label, fontWeight = FontWeight.Bold)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(label)
        }
    }
}

@Composable
fun ImagePreviewCard(
    uri: Uri,
    onRemoveClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = rememberAsyncImagePainter(uri),
                contentDescription = "Selected Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                contentScale = ContentScale.FillWidth
            )
            // Remove Button
            FilledIconButton(
                onClick = onRemoveClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(32.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove Image",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SubmitButton(isLoading: Boolean, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        enabled = !isLoading && enabled
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White
            )
        } else {
            Text("SUBMIT REPORT", fontWeight = FontWeight.Bold)
        }
    }
}