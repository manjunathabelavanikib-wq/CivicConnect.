package com.civic.grievance.auth

import android.util.Patterns
import com.civic.grievance.i18n.CitizenStrings
import com.civic.grievance.i18n.EnglishCitizenStrings

data class LoginFieldErrors(
    val identifierError: String? = null,
    val passwordError: String? = null
)

object LoginValidator {

    fun validate(
        identifierRaw: String,
        passwordRaw: String,
        strings: CitizenStrings = EnglishCitizenStrings
    ): LoginFieldErrors {
        val identifier = identifierRaw.trim()
        val password = passwordRaw

        if (identifier.isEmpty() && password.isEmpty()) {
            return LoginFieldErrors(
                identifierError = strings.enterEmailAndPasswordError,
                passwordError = strings.enterEmailAndPasswordError
            )
        }

        if (identifier.isEmpty()) {
            return LoginFieldErrors(
                identifierError = strings.enterEmailOrMobileError
            )
        }

        if (password.isEmpty()) {
            return LoginFieldErrors(
                passwordError = strings.enterPasswordError
            )
        }

        return when {
            looksLikeEmail(identifier) && !isValidEmail(identifier) ->
                LoginFieldErrors(identifierError = strings.validEmailError)
            looksLikeMobile(identifier) && !isValidIndianMobile(identifier) ->
                LoginFieldErrors(identifierError = strings.validMobileError)
            !looksLikeEmail(identifier) && !looksLikeMobile(identifier) ->
                LoginFieldErrors(identifierError = strings.validEmailError)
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
