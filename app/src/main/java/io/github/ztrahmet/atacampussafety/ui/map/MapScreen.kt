package io.github.ztrahmet.atacampussafety.ui.map

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.text.format.DateUtils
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

@Composable
fun MapScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val state by viewModel.mapState.collectAsState()

    // UI States
    var selectedNotification by remember { mutableStateOf<Notification?>(null) }

    // Initial Camera Position
    val campusPosition = LatLng(39.899453, 41.244151)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(campusPosition, 15f)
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

        // Loading Indicator
        if (state is Resource.Loading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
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