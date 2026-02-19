package com.jie.ondot.di

import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.AuthRepositoryImpl
import org.koin.dsl.module

actual val platformModule = module {
    single<AuthRepository> {
        AuthRepositoryImpl()  // iOS는 Activity 불필요
    }
}