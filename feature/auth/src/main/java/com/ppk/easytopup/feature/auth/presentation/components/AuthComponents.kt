package com.ppk.easytopup.feature.auth.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.ppk.easytopup.core.ui.components.AppIconButton
import com.ppk.easytopup.core.ui.components.AppPrimaryButton
import com.ppk.easytopup.core.ui.components.AppTextButton
import com.ppk.easytopup.core.ui.components.AppTextField
import com.ppk.easytopup.core.ui.icons.AppIcons
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography
import com.ppk.easytopup.feature.auth.R

@Composable
internal fun AuthScaffold(
    @StringRes title: Int,
    @StringRes subtitle: Int,
    modifier: Modifier = Modifier,
    languagePicker: @Composable () -> Unit = { AuthLanguagePicker() },
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = MaterialTheme.appSpacing
    val colors = MaterialTheme.appColorScheme
    val typography = MaterialTheme.appTypography
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenHorizontal, vertical = spacing.section),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                languagePicker()
            }
            Text(
                text = stringResource(R.string.auth_brand_name),
                style = typography.titleMedium,
                color = colors.primary,
            )
            Text(
                text = stringResource(title),
                style = typography.headlineMedium,
                color = colors.contentPrimary,
                modifier = Modifier.padding(top = spacing.extraSmall),
            )
            Text(
                text = stringResource(subtitle),
                style = typography.bodyMedium,
                color = colors.contentSecondary,
                modifier = Modifier.padding(bottom = spacing.extraSmall),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
                content = content,
            )
        }
    }
}

@Composable
internal fun UsernameField(
    value: String,
    onValueChange: (String) -> Unit,
    errorText: String?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(R.string.auth_username_label),
        placeholder = stringResource(R.string.auth_username_placeholder),
        leadingIcon = AppIcons.User,
        isError = errorText != null,
        supportingText = errorText,
        reserveSupportingSpace = false,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
        modifier = modifier,
    )
}

@Composable
internal fun PhoneField(
    value: String,
    onValueChange: (String) -> Unit,
    errorText: String?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(R.string.auth_phone_label),
        placeholder = stringResource(R.string.auth_phone_placeholder),
        leadingIcon = AppIcons.Smartphone,
        isError = errorText != null,
        supportingText = errorText,
        reserveSupportingSpace = false,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
        modifier = modifier,
    )
}

@Composable
internal fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes label: Int,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    errorText: String?,
    enabled: Boolean,
    imeAction: ImeAction,
    onImeAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(label),
        leadingIcon = AppIcons.Lock,
        isError = errorText != null,
        supportingText = errorText,
        reserveSupportingSpace = false,
        enabled = enabled,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onImeAction() }, onNext = { onImeAction() }),
        trailingContent = {
            AppIconButton(
                icon = if (visible) AppIcons.VisibilityOff else AppIcons.Visibility,
                contentDescription = stringResource(
                    if (visible) R.string.auth_hide_password else R.string.auth_show_password,
                ),
                onClick = onToggleVisibility,
            )
        },
        modifier = modifier,
    )
}

@Composable
internal fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.appSpacing
    AppPrimaryButton(
        text = text,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.padding(top = spacing.small),
    )
}

@Composable
internal fun AuthFullscreenLoading(visible: Boolean) {
    if (!visible) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = {},
            ),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = MaterialTheme.appColorScheme.primary,
        )
    }
}

@Composable
internal fun AuthErrorDialog(
    message: String?,
    onDismiss: () -> Unit,
) {
    if (message == null) return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.auth_error_dialog_title)) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.auth_error_dialog_ok))
            }
        },
    )
}

@Composable
internal fun AuthSwitchPrompt(
    @StringRes prompt: Int,
    @StringRes action: Int,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(prompt),
            style = MaterialTheme.appTypography.bodyMedium,
            color = MaterialTheme.appColorScheme.contentSecondary,
        )
        AppTextButton(text = stringResource(action), onClick = onClick, enabled = enabled)
    }
}
