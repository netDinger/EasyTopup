package com.ppk.easytopup.shared.trnx.di

import com.ppk.easytopup.shared.trnx.data.remote.service.LocalTrnxRemoteService
import com.ppk.easytopup.shared.trnx.data.remote.service.TrnxRemoteService
import com.ppk.easytopup.shared.trnx.data.repository.TrnxRepositoryImpl
import com.ppk.easytopup.shared.trnx.domain.repository.TrnxRepository
import com.ppk.easytopup.shared.trnx.domain.usecase.ObserveTrnxCountUseCase
import com.ppk.easytopup.shared.trnx.domain.usecase.ObserveTrnxHistoryUseCase
import com.ppk.easytopup.shared.trnx.domain.usecase.ObserveTrnxUseCase
import com.ppk.easytopup.shared.trnx.domain.usecase.SaveConfirmedTrnxUseCase
import com.ppk.easytopup.shared.trnx.domain.usecase.SyncTrnxPageUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val trnxSharedModule = module {
    single<TrnxRemoteService> { LocalTrnxRemoteService() }
    single<TrnxRepository> {
        TrnxRepositoryImpl(
            dao = get(),
            remote = get(),
            currentUser = get(),
            dispatchers = get(),
        )
    }
    factoryOf(::SaveConfirmedTrnxUseCase)
    factoryOf(::ObserveTrnxUseCase)
    factoryOf(::ObserveTrnxHistoryUseCase)
    factoryOf(::ObserveTrnxCountUseCase)
    factoryOf(::SyncTrnxPageUseCase)
}
