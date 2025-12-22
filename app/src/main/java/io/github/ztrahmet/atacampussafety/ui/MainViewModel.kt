package io.github.ztrahmet.atacampussafety.ui

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ztrahmet.atacampussafety.data.repository.FirestoreRepository
import io.github.ztrahmet.atacampussafety.utils.Resource
import io.github.ztrahmet.atacampussafety.utils.SessionManager
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val auth: FirebaseAuth,
    private val repository: FirestoreRepository
) : ViewModel() {

    val currentUser = sessionManager.currentUser

    init {
        checkCurrentLogin()
    }

    private fun checkCurrentLogin() {
        val firebaseUser = auth.currentUser

        if (firebaseUser == null) {
            // Firebase says "Logged Out" -> Clear everything
            sessionManager.clearSession()
        } else {
            // Firebase says "Logged In"

            // Background sync
            viewModelScope.launch {
                when (val result = repository.getUser(firebaseUser.uid)) {
                    is Resource.Success -> {
                        // This updates both RAM and SharedPreferences with the latest data
                        result.data?.let { sessionManager.setUser(it) }
                    }
                    else -> {
                        // Internet fails
                    }
                }
            }
        }
    }
}