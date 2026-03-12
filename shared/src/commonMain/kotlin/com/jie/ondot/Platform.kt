package com.jie.ondot

interface Platform {
    val name: String
    val appVersion: String
}

expect fun getPlatform(): Platform