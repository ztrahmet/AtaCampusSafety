package io.github.ztrahmet.atacampussafety.ui.home.components

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ztrahmet.atacampussafety.data.model.Notification
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import java.text.SimpleDateFormat
import java.util.Locale

// --- UI COMPONENTS ---
// Renders a placeholder view when there are no notifications to display.
@Composable
fun EmptyStateUI() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.NotificationsOff,
            null,
            tint = Color.Gray,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text("No notifications found.", color = Color.Gray)
    }
}

// A custom Filter Chip component that supports custom colors and icons
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterChipUI(
    label: String,
    selected: Boolean,
    customColor: Color? = null,
    onClick: () -> Unit
) {
    // Determine colors based on selection and custom color
    val baseColor = customColor ?: MaterialTheme.colorScheme.primary
    val container = if (selected) baseColor else Color.Transparent
    val content = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (selected) Color.Transparent else MaterialTheme.colorScheme.outline.copy(0.3f)

    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
        // Shows the category icon if custom color is used, or a checkmark if generic selected
        leadingIcon = if (customColor != null) {
            { Icon(getTypeIcon(label), null, Modifier.size(18.dp), tint = content) }
        } else if (selected) {
            { Icon(Icons.Default.Check, null, Modifier.size(18.dp)) }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = container,
            labelColor = content,
            selectedContainerColor = container,
            selectedLabelColor = content,
            selectedLeadingIconColor = content
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = border
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.height(32.dp)
    )
}

// Renders a single notification card with icon, text details, and status badge.
@Composable
fun NotificationItem(notification: Notification) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // Category Icon
            Icon(
                imageVector = getTypeIcon(notification.type.name),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )

            Spacer(Modifier.width(16.dp))

            // Text Content (Title, Description, Date)
            Column(Modifier.weight(1f)) {
                Text(notification.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    notification.description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
                Spacer(Modifier.height(6.dp))
                val sdf = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault())
                Text(sdf.format(notification.timestamp), fontSize = 11.sp, color = Color.Gray)
            }

            // Status Badge (Colored background based on status)
            val (statusColor, statusText) = when (notification.status) {
                NotificationStatus.OPEN -> Color(0xFFD32F2F) to "OPEN"
                NotificationStatus.IN_REVIEW -> Color(0xFFF57C00) to "IN PROGRESS"
                NotificationStatus.RESOLVED -> Color(0xFF388E3C) to "RESOLVED"
            }
            Surface(color = statusColor.copy(0.15f), shape = RoundedCornerShape(6.dp)) {
                Text(
                    statusText,
                    color = statusColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(8.dp, 4.dp)
                )
            }
        }
    }
}

// --- HELPER FUNCTIONS ---
fun getTypeColor(type: String): Color = when (type) {
    "FIRE" -> Color(0xFFD32F2F)
    "THEFT", "SECURITY" -> Color(0xFF1976D2)
    "HEALTH" -> Color(0xFF388E3C)
    "NATURAL_DISASTER" -> Color(0xFFF57C00)
    "HARASSMENT" -> Color(0xFF7B1FA2)
    else -> Color(0xFF5D4037)
}

@Composable
fun getTypeIcon(type: String): ImageVector = when (type) {
    "FIRE" -> Icons.Default.LocalFireDepartment
    "THEFT" -> Icons.Default.Warning
    "HEALTH" -> Icons.Default.MedicalServices
    "NATURAL_DISASTER" -> Icons.Default.Tsunami
    "SECURITY" -> Icons.Default.Security
    "HARASSMENT" -> Icons.Default.DoNotDisturb
    "TECHNICAL_ISSUE" -> Icons.Default.Build
    "LOST_AND_FOUND" -> Icons.AutoMirrored.Filled.ManageSearch
    else -> Icons.Default.Info
}