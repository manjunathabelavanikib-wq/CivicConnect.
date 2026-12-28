package com.civic.grievance.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.civic.grievance.i18n.CitizenStrings
import com.civic.grievance.i18n.EnglishCitizenStrings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val identifier: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val identifierError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
)

class LoginViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _loginSucceeded = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loginSucceeded: SharedFlow<Unit> = _loginSucceeded.asSharedFlow()

    fun onIdentifierChanged(value: String) {
        _uiState.update {
            it.copy(
                identifier = value,
                identifierError = null,
                generalError = null
            )
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                generalError = null
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun login(strings: CitizenStrings = EnglishCitizenStrings) {
        val current = _uiState.value
        if (current.isLoading) {
            return
        }

        val errors = LoginValidator.validate(current.identifier, current.password, strings)
        if (!LoginValidator.isValid(errors)) {
            _uiState.update {
                it.copy(
                    identifierError = errors.identifierError,
                    passwordError = errors.passwordError,
                    generalError = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }

            when (val result = authRepository.signIn(current.identifier.trim(), current.password, strings)) {
                AuthResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _loginSucceeded.emit(Unit)
                }
                is AuthResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = result.message
                        )
                    }
                }
            }
        }
    }
}
