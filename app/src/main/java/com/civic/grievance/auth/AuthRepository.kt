package com.civic.grievance.auth

import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.tasks.await
import android.util.Patterns
import java.io.IOException

sealed class AuthResult {
    data object Success : AuthResult()
    data class Failure(val message: String) : AuthResult()
}

class AuthRepository(
    private val firebaseAuth: () -> FirebaseAuth = {
        FirebaseAuth.getInstance()
    }
) {

    fun hasPersistedSession(): Boolean {
        return try {
            firebaseAuth().currentUser != null
        } catch (_: Exception) {
            false
        }
    }

    suspend fun signIn(identifier: String, password: String): AuthResult {
        if (!isFirebaseReady()) {
            return AuthResult.Failure(
                "Authentication is not configured yet. Add google-services.json to connect Firebase."
            )
        }

        if (LoginValidator.looksLikeMobile(identifier) &&
            LoginValidator.isValidIndianMobile(identifier)
        ) {
            return AuthResult.Failure(
                "Invalid email/mobile number or password."
            )
        }

        val email = identifier.trim()

        return try {
            firebaseAuth()
                .signInWithEmailAndPassword(email, password)
                .await()
            AuthResult.Success
        } catch (_: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Failure("Invalid email/mobile number or password.")
        } catch (_: FirebaseAuthInvalidUserException) {
            AuthResult.Failure("Invalid email/mobile number or password.")
        } catch (_: IOException) {
            AuthResult.Failure("Network error. Please check your connection and try again.")
        } catch (error: Exception) {
            val message = error.message.orEmpty()
            if (message.contains("network", ignoreCase = true) ||
                message.contains("unable to resolve", ignoreCase = true)
            ) {
                AuthResult.Failure("Network error. Please check your connection and try again.")
            } else if (message.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ||
                message.contains("FirebaseApp", ignoreCase = true) ||
                message.contains("API key", ignoreCase = true)
            ) {
                AuthResult.Failure(
                    "Authentication is not configured yet. Add google-services.json to connect Firebase."
                )
            } else {
                AuthResult.Failure("Invalid email/mobile number or password.")
            }
        }
    }

    private fun isFirebaseReady(): Boolean {
        return try {
            firebaseAuth().app != null
        } catch (_: Exception) {
            false
        }
    }
    suspend fun signUp(
        fullName: String,
        email: String,
        password: String
    ): AuthResult {
        return try {
            val result = firebaseAuth()
                .createUserWithEmailAndPassword(email.trim(), password)
                .await()

            val profile = UserProfileChangeRequest.Builder()
                .setDisplayName(fullName.trim())
                .build()

            result.user?.updateProfile(profile)?.await()

            AuthResult.Success

        } catch (error: Exception) {
            when {
                error.message?.contains("already in use", true) == true ->
                    AuthResult.Failure("This email is already registered.")

                error.message?.contains("network", true) == true ->
                    AuthResult.Failure("Network error. Please try again.")

                else ->
                    AuthResult.Failure(
                        error.localizedMessage
                            ?: "Account creation failed. Please try again."
                    )
            }
        }
    }
    suspend fun sendPasswordReset(email: String): AuthResult {
        if (!isFirebaseReady()) {
            return AuthResult.Failure(
                "Authentication is not configured yet."
            )
        }

        val cleaned = email.trim()

        if (cleaned.isEmpty()) {
            return AuthResult.Failure(
                "Please enter your registered email address."
            )
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(cleaned).matches()) {
            return AuthResult.Failure(
                "Please enter a valid email address."
            )
        }

        return try {
            firebaseAuth()
                .sendPasswordResetEmail(cleaned)
                .await()

            AuthResult.Success

        } catch (_: FirebaseAuthInvalidUserException) {
            AuthResult.Success

        } catch (_: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Failure("Please enter a valid email address.")

        } catch (_: IOException) {
            AuthResult.Failure(
                "Network error. Please check your connection and try again."
            )

        } catch (_: Exception) {
            AuthResult.Failure(
                "Could not send the reset email. Please try again."
            )
        }
    }
}

