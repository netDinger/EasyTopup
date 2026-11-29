package com.ppk.easytopup.feature.auth.presentation.screens.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.auth.domain.model.PasswordValidation
import com.ppk.easytopup.feature.auth.domain.model.PhoneValidation
import com.ppk.easytopup.feature.auth.domain.usecase.SignInUseCase
import com.ppk.easytopup.feature.auth.presentation.states.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** On success the session gate swaps to the authenticated shell. Password stays in memory only. */
class LoginViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val signIn: SignInUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LoginUiState(phoneNumber = savedStateHandle[KEY_PHONE] ?: ""),
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onPhoneChange(value: String) {
        savedStateHandle[KEY_PHONE] = value
        _uiState.update { it.copy(phoneNumber = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onDismissError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isSubmitting) return
        if (state.phoneValidation != PhoneValidation.VALID ||
            state.passwordValidation != PasswordValidation.VALID
        ) {
            _uiState.update { it.copy(showValidation = true) }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, showValidation = true, error = null) }
        viewModelScope.launch {
            val result = signIn(state.phoneNumber, state.password)
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    error = (result as? DataResult.Error)?.error,
                )
            }
        }
    }

    private companion object {
        const val KEY_PHONE = "login_phone"
    }
}
