package com.jie.ondot.di

import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.AuthRepositoryImpl
import com.jie.ondot.repository.StatusRepository
import com.jie.ondot.repository.StatusRepositoryImpl
import org.koin.dsl.module

actual val platformModule = module {
    single<AuthRepository> {
        AuthRepositoryImpl()  // iOS는 Activity 불필요
    }

    single<StatusRepository> {
        StatusRepositoryImpl(get())
    }
}