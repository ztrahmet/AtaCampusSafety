package io.github.ztrahmet.atacampussafety.ui.map

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.CameraUpdateFactory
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
    IN_REVIEW("In Review"), // IN_REVIEW only
    RESOLVED("Resolved")    // RESOLVED only
}

@Composable
fun MapScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: MapViewModel = hiltViewModel(),
    focusNotificationId: String? = null
) {
    val state by viewModel.mapState.collectAsState()

    val context = LocalContext.current

    // Silent location permission check
    val hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Selection State
    var selectedNotification by remember { mutableStateOf<Notification?>(null) }

    // Filter State
    var currentFilter by remember { mutableStateOf(MapFilter.ACTIVE) }

    // If focusId, only one focused pin and filters off
    var isSingleViewMode by remember(focusNotificationId) {
        mutableStateOf(focusNotificationId != null)
    }

    // Initial Camera Position
    val campusPosition = LatLng(39.899453, 41.244151)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(campusPosition, 15f)
    }

    // Filters
    val displayedNotifications =
        remember(state, currentFilter, isSingleViewMode, focusNotificationId) {
            if (state is Resource.Success) {
                val allNotifications = state.data ?: emptyList()

                if (isSingleViewMode && focusNotificationId != null) {
                    // Single View
                    allNotifications.filter { it.id == focusNotificationId }
                } else {
                    // Standard Filter
                    allNotifications.filter { note ->
                        when (currentFilter) {
                            MapFilter.ACTIVE -> note.status == NotificationStatus.OPEN || note.status == NotificationStatus.IN_REVIEW
                            MapFilter.OPEN -> note.status == NotificationStatus.OPEN
                            MapFilter.IN_REVIEW -> note.status == NotificationStatus.IN_REVIEW
                            MapFilter.RESOLVED -> note.status == NotificationStatus.RESOLVED
                        }
                    }
                }

            } else emptyList()
        }

    // Position into the given coordinates
    LaunchedEffect(state, focusNotificationId) {
        if (state is Resource.Success && focusNotificationId != null) {
            val target = state.data?.find { it.id == focusNotificationId }
            if (target != null && target.latitude != null && target.longitude != null) {
                cameraPositionState.move(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(target.latitude, target.longitude),
                        18f
                    )
                )
            }
        }
    }

    val colorScheme = MaterialTheme.colorScheme

    // Generate the style dynamically
    val mapProperties = remember(colorScheme) {
        val jsonStyle = generateMaterialMapStyle(colorScheme)
        MapProperties(
            isMyLocationEnabled = hasLocationPermission,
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
                            state = rememberMarkerState(position = position),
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
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(MapFilter.entries) { filter ->
                // If in Single View Mode, nothing is selected.
                val isSelected = !isSingleViewMode && currentFilter == filter

                ElevatedFilterChip(
                    selected = isSelected,
                    onClick = {
                        // Exit Single View Mode immediately
                        isSingleViewMode = false
                        currentFilter = filter
                    },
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
        if (selectedNotification != null) {
            MapNotificationDialog(
                notification = selectedNotification!!,
                onDismiss = { selectedNotification = null },
                onDetailClick = {
                    onNavigateToDetail(selectedNotification!!.id)
                    selectedNotification = null
                }
            )
        }
    }
}

@Composable
fun MapPin(notification: Notification) {
    val color = getNotificationColor(notification.type)
    //val icon = getNotificationIcon(notification.type)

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