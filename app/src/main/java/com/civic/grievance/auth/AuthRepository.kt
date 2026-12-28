package com.civic.grievance.auth

import android.util.Patterns
import com.civic.grievance.i18n.CitizenStrings
import com.civic.grievance.i18n.EnglishCitizenStrings
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await
import java.io.IOException

private const val FIRESTORE_DATABASE_ID =
    "ai-studio-civicgridsmartci-479af104-1c35-48fd-966a-e215df3c4dce"

sealed class AuthResult {
    data object Success : AuthResult()
    data class Failure(val message: String) : AuthResult()
}

class AuthRepository(
    private val firebaseAuth: () -> FirebaseAuth = {
        FirebaseAuth.getInstance()
    }
) {

    private fun getFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            FIRESTORE_DATABASE_ID
        )
    }

    fun hasPersistedSession(): Boolean {
        return try {
            firebaseAuth().currentUser != null
        } catch (_: Exception) {
            false
        }
    }

    suspend fun getPersistedUserRole(): String {
        return try {
            val user = firebaseAuth().currentUser ?: return "citizen"
            val token = user.getIdToken(true).await()
            token.claims["role"] as? String ?: "citizen"
        } catch (_: Exception) {
            "citizen"
        }
    }

    private fun isFirebaseReady(): Boolean {
        return try {
            firebaseAuth().app != null
        } catch (_: Exception) {
            false
        }
    }

    // CITIZEN LOGIN
    suspend fun signIn(
        identifier: String,
        password: String,
        strings: CitizenStrings = EnglishCitizenStrings
    ): AuthResult {

        if (!isFirebaseReady()) {
            return AuthResult.Failure(strings.authNotConfigured)
        }

        if (LoginValidator.looksLikeMobile(identifier) &&
            LoginValidator.isValidIndianMobile(identifier)
        ) {
            return AuthResult.Failure(strings.invalidCredentialsError)
        }

        val email = identifier.trim()

        return try {
            firebaseAuth()
                .signInWithEmailAndPassword(email, password)
                .await()

            AuthResult.Success

        } catch (_: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Failure(strings.invalidCredentialsError)

        } catch (_: FirebaseAuthInvalidUserException) {
            AuthResult.Failure(strings.invalidCredentialsError)

        } catch (_: IOException) {
            AuthResult.Failure(strings.networkError)

        } catch (error: Exception) {
            val message = error.message.orEmpty()

            if (
                message.contains("network", true) ||
                message.contains("unable to resolve", true)
            ) {
                AuthResult.Failure(strings.networkError)
            } else if (
                message.contains("CONFIGURATION_NOT_FOUND", true) ||
                message.contains("FirebaseApp", true) ||
                message.contains("API key", true)
            ) {
                AuthResult.Failure(strings.authNotConfigured)
            } else {
                AuthResult.Failure(strings.invalidCredentialsError)
            }
        }
    }

    // CITIZEN REGISTRATION
    suspend fun signUp(
        fullName: String,
        email: String,
        password: String,
        strings: CitizenStrings = EnglishCitizenStrings
    ): AuthResult {

        return try {
            val result = firebaseAuth()
                .createUserWithEmailAndPassword(
                    email.trim(),
                    password
                )
                .await()

            val profile = UserProfileChangeRequest.Builder()
                .setDisplayName(fullName.trim())
                .build()

            result.user?.updateProfile(profile)?.await()

            AuthResult.Success

        } catch (error: Exception) {
            when {
                error.message?.contains("already in use", true) == true ->
                    AuthResult.Failure(strings.emailAlreadyRegistered)

                error.message?.contains("network", true) == true ->
                    AuthResult.Failure(strings.networkError)

                else ->
                    AuthResult.Failure(
                        error.localizedMessage ?: strings.accountCreationFailed
                    )
            }
        }
    }

    // FORGOT PASSWORD
    suspend fun sendPasswordReset(
        email: String,
        strings: CitizenStrings = EnglishCitizenStrings
    ): AuthResult {

        if (!isFirebaseReady()) {
            return AuthResult.Failure(strings.authNotConfigured)
        }

        val cleaned = email.trim()

        if (cleaned.isEmpty()) {
            return AuthResult.Failure(strings.enterEmailError)
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(cleaned).matches()) {
            return AuthResult.Failure(strings.validEmailError)
        }

        return try {
            firebaseAuth()
                .sendPasswordResetEmail(cleaned)
                .await()

            AuthResult.Success

        } catch (_: FirebaseAuthInvalidUserException) {
            AuthResult.Success

        } catch (_: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Failure(strings.validEmailError)

        } catch (_: IOException) {
            AuthResult.Failure(strings.networkError)

        } catch (_: Exception) {
            AuthResult.Failure(strings.resetEmailSendFailed)
        }
    }

    // ADMIN LOGIN
    suspend fun signInAdmin(
        email: String,
        password: String
    ): AuthResult {

        val auth = firebaseAuth()

        return try {
            val result = auth.signInWithEmailAndPassword(
                email.trim(),
                password
            ).await()

            val user = result.user
                ?: return AuthResult.Failure(
                    "Admin login failed."
                )

            // Refresh token to get the latest admin approval role.
            val tokenResult = user.getIdToken(true).await()

            val role = tokenResult.claims["role"] as? String

            if (role == "admin" || role == "super_admin") {
                AuthResult.Success
            } else {
                auth.signOut()

                AuthResult.Failure(
                    "Access denied. Your admin account is not approved yet."
                )
            }

        } catch (error: Exception) {
            auth.signOut()

            AuthResult.Failure(
                error.localizedMessage ?: "Admin login failed."
            )
        }
    }

    // ADMIN REGISTRATION REQUEST
    suspend fun registerAdminRequest(
        fullName: String,
        email: String,
        password: String
    ): AuthResult {

        var adminAccountCreated = false
        var authInstance: FirebaseAuth? = null

        return try {
            val auth = firebaseAuth()
            authInstance = auth

            val result = auth.createUserWithEmailAndPassword(
                email.trim(),
                password
            ).await()

            val user = result.user
                ?: return AuthResult.Failure("Account creation failed.")

            adminAccountCreated = true

            val request = hashMapOf(
                "uid" to user.uid,
                "fullName" to fullName.trim(),
                "email" to email.trim(),
                "status" to "Pending",
                "requestedAt" to FieldValue.serverTimestamp()
            )

            getFirestore()
                .collection("adminRegistrationRequests")
                .document(user.uid)
                .set(request)
                .await()

            auth.signOut()
            AuthResult.Success

        } catch (error: Exception) {
            if (adminAccountCreated) {
                authInstance?.signOut()
            }

            AuthResult.Failure(
                error.localizedMessage ?: "Admin registration failed."
            )
        }
    }
}

