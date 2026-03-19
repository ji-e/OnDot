package com.jie.ondot

import com.jie.ondot.di.appModule
import com.jie.ondot.di.domainModule
import com.jie.ondot.di.platformModule
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import org.koin.core.context.startKoin
import kotlin.experimental.ExperimentalNativeApi

@OptIn(ExperimentalNativeApi::class)
fun initKoin() {
    startKoin {
        modules(appModule, domainModule, platformModule)
    }
    
    // 프로젝트 내의 Platform 인터페이스와 충돌을 피하기 위해 정규화된 이름을 사용합니다.
    if (kotlin.native.Platform.isDebugBinary) {
        Napier.base(DebugAntilog())
    }
}
