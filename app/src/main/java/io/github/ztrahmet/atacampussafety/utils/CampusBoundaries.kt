package io.github.ztrahmet.atacampussafety.utils

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

object CampusBoundaries {
    private const val MIN_LAT = 39.8900
    private const val MAX_LAT = 39.9100
    private const val MIN_LNG = 41.2200
    private const val MAX_LNG = 41.2600
    
    fun isInsideCampus(lat: Double, lng: Double): Boolean {
        return lat in MIN_LAT..MAX_LAT && lng in MIN_LNG..MAX_LNG
    }
}