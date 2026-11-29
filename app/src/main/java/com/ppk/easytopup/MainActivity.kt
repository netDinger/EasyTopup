package com.ppk.easytopup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ppk.easytopup.core.prefs.AppearanceMode
import com.ppk.easytopup.core.prefs.UserPrefs
import com.ppk.easytopup.core.ui.locale.ProvideAppLocale
import com.ppk.easytopup.core.ui.theme.EtTheme
import com.ppk.easytopup.navigation.EasyTopupAppShell
import org.koin.compose.koinInject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs: UserPrefs = koinInject()
            val appearance by prefs.appearance.collectAsStateWithLifecycle(
                initialValue = AppearanceMode.System,
            )
            val languageTag by prefs.languageTag.collectAsStateWithLifecycle(initialValue = "en")

            LaunchedEffect(appearance) {
                val mode = when (appearance) {
                    AppearanceMode.Light -> AppCompatDelegate.MODE_NIGHT_NO
                    AppearanceMode.Dark -> AppCompatDelegate.MODE_NIGHT_YES
                    AppearanceMode.System -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                }
                if (AppCompatDelegate.getDefaultNightMode() != mode) {
                    AppCompatDelegate.setDefaultNightMode(mode)
                }
            }

            val darkTheme = when (appearance) {
                AppearanceMode.Light -> false
                AppearanceMode.Dark -> true
                AppearanceMode.System -> isSystemInDarkTheme()
            }

            // Locale via Compose context, not Activity recreate.
            ProvideAppLocale(languageTag = languageTag) {
                EtTheme(darkTheme = darkTheme) {
                    EasyTopupAppShell()
                }
            }
        }
    }
}
