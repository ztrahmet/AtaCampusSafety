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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth, // Provided by AppModule
    private val firestoreRepository: FirestoreRepository // Provided by RepositoryModule
) : ViewModel() {

    // Login State
    private val _loginState = MutableStateFlow<Resource<Boolean>?>(null)
    val loginState: StateFlow<Resource<Boolean>?> = _loginState.asStateFlow()

    // Register State
    private val _registerState = MutableStateFlow<Resource<Boolean>?>(null)
    val registerState: StateFlow<Resource<Boolean>?> = _registerState.asStateFlow()

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _loginState.value = Resource.Error("Please fill all fields")
            return
        }

        viewModelScope.launch {
            _loginState.value = Resource.Loading()
            try {
                // Firebase Auth Login
                auth.signInWithEmailAndPassword(email, pass).await()
                _loginState.value = Resource.Success(true)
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
                // 1. Create User in Firebase Auth (Authentication System)
                val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
                val uid = authResult.user?.uid ?: throw Exception("User creation failed")

                // 2. Create User Profile in Firestore (Our Database)
                val newUser = User(
                    uid = uid,
                    name = name,
                    email = email,
                    department = department
                    // Role is default 'USER' as defined in User.kt
                )

                // Call the repository to save user details
                val saveResult = firestoreRepository.saveUser(newUser)

                if (saveResult is Resource.Success) {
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
}