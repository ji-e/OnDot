package com.jie.ondot

import android.app.Application
import com.jie.ondot.di.appModule
import com.jie.ondot.di.domainModule
import com.jie.ondot.di.platformModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class OnDotApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@OnDotApp)
            androidLogger()
            modules(appModule, domainModule, platformModule)
        }
    }
}
