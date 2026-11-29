package com.ppk.easytopup.feature.profile.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ppk.easytopup.core.prefs.UserPrefs
import com.ppk.easytopup.feature.profile.R
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun ProfileLanguagePicker(
    modifier: Modifier = Modifier,
    prefs: UserPrefs = koinInject(),
) {
    val scope = rememberCoroutineScope()
    val tag by prefs.languageTag.collectAsStateWithLifecycle(initialValue = "en")

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = tag != "my",
            onClick = { scope.launch { prefs.setLanguage("en") } },
            label = { Text(stringResource(R.string.profile_language_en)) },
        )
        FilterChip(
            selected = tag == "my",
            onClick = { scope.launch { prefs.setLanguage("my") } },
            label = { Text(stringResource(R.string.profile_language_my)) },
        )
    }
}
