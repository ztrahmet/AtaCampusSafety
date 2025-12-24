package io.github.ztrahmet.atacampussafety.ui.map

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.*
import io.github.ztrahmet.atacampussafety.data.model.Notification
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.ui.components.getNotificationColor
import io.github.ztrahmet.atacampussafety.ui.components.getNotificationIcon
import io.github.ztrahmet.atacampussafety.utils.Resource

// Enum for local filter state
enum class MapFilter(val label: String) {
    ACTIVE("Active"),       // OPEN + IN_REVIEW
    OPEN("Open"),           // OPEN only
    IN_REVIEW("In Review")  // IN_REVIEW only
}

@Composable
fun MapScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val state by viewModel.mapState.collectAsState()

    // UI States
    var selectedNotification by remember { mutableStateOf<Notification?>(null) }
    var activeNotification by remember { mutableStateOf<Notification?>(null) }
    if (selectedNotification != null) {
        activeNotification = selectedNotification
    }

    var currentFilter by remember { mutableStateOf(MapFilter.ACTIVE) }

    // Initial Camera Position
    val campusPosition = LatLng(39.899453, 41.244151)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(campusPosition, 15f)
    }

    // Filters
    val displayedNotifications = remember(state, currentFilter) {
        if (state is Resource.Success) {
            state.data?.filter { note ->
                when (currentFilter) {
                    MapFilter.ACTIVE -> note.status == NotificationStatus.OPEN || note.status == NotificationStatus.IN_REVIEW
                    MapFilter.OPEN -> note.status == NotificationStatus.OPEN
                    MapFilter.IN_REVIEW -> note.status == NotificationStatus.IN_REVIEW
                }
            } ?: emptyList()
        } else emptyList()
    }

    val colorScheme = MaterialTheme.colorScheme

    // Generate the style dynamically
    val mapProperties = remember(colorScheme) {
        val jsonStyle = generateMaterialMapStyle(colorScheme)
        MapProperties(
            isMyLocationEnabled = true,
            mapStyleOptions = MapStyleOptions(jsonStyle)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // The Map
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = mapProperties,
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = true,
                mapToolbarEnabled = false
            ),
        ) {
            // Render Pins based on filtered list
            displayedNotifications.forEach { note ->
                key(note.id) {
                    if (note.latitude != null && note.longitude != null) {
                        val position = LatLng(note.latitude, note.longitude)

                        MarkerComposable(
                            state = MarkerState(position = position),
                            title = note.title,
                            onClick = {
                                selectedNotification = note
                                true
                            }
                        ) {
                            MapPin(note)
                        }
                    }
                }
            }
        }

        // Filter Row
        LazyRow(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MapFilter.entries) { filter ->
                val isSelected = currentFilter == filter
                ElevatedFilterChip(
                    selected = isSelected,
                    onClick = { currentFilter = filter },
                    label = { Text(filter.label) },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    colors = FilterChipDefaults.elevatedFilterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        // Loading Indicator
        if (state is Resource.Loading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }

        // Info Card
        AnimatedVisibility(
            visible = selectedNotification != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            activeNotification?.let { note ->
                MapInfoCard(
                    notification = note,
                    onClose = { selectedNotification = null },
                    onDetailClick = { onNavigateToDetail(note.id) }
                )
            }
        }
    }
}

@Composable
fun MapPin(notification: Notification) {
    val color = getNotificationColor(notification.type)
    val icon = getNotificationIcon(notification.type)

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier.size(40.dp)
    ) {
        // Pin
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = null,
            tint = color,
            modifier = Modifier
                .size(40.dp)
                .shadow(2.dp, shape = CircleShape)
        )
    }
}

@Composable
fun MapInfoCard(
    notification: Notification,
    onClose: () -> Unit,
    onDetailClick: () -> Unit
) {
    val color = getNotificationColor(notification.type)
    val icon = getNotificationIcon(notification.type)

    val timeAgo = try {
        DateUtils.getRelativeTimeSpanString(
            notification.timestamp.time,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        ).toString()
    } catch (e: Exception) {
        "Just now"
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(20.dp) // Slightly larger size for visibility
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = notification.type.name.replace("_", " "),
                        style = MaterialTheme.typography.labelLarge,
                        color = color,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, "Close")
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = notification.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = timeAgo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onDetailClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("View Details", fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

// Helper to convert Compose Color to Hex String
fun Color.toHex(): String {
    return String.format("#%06X", (0xFFFFFF and this.toArgb()))
}

// Material Color Google Maps
fun generateMaterialMapStyle(scheme: ColorScheme): String {
    // Map specific Map features to Dynamic Material Colors
    val landColor = scheme.surface.toHex()
    val waterColor = scheme.surfaceContainerHigh.toHex()
    val roadColor = scheme.surfaceContainer.toHex()
    val roadStroke = scheme.outlineVariant.toHex()
    val labelColor = scheme.onSurfaceVariant.toHex()
    val parkColor = scheme.secondaryContainer.toHex()

    return """
    [
      {
        "elementType": "geometry",
        "stylers": [{ "color": "$landColor" }]
      },
      {
        "elementType": "labels.text.fill",
        "stylers": [{ "color": "$labelColor" }]
      },
      {
        "elementType": "labels.text.stroke",
        "stylers": [{ "color": "$landColor" }]
      },
      {
        "featureType": "road",
        "elementType": "geometry",
        "stylers": [{ "color": "$roadColor" }]
      },
      {
        "featureType": "road",
        "elementType": "geometry.stroke",
        "stylers": [{ "color": "$roadStroke" }]
      },
      {
        "featureType": "water",
        "elementType": "geometry",
        "stylers": [{ "color": "$waterColor" }]
      },
      {
        "featureType": "water",
        "elementType": "labels.text.fill",
        "stylers": [{ "color": "$labelColor" }]
      },
      {
        "featureType": "poi.park",
        "elementType": "geometry",
        "stylers": [{ "color": "$parkColor" }]
      },
       {
        "featureType": "poi",
        "elementType": "labels.text.fill",
        "stylers": [{ "color": "$labelColor" }]
      }
    ]
    """.trimIndent()
}