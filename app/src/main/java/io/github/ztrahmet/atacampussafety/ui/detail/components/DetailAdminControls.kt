package io.github.ztrahmet.atacampussafety.ui.detail.components

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyGreen
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyOrange
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyRed

@Composable
fun AdminStatusControl(
    currentStatus: NotificationStatus,
    isLoading: Boolean,
    onUpdateStatus: (NotificationStatus) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Update Status:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusActionButton(
                        text = "OPEN",
                        isActive = currentStatus == NotificationStatus.OPEN,
                        color = SafetyRed,
                        icon = Icons.Default.Warning,
                        onClick = { onUpdateStatus(NotificationStatus.OPEN) },
                        modifier = Modifier.weight(1f)
                    )

                    StatusActionButton(
                        text = "REVIEW",
                        isActive = currentStatus == NotificationStatus.IN_REVIEW,
                        color = SafetyOrange,
                        icon = Icons.Default.Pending,
                        onClick = { onUpdateStatus(NotificationStatus.IN_REVIEW) },
                        modifier = Modifier.weight(1f)
                    )

                    StatusActionButton(
                        text = "DONE",
                        isActive = currentStatus == NotificationStatus.RESOLVED,
                        color = SafetyGreen,
                        icon = Icons.Default.CheckCircle,
                        onClick = { onUpdateStatus(NotificationStatus.RESOLVED) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusActionButton(
    text: String,
    isActive: Boolean,
    color: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (isActive) color else MaterialTheme.colorScheme.surface
    val contentColor = if (isActive) Color.White else color

    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = if (isActive) null else BorderStroke(1.dp, color),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}