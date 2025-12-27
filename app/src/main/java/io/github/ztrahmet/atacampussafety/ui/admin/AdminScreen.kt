package io.github.ztrahmet.atacampussafety.ui.admin

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.ztrahmet.atacampussafety.ui.admin.components.BroadcastDialog
import io.github.ztrahmet.atacampussafety.ui.admin.components.DashboardStatsRow
import io.github.ztrahmet.atacampussafety.ui.components.NotificationCard
import io.github.ztrahmet.atacampussafety.utils.Resource

@Composable
fun AdminScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val stats by viewModel.stats.collectAsState()
    val inReviewState by viewModel.inReviewNotifications.collectAsState()

    // Context for the Toast
    val context = LocalContext.current

    var showDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
    ) {
        // Title
        item {
            Text(
                text = "Admin Dashboard",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Stats Row
        item {
            DashboardStatsRow(counts = stats)
        }

        // Emergency Broadcast Button
        item {
            Button(
                onClick = { showDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                elevation = ButtonDefaults.buttonElevation(4.dp)
            ) {
                Icon(
                    Icons.Default.Campaign,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onError
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "EMERGENCY BROADCAST",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onError
                )
            }
        }

        // Work Queue Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "In Review",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Show count badge if data is loaded
                if (inReviewState is Resource.Success) {
                    val count = inReviewState.data?.size ?: 0
                    if (count > 0) {
                        Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                text = count.toString(),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }

        // The List (Only IN_REVIEW items)
        when (val state = inReviewState) {
            is Resource.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is Resource.Error -> {
                item {
                    Text(
                        text = "Error: ${state.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            is Resource.Success -> {
                val list = state.data ?: emptyList()
                if (list.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(24.dp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No active investigations.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(list) { notification ->
                        NotificationCard(
                            notification = notification,
                            onClick = { onNavigateToDetail(notification.id) }
                        )
                    }
                }
            }
        }
    }
    // The Dialog Logic
    if (showDialog) {
        BroadcastDialog(
            onDismiss = { showDialog = false },
            onSend = { message ->
                showDialog = false // Close immediately

                // Toast callback
                viewModel.sendBroadcast(message) { resultMessage ->
                    Toast.makeText(context, resultMessage, Toast.LENGTH_LONG).show()
                }
            }
        )
    }
}