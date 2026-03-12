package com.jie.ondot.di

import com.jie.ondot.usecase.CheckAuthStateUseCase
import com.jie.ondot.usecase.CheckVersionUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainModule = module {
    singleOf(::CheckAuthStateUseCase)
    singleOf(::CheckVersionUseCase)
}
