package io.github.ztrahmet.atacampussafety.ui.map

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow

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