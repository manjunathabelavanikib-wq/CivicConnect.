package com.civic.grievance

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.civic.grievance.auth.AuthRepository
import com.civic.grievance.auth.AuthResult
import com.civic.grievance.ui.theme.Cyan
import com.civic.grievance.ui.theme.Navy
import kotlinx.coroutines.launch

@Composable
fun AdminRegistrationScreen(
    onBack: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }

    val repository = remember { AuthRepository() }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "CIVICCONNECT",
            color = Cyan,
            fontSize = 27.sp
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "ADMIN REGISTRATION",
            color = Color.White,
            fontSize = 22.sp
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name") },
            singleLine = true,
            enabled = !isLoading
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            singleLine = true,
            enabled = !isLoading
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            enabled = !isLoading
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            enabled = !isLoading
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                message = when {
                    fullName.isBlank() ->
                        "Please enter your full name."

                    !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                        "Please enter a valid email address."

                    password.length < 6 ->
                        "Password must contain at least 6 characters."

                    password != confirmPassword ->
                        "Passwords do not match."

                    else -> ""
                }

                if (message.isEmpty()) {
                    scope.launch {
                        isLoading = true

                        try {
                            when (
                                val result = repository.registerAdminRequest(
                                    fullName,
                                    email,
                                    password
                                )
                            ) {
                                AuthResult.Success -> {
                                    isSuccess = true
                                    message = "Registration submitted. Please wait for admin approval."
                                }

                                is AuthResult.Failure -> {
                                    message = result.message
                                }
                            }
                        } catch (error: Exception) {
                            message = error.localizedMessage
                                ?: "Registration failed."
                        } finally {
                            isLoading = false
                        }
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White
                )
            } else {
                Text("SUBMIT REGISTRATION")
            }
        }

        if (message.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = message,
                color = if (isSuccess) Cyan else Color(0xFFFF8A80)
            )
        }

        Spacer(Modifier.height(12.dp))

        TextButton(
            onClick = onBack,
            enabled = !isLoading
        ) {
            Text("Back to Login", color = Cyan)
        }
    }
}
