package com.ppk.easytopup.feature.auth.presentation.screens.register

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ppk.easytopup.feature.auth.R
import com.ppk.easytopup.feature.auth.domain.model.CredentialsValidator
import com.ppk.easytopup.feature.auth.domain.model.PasswordValidation
import com.ppk.easytopup.feature.auth.presentation.components.AuthErrorDialog
import com.ppk.easytopup.feature.auth.presentation.components.AuthFullscreenLoading
import com.ppk.easytopup.feature.auth.presentation.components.AuthLanguagePicker
import com.ppk.easytopup.feature.auth.presentation.components.AuthPrimaryButton
import com.ppk.easytopup.feature.auth.presentation.components.AuthScaffold
import com.ppk.easytopup.feature.auth.presentation.components.AuthSwitchPrompt
import com.ppk.easytopup.feature.auth.presentation.components.PasswordField
import com.ppk.easytopup.feature.auth.presentation.components.PhoneField
import com.ppk.easytopup.feature.auth.presentation.components.UsernameField
import com.ppk.easytopup.feature.auth.presentation.components.messageRes
import com.ppk.easytopup.feature.auth.presentation.navigation.AuthNavCallbacks
import com.ppk.easytopup.feature.auth.presentation.navigation.AuthRoutes
import com.ppk.easytopup.feature.auth.presentation.states.RegisterUiState
import org.koin.androidx.compose.koinViewModel

fun NavGraphBuilder.registerScreen(
    modifier: Modifier,
    onNavRoute: (AuthNavCallbacks) -> Unit,
) {
    composable<AuthRoutes.Register> {
        val viewModel: RegisterViewModel = koinViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        RegisterScreen(
            state = state,
            onUsernameChange = viewModel::onUsernameChange,
            onPhoneChange = viewModel::onPhoneChange,
            onPasswordChange = viewModel::onPasswordChange,
            onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
            onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
            onToggleConfirmPasswordVisibility = viewModel::onToggleConfirmPasswordVisibility,
            onSubmit = viewModel::onSubmit,
            onDismissError = viewModel::onDismissError,
            onSignIn = { onNavRoute(AuthNavCallbacks.RegisterToLogin) },
            modifier = modifier,
        )
    }
}

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onUsernameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onDismissError: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    languagePicker: @Composable () -> Unit = { AuthLanguagePicker() },
) {
    val focusManager = LocalFocusManager.current
    Box(modifier = modifier.fillMaxSize()) {
        AuthScaffold(
            title = R.string.auth_register_title,
            subtitle = R.string.auth_register_subtitle,
            modifier = Modifier.fillMaxSize(),
            languagePicker = languagePicker,
        ) {
            UsernameField(
                value = state.username,
                onValueChange = onUsernameChange,
                errorText = state.usernameValidation.messageRes()?.takeIf { state.showValidation }
                    ?.let { stringResource(it) },
                enabled = !state.isSubmitting,
            )
            PhoneField(
                value = state.phoneNumber,
                onValueChange = onPhoneChange,
                errorText = state.phoneValidation.messageRes()?.takeIf { state.showValidation }
                    ?.let { stringResource(it) },
                enabled = !state.isSubmitting,
            )
            PasswordField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = R.string.auth_password_label,
                visible = state.isPasswordVisible,
                onToggleVisibility = onTogglePasswordVisibility,
                errorText = passwordError(state.passwordValidation, state.showValidation),
                enabled = !state.isSubmitting,
                imeAction = ImeAction.Next,
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            )
            PasswordField(
                value = state.confirmPassword,
                onValueChange = onConfirmPasswordChange,
                label = R.string.auth_confirm_password_label,
                visible = state.isConfirmPasswordVisible,
                onToggleVisibility = onToggleConfirmPasswordVisibility,
                errorText = state.confirmationValidation.messageRes()?.takeIf { state.showValidation }
                    ?.let { stringResource(it) },
                enabled = !state.isSubmitting,
                imeAction = ImeAction.Done,
                onImeAction = {
                    focusManager.clearFocus()
                    onSubmit()
                },
            )
            AuthPrimaryButton(
                text = stringResource(R.string.auth_create_account),
                onClick = {
                    focusManager.clearFocus()
                    onSubmit()
                },
                enabled = !state.isSubmitting,
            )
            AuthSwitchPrompt(
                prompt = R.string.auth_have_account,
                action = R.string.auth_sign_in_link,
                onClick = onSignIn,
                enabled = !state.isSubmitting,
            )
        }
        AuthFullscreenLoading(visible = state.isSubmitting)
        AuthErrorDialog(
            message = state.error?.let { stringResource(it.messageRes()) },
            onDismiss = onDismissError,
        )
    }
}

@Composable
private fun passwordError(validation: PasswordValidation, show: Boolean): String? {
    if (!show) return null
    return when (validation) {
        PasswordValidation.VALID -> null
        PasswordValidation.EMPTY -> stringResource(R.string.auth_error_password_empty)
        PasswordValidation.TOO_SHORT -> stringResource(
            R.string.auth_error_password_short,
            CredentialsValidator.MIN_PASSWORD_LENGTH,
        )
    }
}
