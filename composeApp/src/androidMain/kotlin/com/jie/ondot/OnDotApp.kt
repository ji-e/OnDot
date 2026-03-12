package com.jie.ondot

import android.app.Application
import com.google.android.gms.security.ProviderInstaller
import com.jie.ondot.di.appModule
import com.jie.ondot.di.domainModule
import com.jie.ondot.di.platformModule
import io.github.aakira.napier.Napier
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class OnDotApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize Android Platform context
        initAndroidPlatform(this)

        // Update security provider to support modern TLS/SSL for Firestore on older Android versions
        try {
            ProviderInstaller.installIfNeeded(this)
        } catch (e: Exception) {
            Napier.e("Security provider installation failed", e)
        }

        startKoin {
            androidLogger()
            androidContext(this@OnDotApp)
            modules(
                appModule,
                domainModule,
                platformModule
            )
        }
    }
}
