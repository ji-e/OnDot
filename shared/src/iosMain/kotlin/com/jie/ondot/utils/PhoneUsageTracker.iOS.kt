package com.jie.ondot.utils

actual class PhoneUsageTracker {
    actual fun hasUsagePermission(): Boolean = true
    actual fun openUsageSettings() {}
    actual fun getLastPhoneUsedAt(): Long = 0L
}
