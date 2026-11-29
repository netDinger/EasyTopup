package com.ppk.easytopup.di

import androidx.room.Room
import com.ppk.easytopup.BuildConfig
import com.ppk.easytopup.data.local.EasyTopupDatabase
import com.ppk.easytopup.data.local.SqlCipherPassphrase
import com.ppk.easytopup.presentation.MainViewModel
import net.sqlcipher.database.SupportFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::MainViewModel)

    single {
        val context = androidContext()
        val builder = Room.databaseBuilder(
            context,
            EasyTopupDatabase::class.java,
            EasyTopupDatabase.NAME,
        ).fallbackToDestructiveMigration()

        if (!BuildConfig.DEBUG) {
            System.loadLibrary("sqlcipher")
            builder.openHelperFactory(SupportFactory(SqlCipherPassphrase.getOrCreate(context)))
        }
        builder.build()
    }
    single { get<EasyTopupDatabase>().ispDao() }
    single { get<EasyTopupDatabase>().topupPlanDao() }
    single { get<EasyTopupDatabase>().ispPrefixDao() }
    single { get<EasyTopupDatabase>().trnxHistoryDao() }
    single { get<EasyTopupDatabase>().localUserDao() }
}
