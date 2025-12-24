package io.github.ztrahmet.atacampussafety.ui.auth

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
import io.github.ztrahmet.atacampussafety.data.model.User
import io.github.ztrahmet.atacampussafety.data.repository.FirestoreRepository
import io.github.ztrahmet.atacampussafety.utils.Resource
import io.github.ztrahmet.atacampussafety.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import com.google.firebase.auth.FirebaseAuthInvalidUserException

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestoreRepository: FirestoreRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _loginState = MutableStateFlow<Resource<Boolean>?>(null)
    val loginState: StateFlow<Resource<Boolean>?> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<Resource<Boolean>?>(null)
    val registerState: StateFlow<Resource<Boolean>?> = _registerState.asStateFlow()

    private val _resetPasswordState = MutableStateFlow<Resource<Boolean>>(Resource.Success(false))
    val resetPasswordState = _resetPasswordState.asStateFlow()

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _loginState.value = Resource.Error("Please fill all fields")
            return
        }

        viewModelScope.launch {
            _loginState.value = Resource.Loading()
            try {
                // Authenticate with Firebase
                auth.signInWithEmailAndPassword(email, pass).await()

                // Fetch User Profile from Firestore
                val uid = auth.currentUser?.uid!!
                when (val result = firestoreRepository.getUser(uid)) {
                    is Resource.Success -> {
                        // Save to Session Manager (RAM)
                        result.data?.let { sessionManager.setUser(it) }
                        _loginState.value = Resource.Success(true)
                    }

                    is Resource.Error -> {
                        _loginState.value =
                            Resource.Error("Login success but failed to load profile.")
                    }

                    else -> {}
                }
            } catch (e: Exception) {
                _loginState.value = Resource.Error(e.localizedMessage ?: "Login failed")
            }
        }
    }

    fun register(name: String, email: String, pass: String, department: String) {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            _registerState.value = Resource.Error("Please fill all fields")
            return
        }

        viewModelScope.launch {
            _registerState.value = Resource.Loading()
            try {
                val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
                val uid = authResult.user?.uid ?: throw Exception("User creation failed")

                val newUser = User(uid = uid, name = name, email = email, department = department)

                val saveResult = firestoreRepository.saveUser(newUser)

                if (saveResult is Resource.Success) {
                    // Update Session immediately after register
                    sessionManager.setUser(newUser)
                    _registerState.value = Resource.Success(true)
                } else {
                    _registerState.value =
                        Resource.Error(saveResult.message ?: "Failed to save profile")
                }
            } catch (e: Exception) {
                _registerState.value = Resource.Error(e.localizedMessage ?: "Registration failed")
            }
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _resetPasswordState.value = Resource.Error("Please enter your email address.")
            return
        }

        viewModelScope.launch {
            _resetPasswordState.value = Resource.Loading()
            try {
                auth.sendPasswordResetEmail(email).await()
                _resetPasswordState.value = Resource.Success(true)
            } catch (e: Exception) {
                _resetPasswordState.value = Resource.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }
    fun clearResetState() {
        _resetPasswordState.value = Resource.Success(false)
    }
}