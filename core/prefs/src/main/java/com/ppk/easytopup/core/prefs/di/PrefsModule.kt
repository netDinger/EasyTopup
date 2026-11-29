package com.ppk.easytopup.core.prefs.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.ppk.easytopup.core.prefs.UserPrefs
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private val Context.dataStore by preferencesDataStore("easytopup_prefs")

val prefsModule = module {
    single { androidContext().dataStore }
    single { UserPrefs(get()) }
}
