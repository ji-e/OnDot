package com.jie.ondot

import com.jie.ondot.di.appModule
import com.jie.ondot.di.platformModule
import org.koin.core.context.startKoin

fun initKoin() {
    startKoin {
        modules(appModule, platformModule)
    }
}
