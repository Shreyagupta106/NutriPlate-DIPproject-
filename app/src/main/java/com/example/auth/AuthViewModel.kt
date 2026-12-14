package com.example.auth

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.database.firestore.FirestoreRepository
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Authenticated(val user: FirebaseUser) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    companion object {
        private const val TAG = "AuthViewModel"
    }

    private val auth = FirebaseAuth.getInstance()
    private val firestoreRepository = FirestoreRepository.create(application, auth)

    val currentUserFlow: Flow<FirebaseUser?> = auth.authStateFlow()

    private val _uiState = MutableStateFlow<AuthUiState>(
        if (auth.currentUser != null) AuthUiState.Authenticated(auth.currentUser!!) else AuthUiState.Idle
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val webClientId = context.getString(R.string.default_web_client_id)
                val credentialManager = CredentialManager.create(context)

                val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(signInWithGoogleOption)
                    .build()

                val result = credentialManager.getCredential(context = context, request = request)
                val credential = result.credential

                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val idToken = googleIdTokenCredential.idToken
                    val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                    val authResult = auth.signInWithCredential(firebaseCredential).await()

                    val firebaseUser = authResult.user
                    if (firebaseUser != null) {
                        try {
                            firestoreRepository.syncOrCreateUserProfile(firebaseUser)
                        } catch (e: Exception) {
                            Log.w(TAG, "Non-fatal error syncing profile to Firestore", e)
                        }
                        _uiState.value = AuthUiState.Authenticated(firebaseUser)
                        Log.i(TAG, "Google Sign-In successful for UID: ${firebaseUser.uid}")
                    } else {
                        _uiState.value = AuthUiState.Error("Sign in failed: No user returned")
                    }
                } else {
                    _uiState.value = AuthUiState.Error("Unexpected credential type received")
                }
            } catch (e: GetCredentialCancellationException) {
                // User dismissed or cancelled the Google Sign-In bottom sheet - normal flow, reset loading state
                Log.w(TAG, "Google Sign-In was cancelled by user: ${e.message}")
                _uiState.value = if (auth.currentUser != null) {
                    AuthUiState.Authenticated(auth.currentUser!!)
                } else {
                    AuthUiState.Idle
                }
            } catch (e: GetCredentialException) {
                Log.e(TAG, "Google Sign-In credential error: ${e.message}", e)
                _uiState.value = AuthUiState.Error("Google Sign-In error: ${e.message}")
            } catch (e: Exception) {
                Log.e(TAG, "Google Sign-In failed", e)
                _uiState.value = AuthUiState.Error(e.localizedMessage ?: "Authentication failed")
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            auth.signOut()
            _uiState.value = AuthUiState.Idle
            Log.i(TAG, "User signed out successfully")
        }
    }

    fun clearError() {
        _uiState.value = if (auth.currentUser != null) {
            AuthUiState.Authenticated(auth.currentUser!!)
        } else {
            AuthUiState.Idle
        }
    }
}
