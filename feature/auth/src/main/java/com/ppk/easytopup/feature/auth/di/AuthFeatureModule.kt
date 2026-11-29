package com.ppk.easytopup.feature.auth.di

import com.ppk.easytopup.core.common.di.ApplicationScope
import com.ppk.easytopup.core.common.session.CurrentUserProvider
import com.ppk.easytopup.feature.auth.data.provider.SessionCurrentUserProvider
import com.ppk.easytopup.feature.auth.data.repository.LocalAuthRepository
import com.ppk.easytopup.feature.auth.data.repository.LocalAuthSessionRepository
import com.ppk.easytopup.feature.auth.data.repository.LocalSessionStore
import com.ppk.easytopup.feature.auth.domain.repository.AuthRepository
import com.ppk.easytopup.feature.auth.domain.repository.AuthSessionRepository
import com.ppk.easytopup.feature.auth.domain.usecase.ObserveAuthStateUseCase
import com.ppk.easytopup.feature.auth.domain.usecase.SignInUseCase
import com.ppk.easytopup.feature.auth.domain.usecase.SignOutUseCase
import com.ppk.easytopup.feature.auth.domain.usecase.SignUpUseCase
import com.ppk.easytopup.feature.auth.presentation.screens.login.LoginViewModel
import com.ppk.easytopup.feature.auth.presentation.screens.register.RegisterViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val authFeatureModule = module {
    single { LocalSessionStore(get()) }
    single<AuthRepository> { LocalAuthRepository(userDao = get(), sessionStore = get(), prefs = get()) }
    single<AuthSessionRepository> {
        LocalAuthSessionRepository(
            sessionStore = get(),
            userDao = get(),
            scope = get(ApplicationScope),
        )
    }
    single<CurrentUserProvider> { SessionCurrentUserProvider(get(), get(ApplicationScope)) }

    factoryOf(::SignInUseCase)
    factoryOf(::SignUpUseCase)
    factoryOf(::ObserveAuthStateUseCase)
    factoryOf(::SignOutUseCase)

    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
}
