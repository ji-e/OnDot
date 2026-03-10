package com.jie.ondot.utils

expect class PhoneUsageTracker {
    fun hasUsagePermission(): Boolean
    fun openUsageSettings()
    fun getLastPhoneUsedAt(): Long
}
