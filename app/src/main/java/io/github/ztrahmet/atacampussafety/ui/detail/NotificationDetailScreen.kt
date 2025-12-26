package io.github.ztrahmet.atacampussafety.ui.detail

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
        Box(modifier = Modifier
            .padding(padding)
            .fillMaxSize()) {
            when (val state = notificationState) {
                is Resource.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is Resource.Error -> Text(
                    "Error: ${state.message}",
                    modifier = Modifier.align(Alignment.Center)
                )

                is Resource.Success -> {
                    val notification = state.data
                    if (notification != null) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                notification.title,
                                style = MaterialTheme.typography.headlineMedium
                            )

                            // Simple date formatting
                            val date = java.text.SimpleDateFormat(
                                "dd MMM yyyy",
                                java.util.Locale.getDefault()
                            ).format(notification.timestamp)
                            Text("Date: $date", style = MaterialTheme.typography.bodyMedium)

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Description", style = MaterialTheme.typography.titleMedium)
                            Text(
                                notification.description,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                    Text(
                        "Data Loaded: ${state.data?.title}",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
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
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Text(
                    "No Image Provided",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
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