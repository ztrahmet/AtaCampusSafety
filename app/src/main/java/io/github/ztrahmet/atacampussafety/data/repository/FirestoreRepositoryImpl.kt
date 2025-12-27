package io.github.ztrahmet.atacampussafety.data.repository

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import android.net.Uri
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import io.github.ztrahmet.atacampussafety.data.model.Notification
import io.github.ztrahmet.atacampussafety.data.model.NotificationStatus
import io.github.ztrahmet.atacampussafety.data.model.User
import io.github.ztrahmet.atacampussafety.utils.Constants
import io.github.ztrahmet.atacampussafety.utils.Resource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

class FirestoreRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) : FirestoreRepository {

    override suspend fun saveUser(user: User): Resource<Boolean> {
        return try {
            firestore.collection(Constants.COLLECTION_USERS)
                .document(user.uid)
                .set(user)
                .await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to save user")
        }
    }

    override suspend fun getUser(uid: String): Resource<User> {
        return try {
            val document = firestore.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .await()
            val user = document.toObject(User::class.java)
            if (user != null) Resource.Success(user) else Resource.Error("User not found")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to fetch user")
        }
    }

    override suspend fun updateUserPreferences(
        userId: String,
        notifyEmergency: Boolean
    ): Resource<Boolean> {
        return try {
            firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .update("notifyEmergency", notifyEmergency)
                .await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to update settings")
        }
    }

    override suspend fun addNotification(notification: Notification): Resource<Boolean> {
        return try {
            val docRef = firestore.collection(Constants.COLLECTION_NOTIFICATIONS).document()

            val finalNotification = notification.copy(
                id = docRef.id,
                followers = listOf(notification.userId)
            )

            docRef.set(finalNotification).await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to send notification")
        }
    }

    override suspend fun uploadImage(imageUri: Uri): Resource<String> {
        return try {
            val filename = UUID.randomUUID().toString()
            val ref = storage.reference.child("incident_images/$filename.jpg")
            ref.putFile(imageUri).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Resource.Success(downloadUrl)
        } catch (e: Exception) {
            Resource.Error("Image upload failed: ${e.localizedMessage}")
        }
    }

    override suspend fun getNotification(notificationId: String): Resource<Notification> {
        return try {
            val snapshot = firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
                .document(notificationId).get().await()
            val notification = snapshot.toObject(Notification::class.java)
            if (notification != null) {
                Resource.Success(notification)
            } else {
                Resource.Error("Notification not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Error fetching details")
        }
    }

    override fun getNotifications(): Flow<Resource<List<Notification>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Detect Logout
                    if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        close()
                    } else {
                        trySend(Resource.Error("Error"))
                        close(error)
                    }
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(Resource.Success(snapshot.toObjects(Notification::class.java)))
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun toggleFollowNotification(
        notificationId: String,
        userId: String,
        isFollowing: Boolean
    ): Resource<Boolean> {
        return try {
            val docRef =
                firestore.collection(Constants.COLLECTION_NOTIFICATIONS).document(notificationId)

            if (isFollowing) {
                docRef.update("followers", FieldValue.arrayUnion(userId)).await()
            } else {
                docRef.update("followers", FieldValue.arrayRemove(userId)).await()
            }
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to update follow status")
        }
    }

    override fun getFollowedNotifications(userId: String): Flow<Resource<List<Notification>>> =
        callbackFlow {
            trySend(Resource.Loading())

            val listener = firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
                .whereArrayContains("followers", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        // Detect Logout
                        if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                            close()
                        } else {
                            trySend(Resource.Error(error.localizedMessage ?: "Error"))
                            close(error)
                        }
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val notifications = snapshot.toObjects(Notification::class.java)
                            .sortedByDescending { it.timestamp }

                        trySend(Resource.Success(notifications))
                    }
                }
            awaitClose { listener.remove() }
        }

    override suspend fun updateNotificationStatus(
        notificationId: String,
        newStatus: NotificationStatus
    ): Resource<Boolean> {
        return try {
            firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
                .document(notificationId).update("status", newStatus).await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error("Update failed: ${e.localizedMessage}")
        }
    }

    override suspend fun deleteNotification(notificationId: String): Resource<Boolean> {
        return try {
            firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
                .document(notificationId).delete().await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error("Delete failed: ${e.localizedMessage}")
        }
    }
}