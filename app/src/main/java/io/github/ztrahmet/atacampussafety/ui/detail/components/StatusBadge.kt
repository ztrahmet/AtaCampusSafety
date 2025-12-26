package io.github.ztrahmet.atacampussafety.ui.detail.components

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyGreen
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyOrange
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyRed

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
        border = BorderStroke(1.dp, color)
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