package com.ppk.easytopup.core.ui.locale

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Applies [languageTag] for string resources without Activity recreate.
 *
 * Important: use [android.content.Context.getApplicationContext] + [remember] so focus changes
 * do not rebuild a new ConfigurationContext on every recomposition (that made fields feel laggy).
 */
@SuppressLint("LocalContextConfigurationRead")
@Composable
fun ProvideAppLocale(
    languageTag: String,
    content: @Composable () -> Unit,
) {
    val activityResultRegistryOwner = requireNotNull(LocalActivityResultRegistryOwner.current) {
        "ProvideAppLocale must run under ComponentActivity setContent"
    }
    val appContext = LocalContext.current.applicationContext
    val tag = languageTag.ifBlank { "en" }

    val localizedContext = remember(appContext, tag) {
        val locale = Locale.forLanguageTag(tag.replace('_', '-'))
        Locale.setDefault(locale)
        val config = Configuration(appContext.resources.configuration).apply { setLocale(locale) }
        appContext.createConfigurationContext(config)
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
        LocalActivityResultRegistryOwner provides activityResultRegistryOwner,
    ) {
        content()
    }
}
