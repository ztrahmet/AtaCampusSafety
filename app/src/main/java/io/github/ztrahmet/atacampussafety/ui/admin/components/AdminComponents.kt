package io.github.ztrahmet.atacampussafety.ui.admin.components

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyGreen
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyOrange
import io.github.ztrahmet.atacampussafety.ui.theme.SafetyRed

/**
 * Displays a row of 3 status cards (OPEN, IN_REVIEW, RESOLVED).
 */
@Composable
fun DashboardStatsRow(
    counts: Map<NotificationStatus, Int>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            title = "OPEN",
            count = counts[NotificationStatus.OPEN] ?: 0,
            color = SafetyRed,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "IN REVIEW",
            count = counts[NotificationStatus.IN_REVIEW] ?: 0,
            color = SafetyOrange,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "RESOLVED",
            count = counts[NotificationStatus.RESOLVED] ?: 0,
            color = SafetyGreen,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(
    title: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = color.copy(alpha = 0.8f)
            )
        }
    }
}