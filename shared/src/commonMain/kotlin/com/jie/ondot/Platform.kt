package com.jie.ondot

interface Platform {
    val name: String
    val appVersion: String
    fun openUrl(url: String)
}

expect fun getPlatform(): Platform
