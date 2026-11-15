package com.civic.grievance.auth

import android.util.Patterns

data class LoginFieldErrors(
    val identifierError: String? = null,
    val passwordError: String? = null
)

object LoginValidator {

    fun validate(identifierRaw: String, passwordRaw: String): LoginFieldErrors {
        val identifier = identifierRaw.trim()
        val password = passwordRaw

        if (identifier.isEmpty() && password.isEmpty()) {
            return LoginFieldErrors(
                identifierError = "Please enter your email/mobile number and password.",
                passwordError = "Please enter your email/mobile number and password."
            )
        }

        if (identifier.isEmpty()) {
            return LoginFieldErrors(
                identifierError = "Please enter your email or mobile number."
            )
        }

        if (password.isEmpty()) {
            return LoginFieldErrors(
                passwordError = "Please enter your password."
            )
        }

        return when {
            looksLikeEmail(identifier) && !isValidEmail(identifier) ->
                LoginFieldErrors(identifierError = "Please enter a valid email address.")
            looksLikeMobile(identifier) && !isValidIndianMobile(identifier) ->
                LoginFieldErrors(identifierError = "Please enter a valid 10-digit mobile number.")
            !looksLikeEmail(identifier) && !looksLikeMobile(identifier) ->
                LoginFieldErrors(identifierError = "Please enter a valid email address.")
            else -> LoginFieldErrors()
        }
    }

    fun isValid(errors: LoginFieldErrors): Boolean {
        return errors.identifierError == null && errors.passwordError == null
    }

    fun looksLikeEmail(identifier: String): Boolean {
        return identifier.contains("@") || identifier.any { it.isLetter() }
    }

    fun isValidEmail(identifier: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(identifier).matches()
    }

    fun looksLikeMobile(identifier: String): Boolean {
        val digits = digitsOnly(identifier)
        return digits.isNotEmpty() && identifier.none { it.isLetter() }
    }

    fun isValidIndianMobile(identifier: String): Boolean {
        val digits = normalizeIndianMobile(identifier)
        return digits.matches(Regex("^[6-9]\\d{9}$"))
    }

    fun normalizeIndianMobile(identifier: String): String {
        var digits = digitsOnly(identifier)
        if (digits.startsWith("91") && digits.length == 12) {
            digits = digits.substring(2)
        }
        return digits
    }

    private fun digitsOnly(value: String): String {
        return value.filter { it.isDigit() }
    }
}
