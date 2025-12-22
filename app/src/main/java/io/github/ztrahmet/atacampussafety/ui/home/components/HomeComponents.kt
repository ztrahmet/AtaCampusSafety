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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ztrahmet.atacampussafety.data.model.NotificationType
import io.github.ztrahmet.atacampussafety.ui.components.getNotificationColor
import io.github.ztrahmet.atacampussafety.ui.components.getNotificationIcon

/**
 * Renders a placeholder view when there are no notifications to display.
 */
@Composable
fun EmptyStateUI() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.NotificationsOff,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No notifications found.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )
    }
}

/**
 * A custom Filter Chip that automatically determines its Color and Icon
 * based on the 'label' (NotificationType).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterChipUI(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    // Try to find the NotificationType
    val typeEnum = NotificationType.entries.find { it.name == label }

    // Determine Background Color
    val chipColor = if (typeEnum != null) {
        getNotificationColor(typeEnum)
    } else {
        MaterialTheme.colorScheme.primary
    }

    // Determine Text/Icon Color
    val selectedContentColor = if (typeEnum != null) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    // Determine Icon
    val iconVector = if (typeEnum != null) {
        getNotificationIcon(typeEnum)
    } else if (selected) {
        Icons.Default.Check
    } else {
        null
    }

    // Define Colors
    val colors = FilterChipDefaults.filterChipColors(
        containerColor = Color.Transparent,
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,

        // Unselected icon takes the brand color
        iconColor = chipColor,

        selectedContainerColor = chipColor,
        // Selected Text/Icon uses our dynamic content color
        selectedLabelColor = selectedContentColor,
        selectedLeadingIconColor = selectedContentColor
    )

    val border = FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = selected,
        borderColor = if (selected) Color.Transparent else MaterialTheme.colorScheme.outline.copy(
            alpha = 0.3f
        )
    )

    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label.replace("_", " "),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        },
        leadingIcon = if (iconVector != null) {
            {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else null,
        colors = colors,
        border = border,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.height(32.dp)
    )
}