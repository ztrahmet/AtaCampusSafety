package io.github.ztrahmet.atacampussafety.data.repository

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.net.Uri
import io.github.ztrahmet.atacampussafety.data.model.Notification
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.data.model.User
import io.github.ztrahmet.atacampussafety.utils.Resource
import kotlinx.coroutines.flow.Flow

interface FirestoreRepository {
    // User Operations
    suspend fun saveUser(user: User): Resource<Boolean>
    suspend fun getUser(uid: String): Resource<User>
    suspend fun updateUserPreferences(
        userId: String,
        notifyFollowed: Boolean,
        notifyEmergency: Boolean
    ): Resource<Boolean>

    // Notification Operations
    suspend fun addNotification(notification: Notification): Resource<Boolean>
    suspend fun uploadImage(imageUri: Uri): Resource<String>

    suspend fun getNotification(notificationId: String): Resource<Notification> // fetch single notification for detail view
    fun getNotifications(): Flow<Resource<List<Notification>>> // flow of real time updates
    suspend fun toggleFollowNotification(
        notificationId: String,
        userId: String,
        isFollowing: Boolean
    ): Resource<Boolean>

    fun getFollowedNotifications(userId: String): Flow<Resource<List<Notification>>>

    // Admin Operations
    suspend fun updateNotificationStatus(
        notificationId: String,
        newStatus: NotificationStatus
    ): Resource<Boolean>
    suspend fun deleteNotification(notificationId: String): Resource<Boolean>
}