package com.jie.ondot

import com.jie.ondot.di.appModule
import com.jie.ondot.di.platformModule
import com.jie.ondot.di.sharedCommonModule
import org.koin.core.context.startKoin

fun initKoin() {
    startKoin {
        modules(appModule, sharedCommonModule, platformModule)
    }
}
