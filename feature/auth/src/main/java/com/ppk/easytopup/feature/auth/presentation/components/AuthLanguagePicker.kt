package com.ppk.easytopup.feature.auth.presentation.components

import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ppk.easytopup.core.prefs.UserPrefs
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/** Compact EN/MY toggle on auth screens (profile unit can expand to a sheet). */
@Composable
fun AuthLanguagePicker(
    modifier: Modifier = Modifier,
    prefs: UserPrefs = koinInject(),
) {
    val scope = rememberCoroutineScope()
    val tag by prefs.languageTag.collectAsStateWithLifecycle(initialValue = "en")
    TextButton(
        onClick = {
            scope.launch {
                prefs.setLanguage(if (tag == "my") "en" else "my")
            }
        },
        modifier = modifier,
    ) {
        Text(if (tag == "my") "မြန်မာ" else "EN")
    }
}
