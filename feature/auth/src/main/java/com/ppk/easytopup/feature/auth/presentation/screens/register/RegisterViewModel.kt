package com.ppk.easytopup.feature.auth.presentation.screens.register

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.feature.auth.domain.usecase.SignUpUseCase
import com.ppk.easytopup.feature.auth.presentation.states.RegisterUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** On success the session gate swaps to the authenticated shell. Password stays in memory only. */
class RegisterViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val signUp: SignUpUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RegisterUiState(
            username = savedStateHandle[KEY_USERNAME] ?: "",
            phoneNumber = savedStateHandle[KEY_PHONE] ?: "",
        ),
    )
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        savedStateHandle[KEY_USERNAME] = value
        _uiState.update { it.copy(username = value, error = null) }
    }

    fun onPhoneChange(value: String) {
        savedStateHandle[KEY_PHONE] = value
        _uiState.update { it.copy(phoneNumber = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, error = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onToggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun onDismissError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isSubmitting) return
        if (!state.isFormValid) {
            _uiState.update { it.copy(showValidation = true) }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, showValidation = true, error = null) }
        viewModelScope.launch {
            val result = signUp(state.phoneNumber, state.password, state.username)
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    error = (result as? DataResult.Error)?.error,
                )
            }
        }
    }

    private companion object {
        const val KEY_USERNAME = "register_username"
        const val KEY_PHONE = "register_phone"
    }
}
