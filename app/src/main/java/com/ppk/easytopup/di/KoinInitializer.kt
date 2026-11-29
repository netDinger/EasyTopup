package com.ppk.easytopup.di

import android.app.Application
import com.ppk.easytopup.BuildConfig
import com.ppk.easytopup.core.common.di.commonModule
import com.ppk.easytopup.core.network.di.networkModule
import com.ppk.easytopup.core.prefs.di.prefsModule
import com.ppk.easytopup.feature.auth.di.authFeatureModule
import com.ppk.easytopup.feature.profile.di.profileFeatureModule
import com.ppk.easytopup.feature.topup.di.topupFeatureModule
import com.ppk.easytopup.feature.trnxhistory.di.trnxhistoryFeatureModule
import com.ppk.easytopup.shared.trnx.di.trnxSharedModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

fun Application.initKoin() {
    if (BuildConfig.DEBUG) {
        Timber.plant(Timber.DebugTree())
    }
    startKoin {
        androidContext(this@initKoin)
        modules(
            commonModule,
            prefsModule,
            networkModule(),
            appModule,
            trnxSharedModule,
            authFeatureModule,
            topupFeatureModule,
            trnxhistoryFeatureModule,
            profileFeatureModule,
        )
    }
}
