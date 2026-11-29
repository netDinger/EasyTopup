package com.ppk.easytopup.feature.auth.presentation.screens.login

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ppk.easytopup.feature.auth.R
import com.ppk.easytopup.feature.auth.presentation.components.AuthErrorDialog
import com.ppk.easytopup.feature.auth.presentation.components.AuthFullscreenLoading
import com.ppk.easytopup.feature.auth.presentation.components.AuthLanguagePicker
import com.ppk.easytopup.feature.auth.presentation.components.AuthPrimaryButton
import com.ppk.easytopup.feature.auth.presentation.components.AuthScaffold
import com.ppk.easytopup.feature.auth.presentation.components.AuthSwitchPrompt
import com.ppk.easytopup.feature.auth.presentation.components.PasswordField
import com.ppk.easytopup.feature.auth.presentation.components.PhoneField
import com.ppk.easytopup.feature.auth.presentation.components.messageRes
import com.ppk.easytopup.feature.auth.presentation.navigation.AuthNavCallbacks
import com.ppk.easytopup.feature.auth.presentation.navigation.AuthRoutes
import com.ppk.easytopup.feature.auth.presentation.states.LoginUiState
import org.koin.androidx.compose.koinViewModel

fun NavGraphBuilder.loginScreen(
    modifier: Modifier,
    onNavRoute: (AuthNavCallbacks) -> Unit,
) {
    composable<AuthRoutes.Login> {
        val viewModel: LoginViewModel = koinViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        LoginScreen(
            state = state,
            onPhoneChange = viewModel::onPhoneChange,
            onPasswordChange = viewModel::onPasswordChange,
            onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
            onSubmit = viewModel::onSubmit,
            onDismissError = viewModel::onDismissError,
            onRegister = { onNavRoute(AuthNavCallbacks.LoginToRegister) },
            modifier = modifier,
        )
    }
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    onPhoneChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onDismissError: () -> Unit,
    onRegister: () -> Unit,
    modifier: Modifier = Modifier,
    languagePicker: @Composable () -> Unit = { AuthLanguagePicker() },
) {
    val focusManager = LocalFocusManager.current
    Box(modifier = modifier.fillMaxSize()) {
        AuthScaffold(
            title = R.string.auth_login_title,
            subtitle = R.string.auth_login_subtitle,
            modifier = Modifier.fillMaxSize(),
            languagePicker = languagePicker,
        ) {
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
                errorText = state.passwordValidation.messageRes()?.takeIf { state.showValidation }
                    ?.let { stringResource(it) },
                enabled = !state.isSubmitting,
                imeAction = ImeAction.Done,
                onImeAction = {
                    focusManager.clearFocus()
                    onSubmit()
                },
            )
            AuthPrimaryButton(
                text = stringResource(R.string.auth_sign_in),
                onClick = {
                    focusManager.clearFocus()
                    onSubmit()
                },
                enabled = !state.isSubmitting,
            )
            AuthSwitchPrompt(
                prompt = R.string.auth_no_account,
                action = R.string.auth_register_link,
                onClick = onRegister,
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
