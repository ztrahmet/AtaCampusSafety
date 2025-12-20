package io.github.ztrahmet.atacampussafety.ui.create

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import io.github.ztrahmet.atacampussafety.data.model.NotificationType
import io.github.ztrahmet.atacampussafety.ui.home.components.getTypeColor
import io.github.ztrahmet.atacampussafety.ui.home.components.getTypeIcon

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
            // Incident Type Selector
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

            // Form Fields
            OutlinedTextField(
                value = title,
                onValueChange = { viewModel.onTitleChanged(it) },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = description,
                onValueChange = { viewModel.onDescriptionChanged(it) },
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                maxLines = 5
            )

            //  Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { println("Location button successful") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.LocationOn, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (locationCoordinates != null) "Attached" else "Location")
                }

                OutlinedButton(
                    onClick = { println("Camera button successful") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PhotoCamera, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (selectedImageUri != null) "Selected" else "Photo")
                }
            }

            // Image Preview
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
                onClick = {
                    println("Submit test: Title: $title, desc: $description")
                    viewModel.submitReport()
                          },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("SUBMIT REPORT", fontWeight = FontWeight.Bold)
            }
        }
    }
}