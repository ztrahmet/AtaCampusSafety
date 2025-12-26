package io.github.ztrahmet.atacampussafety.ui.detail

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.ui.detail.components.AdminStatusControl
import io.github.ztrahmet.atacampussafety.ui.detail.components.CompactInfoRow
import io.github.ztrahmet.atacampussafety.ui.detail.components.ImageHeader
import io.github.ztrahmet.atacampussafety.ui.components.StatusBadge
import io.github.ztrahmet.atacampussafety.utils.Resource
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMap: (String) -> Unit,
    viewModel: NotificationDetailViewModel = hiltViewModel()
) {
    val notificationState by viewModel.notificationState.collectAsState()
    val reporterState by viewModel.reporterState.collectAsState()

    // Role & Permission States
    val isAdmin by viewModel.isAdmin.collectAsState()
    val isOwner by viewModel.isOwner.collectAsState()

    val isFollowing by viewModel.isFollowing.collectAsState()
    val updateStatusState by viewModel.updateStatusState.collectAsState()
    val deleteState by viewModel.deleteState.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(deleteState) {
        if (deleteState is Resource.Success) {
            onNavigateBack()
        }
    }

    val scrollState = rememberScrollState()
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = { Text("Incident Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (notificationState is Resource.Success) {
                        IconButton(onClick = { viewModel.toggleFollow() }) {
                            Icon(
                                imageVector = if (isFollowing) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                                contentDescription = if (isFollowing) "Unfollow" else "Follow",
                                tint = if (isFollowing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (val state = notificationState) {
                is Resource.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is Resource.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            state.message ?: "Unknown Error",
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = { viewModel.loadNotification() }) { Text("Retry") }
                    }
                }

                is Resource.Success -> {
                    val notification = state.data
                    if (notification != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState)
                        ) {
                            // Header Image
                            ImageHeader(notification.imageUrl)

                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = notification.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                // Status Badge
                                StatusBadge(notification.status)

                                Spacer(modifier = Modifier.height(16.dp))
                                // Date Row
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.CalendarToday,
                                        null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.outline
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        dateFormat.format(notification.timestamp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Reporter info
                                if (isAdmin) {
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                                alpha = 0.5f
                                            )
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Default.AdminPanelSettings,
                                                    null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    "Reporter Details",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            HorizontalDivider(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                thickness = 0.5.dp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                                    alpha = 0.2f
                                                )
                                            )

                                            SelectionContainer {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    // Compact Info Row for Admin Card
                                                    when (val rState = reporterState) {
                                                        is Resource.Success -> {
                                                            CompactInfoRow(
                                                                label = "Name",
                                                                value = rState.data?.name
                                                                    ?: "Unknown"
                                                            )
                                                            CompactInfoRow(
                                                                label = "Email",
                                                                value = rState.data?.email
                                                                    ?: "Unknown"
                                                            )
                                                            CompactInfoRow(
                                                                label = "ID",
                                                                value = rState.data?.uid
                                                                    ?: notification.userId
                                                            )
                                                        }

                                                        is Resource.Loading -> Text(
                                                            "Loading info...",
                                                            style = MaterialTheme.typography.bodySmall
                                                        )

                                                        else -> CompactInfoRow(
                                                            label = "ID",
                                                            value = notification.userId
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    // User view
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Person,
                                            null,
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.outline
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "Reported by: Campus Member",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                                Text(
                                    "Description",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    notification.description,
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                Spacer(modifier = Modifier.height(24.dp))
                                if (notification.latitude != null && notification.longitude != null) {
                                    // Map Button
                                    Button(
                                        onClick = { onNavigateToMap(notification.id) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("View Location on Maps")
                                    }
                                }
                                // Admin Actions
                                if (isAdmin) {
                                    Spacer(modifier = Modifier.height(32.dp))
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        "Admin Actions",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AdminStatusControl(
                                        currentStatus = notification.status,
                                        isLoading = updateStatusState is Resource.Loading,
                                        onUpdateStatus = { newStatus ->
                                            viewModel.updateStatus(
                                                newStatus
                                            )
                                        }
                                    )
                                }
                                // Delete button
                                val canDelete =
                                    isAdmin || (isOwner && notification.status == NotificationStatus.OPEN)
                                if (canDelete) {
                                    Spacer(modifier = Modifier.height(24.dp))
                                    OutlinedButton(
                                        onClick = { showDeleteDialog = true },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("DELETE INCIDENT")
                                    }
                                }

                                Spacer(modifier = Modifier.height(32.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Incident?") },
            text = { Text("This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteNotification(); showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                }) { Text("Cancel") }
            }
        )
    }
}