package com.civic.grievance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.civic.grievance.auth.AuthRepository
import com.civic.grievance.auth.AuthResult
import com.civic.grievance.ui.theme.Cyan
import com.civic.grievance.ui.theme.Navy
import kotlinx.coroutines.launch

@Composable
fun AdminLoginScreen(
    onLoginSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val repository = remember { AuthRepository() }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "CIVICCONNECT",
            color = Cyan,
            fontSize = 28.sp
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "ADMIN LOGIN",
            color = Color.White,
            fontSize = 23.sp
        )

        Spacer(Modifier.height(28.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                message = ""
            },
            label = { Text("Email Address") },
            singleLine = true,
            enabled = !isLoading
        )

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                message = ""
            },
            label = { Text("Password") },
            singleLine = true,
            enabled = !isLoading,
            visualTransformation = if (passwordVisible)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(
                    onClick = { passwordVisible = !passwordVisible }
                ) {
                    Text(
                        if (passwordVisible) "Hide" else "Show",
                        color = Cyan
                    )
                }
            }
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                when {
                    email.isBlank() ->
                        message = "Please enter your email."

                    password.isBlank() ->
                        message = "Please enter your password."

                    else -> {
                        scope.launch {
                            isLoading = true
                            message = ""

                            try {
                                when (
                                    val result = repository.signInAdmin(
                                        email,
                                        password
                                    )
                                ) {
                                    AuthResult.Success -> onLoginSuccess()

                                    is AuthResult.Failure ->
                                        message = result.message
                                }
                            } finally {
                                isLoading = false
                            }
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
                Text("ADMIN LOGIN")
            }
        }

        if (message.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = message,
                color = Color(0xFFFF8A80)
            )
        }

        Spacer(Modifier.height(12.dp))

        TextButton(onClick = onBack) {
            Text("Back to Main Login", color = Cyan)
        }
    }
}
