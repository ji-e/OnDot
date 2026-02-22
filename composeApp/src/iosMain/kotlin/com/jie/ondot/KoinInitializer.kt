package com.jie.ondot

import com.jie.ondot.di.appModule
import com.jie.ondot.di.domainModule
import com.jie.ondot.di.platformModule
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import org.koin.core.context.startKoin

fun initKoin() {
    startKoin {
        modules(appModule, domainModule, platformModule)
    }
    // Napier 초기화
    Napier.base(DebugAntilog())
}
