package com.ppk.easytopup

import android.app.Application
import com.ppk.easytopup.di.initKoin

class EasyTopupApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
