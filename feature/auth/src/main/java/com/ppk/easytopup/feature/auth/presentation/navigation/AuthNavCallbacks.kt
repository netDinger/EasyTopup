package com.ppk.easytopup.feature.auth.presentation.navigation

/** Successful sign-in is not a nav intent: the shell observes the session and swaps graphs. */
sealed interface AuthNavCallbacks {
    data object LoginToRegister : AuthNavCallbacks
    data object RegisterToLogin : AuthNavCallbacks
}
