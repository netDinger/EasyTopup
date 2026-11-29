package com.ppk.easytopup.core.network.di

import com.ppk.easytopup.core.network.StorageUrlResolver
import org.koin.dsl.module

/**
 * Local-only builds: no remote API client. Logos stay null (drawable/text fallback in UI).
 */
fun networkModule() = module {
    single<StorageUrlResolver> {
        StorageUrlResolver { _, _ -> null }
    }
}
