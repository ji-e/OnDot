package com.jie.ondot.di

import com.jie.ondot.feature.auth.AuthViewModel
import com.jie.ondot.feature.join.JoinViewModel
import com.jie.ondot.pair.PairViewModel
import com.jie.ondot.status.StatusViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::AuthViewModel)
    viewModelOf(::StatusViewModel)
    viewModelOf(::PairViewModel)
    viewModelOf(::JoinViewModel)
}
