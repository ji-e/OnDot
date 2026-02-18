package com.jie.ondot

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform