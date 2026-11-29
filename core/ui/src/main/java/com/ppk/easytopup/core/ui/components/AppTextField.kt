package com.ppk.easytopup.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.VisualTransformation
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appShapes
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography

/**
 * Material 3 outlined text field themed with TopUp tokens.
 *
 * By default reserves supporting-text space for stable height. Pass
 * [reserveSupportingSpace] = false for compact forms (e.g. auth) that only show
 * helper text when there is an error.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    reserveSupportingSpace: Boolean = true,
    @DrawableRes leadingIcon: Int? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val colors = MaterialTheme.appColorScheme
    val typography = MaterialTheme.appTypography
    val spacing = MaterialTheme.appSpacing
    val resolvedLeading = leadingContent ?: leadingIcon?.let {
        {
            Icon(
                painter = painterResource(it),
                contentDescription = null,
                modifier = Modifier.size(spacing.generous),
            )
        }
    }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = spacing.button),
        enabled = enabled,
        singleLine = singleLine,
        isError = isError,
        textStyle = typography.bodyLarge,
        label = { Text(text = label, style = typography.bodyMedium) },
        placeholder = placeholder?.let { { Text(text = it, style = typography.bodyLarge) } },
        supportingText = when {
            supportingText != null -> {
                {
                    Text(
                        text = supportingText,
                        style = typography.bodySmall,
                        maxLines = 2,
                    )
                }
            }
            reserveSupportingSpace -> {
                {
                    Text(
                        text = " ",
                        style = typography.bodySmall,
                        maxLines = 2,
                    )
                }
            }
            else -> null
        },
        leadingIcon = resolvedLeading,
        prefix = prefix,
        trailingIcon = trailingContent,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        shape = MaterialTheme.appShapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.contentPrimary,
            unfocusedTextColor = colors.contentPrimary,
            disabledTextColor = colors.contentDisabled,
            errorTextColor = colors.contentPrimary,
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            disabledContainerColor = colors.surfaceVariant,
            errorContainerColor = colors.surface,
            cursorColor = colors.primary,
            errorCursorColor = colors.error,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outline,
            disabledBorderColor = colors.outlineVariant,
            errorBorderColor = colors.error,
            focusedLeadingIconColor = colors.primary,
            unfocusedLeadingIconColor = colors.contentSecondary,
            errorLeadingIconColor = colors.error,
            focusedTrailingIconColor = colors.contentSecondary,
            unfocusedTrailingIconColor = colors.contentSecondary,
            focusedLabelColor = colors.primary,
            unfocusedLabelColor = colors.contentSecondary,
            errorLabelColor = colors.error,
            focusedPlaceholderColor = colors.contentDisabled,
            unfocusedPlaceholderColor = colors.contentDisabled,
            focusedSupportingTextColor = colors.contentSecondary,
            unfocusedSupportingTextColor = colors.contentSecondary,
            errorSupportingTextColor = colors.error,
        ),
    )
}
