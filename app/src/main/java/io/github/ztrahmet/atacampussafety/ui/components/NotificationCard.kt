package io.github.ztrahmet.atacampussafety.ui.components

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ManageSearch
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.ztrahmet.atacampussafety.data.model.Notification
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.data.model.NotificationType
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyGreen
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyOrange
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyRed
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NotificationCard(
    notification: Notification,
    onClick: () -> Unit
) {
    // Get dynamic icon and color based on the Notification Type
    val typeIcon = getNotificationIcon(notification.type)
    val typeColor = getNotificationColor(notification.type)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Icon + Type Name + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Side: Icon and Type Name
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = null,
                        tint = typeColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = notification.type.name.replace("_", " "),
                        style = MaterialTheme.typography.labelMedium,
                        color = typeColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Right Side: Status Badge
                StatusBadge(status = notification.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body: Title & Description
            Text(
                text = notification.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = notification.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Footer: Date
            val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            Text(
                text = dateFormat.format(notification.timestamp),
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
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
        contentColor = color,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

// HELPER FUNCTIONS

@Composable
fun getNotificationIcon(type: NotificationType): ImageVector {
    return when (type) {
        NotificationType.HEALTH -> Icons.Default.MedicalServices
        NotificationType.SECURITY -> Icons.Default.Security
        NotificationType.NATURAL_DISASTER -> Icons.Default.Tsunami
        NotificationType.FIRE -> Icons.Default.LocalFireDepartment
        NotificationType.THEFT -> Icons.Default.Warning
        NotificationType.HARASSMENT -> Icons.Default.DoNotDisturb
        NotificationType.LOST_AND_FOUND -> Icons.AutoMirrored.Filled.ManageSearch
        NotificationType.TECHNICAL_ISSUE -> Icons.Default.Build
        NotificationType.OTHER -> Icons.Default.Info
    }
}

fun getNotificationColor(type: NotificationType): Color {
    return when (type) {
        NotificationType.HEALTH -> Color(0xFF30C21D)
        NotificationType.SECURITY -> Color(0xFF2659FF)
        NotificationType.NATURAL_DISASTER -> Color(0xFFE39922)
        NotificationType.FIRE -> Color(0xFFFF2626)
        NotificationType.THEFT -> Color(0xFFFF26F8)
        NotificationType.HARASSMENT -> Color(0xFF7D26FF)
        NotificationType.LOST_AND_FOUND -> Color(0xFF8FB51B)
        NotificationType.TECHNICAL_ISSUE -> Color(0xFF1DBF71)
        NotificationType.OTHER -> Color(0xFF1FB9D1)
    }
}