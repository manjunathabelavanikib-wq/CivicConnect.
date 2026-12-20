package com.civic.grievance

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import com.civic.grievance.auth.AuthRepository
import com.civic.grievance.auth.AuthResult
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.civic.grievance.ui.theme.Cyan
import com.civic.grievance.ui.theme.Navy
import com.civic.grievance.ui.theme.Teal

@Composable
fun SignUpScreen(
    onAccountCreated: () -> Unit,
    onLoginClick: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(12.dp))

        Text(
            text = "CIVICCONNECT",
            color = Cyan,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Create Account",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Join your city. Make your voice count.",
            color = Color.LightGray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(24.dp))

        SignUpField(
            value = fullName,
            onValueChange = {
                fullName = it
                errorMessage = ""
            },
            label = "Full Name"
        )

        Spacer(Modifier.height(12.dp))

        SignUpField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
            },
            label = "Email Address",
            keyboardType = KeyboardType.Email
        )

        Spacer(Modifier.height(12.dp))

        SignUpField(
            value = mobileNumber,
            onValueChange = {
                mobileNumber = it.filter { character -> character.isDigit() || character == '+' }
                errorMessage = ""
            },
            label = "Mobile Number",
            keyboardType = KeyboardType.Phone
        )

        Spacer(Modifier.height(12.dp))

        SignUpField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            label = "Password",
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePassword = { passwordVisible = !passwordVisible }
        )

        Spacer(Modifier.height(12.dp))

        SignUpField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                errorMessage = ""
            },
            label = "Confirm Password",
            isPassword = true,
            passwordVisible = confirmPasswordVisible,
            onTogglePassword = { confirmPasswordVisible = !confirmPasswordVisible }
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = acceptedTerms,
                onCheckedChange = {
                    acceptedTerms = it
                    errorMessage = ""
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = Cyan,
                    uncheckedColor = Color.LightGray,
                    checkmarkColor = Navy
                )
            )
            Text(
                text = "I accept the Terms and Conditions",
                color = Color.White,
                fontSize = 13.sp
            )
        }

        if (errorMessage.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = errorMessage,
                color = Color(0xFFFF8A80),
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = {
                val validationError = validateSignUp(
                    fullName = fullName,
                    email = email,
                    mobileNumber = mobileNumber,
                    password = password,
                    confirmPassword = confirmPassword,
                    acceptedTerms = acceptedTerms
                )
                if (validationError != null) {
                    errorMessage = validationError
                } else {
                    scope.launch {
                        isLoading = true

                        when (
                            val result = AuthRepository().signUp(
                                fullName = fullName,
                                email = email,
                                password = password
                            )
                        ) {
                            AuthResult.Success -> {
                                isLoading = false
                                onAccountCreated()
                            }

                            is AuthResult.Failure -> {
                                isLoading = false
                                errorMessage = result.message
                            }
                        }
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cyan,
                contentColor = Navy
            )
        ) {
            Text(
                text = if (isLoading) "CREATING ACCOUNT..." else "CREATE ACCOUNT",
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Already have an account?",
                color = Color.LightGray,
                fontSize = 13.sp
            )
            TextButton(onClick = onLoginClick) {
                Text(
                    text = "Login",
                    color = Teal,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SignUpField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: () -> Unit = {}
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        trailingIcon = if (isPassword) {
            {
                TextButton(onClick = onTogglePassword) {
                    Text(
                        text = if (passwordVisible) "Hide" else "Show",
                        color = Cyan,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            null
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLabelColor = Cyan,
            unfocusedLabelColor = Color.LightGray,
            focusedBorderColor = Cyan,
            unfocusedBorderColor = Color.LightGray,
            cursorColor = Cyan
        )
    )
}

private fun validateSignUp(
    fullName: String,
    email: String,
    mobileNumber: String,
    password: String,
    confirmPassword: String,
    acceptedTerms: Boolean
): String? {
    val digitsOnly = mobileNumber.filter { it.isDigit() }

    return when {
        fullName.isBlank() -> "Please enter your full name."
        email.isBlank() -> "Please enter your email address."
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
            "Please enter a valid email address."
        mobileNumber.isBlank() -> "Please enter your mobile number."
        digitsOnly.length < 10 -> "Please enter a valid mobile number."
        password.isBlank() -> "Please create a password."
        password.length < 6 -> "Password must be at least 6 characters."
        confirmPassword.isBlank() -> "Please confirm your password."
        password != confirmPassword -> "Passwords do not match."
        !acceptedTerms -> "Please accept the Terms and Conditions."
        else -> null
    }
}
