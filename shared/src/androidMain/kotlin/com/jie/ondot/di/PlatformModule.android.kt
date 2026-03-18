package com.jie.ondot.di

import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.AuthRepositoryImpl
import com.jie.ondot.repository.BreakReminderRepository
import com.jie.ondot.repository.BreakReminderRepositoryImpl
import com.jie.ondot.repository.DnDSettingsRepository
import com.jie.ondot.repository.DnDSettingsRepositoryImpl
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.repository.FamilyRepositoryImpl
import com.jie.ondot.repository.SafetySettingsRepository
import com.jie.ondot.repository.SafetySettingsRepositoryImpl
import com.jie.ondot.repository.StatusRepository
import com.jie.ondot.repository.StatusRepositoryImpl
import com.jie.ondot.repository.UserRepository
import com.jie.ondot.repository.UserRepositoryImpl
import com.jie.ondot.repository.VersionRepository
import com.jie.ondot.repository.VersionRepositoryImpl
import com.jie.ondot.utils.PhoneUsageTracker
import org.koin.dsl.module

actual val platformModule = module {
    single<AuthRepository> {
        AuthRepositoryImpl(activity = get(), get())
    }

    single<StatusRepository> {
        StatusRepositoryImpl(get())
    }

    single<FamilyRepository> {
        FamilyRepositoryImpl(get(), get())
    }

    single<UserRepository> {
        UserRepositoryImpl()
    }

    single<SafetySettingsRepository> {
        SafetySettingsRepositoryImpl()
    }

    single<DnDSettingsRepository> {
        DnDSettingsRepositoryImpl()
    }

    single<BreakReminderRepository> {
        BreakReminderRepositoryImpl()
    }

    single<VersionRepository> {
        VersionRepositoryImpl()
    }

    single { PhoneUsageTracker(get()) }
}
