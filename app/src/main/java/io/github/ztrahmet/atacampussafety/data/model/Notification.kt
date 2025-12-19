package io.github.ztrahmet.atacampussafety.data.model

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import java.util.Date

/**
 * Data class representing a safety or issue notification in the campus.
 */
data class Notification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val type: NotificationType = NotificationType.OTHER,
    val status: NotificationStatus = NotificationStatus.OPEN,
    val timestamp: Date = Date(),
    val imageUrl: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val followers: List<String> = emptyList()
)

enum class NotificationType {
    FIRE,
    THEFT,
    HEALTH,
    NATURAL_DISASTER,
    SECURITY,
    HARASSMENT,
    LOST_AND_FOUND,
    TECHNICAL_ISSUE,
    OTHER;

    companion object {
        // If there is an "Unknown" value in the database, it returns 'OTHER'.
        fun fromString(type: String): NotificationType {
            return try {
                NotificationType.valueOf(type.uppercase()) // Convert string to uppercase. (fire -> FIRE)
            } catch (_: Exception) {
                OTHER
            }
        }
    }

}

enum class NotificationStatus {
    OPEN,
    IN_REVIEW,
    RESOLVED
}
