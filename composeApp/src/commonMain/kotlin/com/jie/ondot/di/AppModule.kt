package com.jie.ondot.di

import com.jie.ondot.AppViewModel
import com.jie.ondot.feature.auth.AuthViewModel
import com.jie.ondot.feature.home.HomeViewModel
import com.jie.ondot.feature.invite.InviteViewModel
import com.jie.ondot.feature.main.MainViewModel
import com.jie.ondot.feature.more.MoreViewModel
import com.jie.ondot.feature.more.accountSetting.AccountSettingViewModel
import com.jie.ondot.feature.more.memberManagement.MemberManagementViewModel
import com.jie.ondot.feature.more.notice.NoticeViewModel
import com.jie.ondot.feature.more.notificationSetting.NotificationSettingViewModel
import com.jie.ondot.feature.more.notificationSetting.breakReminder.BreakReminderViewModel
import com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting.DnDNotificationSettingViewModel
import com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting.SafetyNotificationSettingViewModel
import com.jie.ondot.feature.more.policy.PolicyViewModel
import com.jie.ondot.feature.trace.TraceViewModel
import com.jie.ondot.feature.us.UsViewModel
import com.jie.ondot.feature.us.detail.UsDetailViewModel
import com.jie.ondot.feature.us.setting.UsSettingViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::AppViewModel)
    viewModelOf(::AuthViewModel)
    viewModelOf(::InviteViewModel)
    viewModelOf(::MainViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::TraceViewModel)
    viewModelOf(::UsViewModel)
    viewModelOf(::UsDetailViewModel)
    viewModelOf(::UsSettingViewModel)
    viewModelOf(::MoreViewModel)
    viewModelOf(::MemberManagementViewModel)
    viewModelOf(::AccountSettingViewModel)
    viewModelOf(::NotificationSettingViewModel)
    viewModelOf(::SafetyNotificationSettingViewModel)
    
    // Explicitly define view models that might have injection issues with viewModelOf
    viewModel { DnDNotificationSettingViewModel(get(), get(), get()) }
    viewModel { BreakReminderViewModel(get(), get(), get()) }

    viewModelOf(::PolicyViewModel)
    viewModelOf(::NoticeViewModel)
}
