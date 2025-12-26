package io.github.ztrahmet.atacampussafety.ui.detail

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.ztrahmet.atacampussafety.utils.Resource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.ui.theme.*
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMap: () -> Unit,
    viewModel: NotificationDetailViewModel = hiltViewModel()
) {
    val notificationState by viewModel.notificationState.collectAsState()

    // Role & Permission States
    val isAdmin by viewModel.isAdmin.collectAsState()
    val isOwner by viewModel.isOwner.collectAsState()

    val updateStatusState by viewModel.updateStatusState.collectAsState()
    val deleteState by viewModel.deleteState.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    LaunchedEffect(deleteState) {
        if (deleteState is Resource.Success) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Incident Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (val state = notificationState) {
                is Resource.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is Resource.Error -> Text(
                    "Error: ${state.message}",
                    modifier = Modifier.align(Alignment.Center)
                )

                is Resource.Success -> {
                    val notification = state.data
                    if (notification != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState)
                        ) {
                            ImageHeader(notification.imageUrl)

                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    notification.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                StatusBadge(notification.status)

                                Spacer(modifier = Modifier.height(16.dp))

                                val date = java.text.SimpleDateFormat(
                                    "dd MMM yyyy, HH:mm",
                                    java.util.Locale.getDefault()
                                ).format(notification.timestamp)
                                Text("Date: $date", style = MaterialTheme.typography.bodyMedium)

                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    "Description",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    notification.description,
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                // Map Button
                                val hasLocation =
                                    notification.latitude != 0.0 && notification.longitude != 0.0
                                Button(
                                    onClick = { onNavigateToMap() },
                                    enabled = hasLocation,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (hasLocation) "View Location" else "No Location")
                                }

                                // Admin Actions
                                if (isAdmin) {
                                    Spacer(modifier = Modifier.height(32.dp))
                                    Text(
                                        "Admin Actions",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )

                                    if (updateStatusState is Resource.Loading) {
                                        CircularProgressIndicator()
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            Button(onClick = {
                                                viewModel.updateStatus(
                                                    NotificationStatus.OPEN
                                                )
                                            }) { Text("OPEN") }
                                            Button(onClick = {
                                                viewModel.updateStatus(
                                                    NotificationStatus.IN_REVIEW
                                                )
                                            }) { Text("REVIEW") }
                                            Button(onClick = {
                                                viewModel.updateStatus(
                                                    NotificationStatus.RESOLVED
                                                )
                                            }) { Text("DONE") }
                                        }
                                    }
                                }
                                // Delete Button
                                val canDelete =
                                    isAdmin || (isOwner && notification.status == NotificationStatus.OPEN)

                                if (canDelete) {
                                    Spacer(modifier = Modifier.height(24.dp))
                                    Button(
                                        onClick = { showDeleteDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Delete Incident")
                                    }
                                }

                                Spacer(modifier = Modifier.height(40.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Delete Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Incident?") },
            text = { Text("Are you sure? This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteNotification(); showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun ImageHeader(imageUrl: String?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (!imageUrl.isNullOrEmpty()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Incident Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Image,
                    null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun StatusBadge(status: NotificationStatus) {
    val (color, text) = when (status) {
        NotificationStatus.OPEN -> SafetyRed to "OPEN"
        NotificationStatus.IN_REVIEW -> SafetyOrange to "IN REVIEW"
        NotificationStatus.RESOLVED -> SafetyGreen to "RESOLVED"
    }
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}