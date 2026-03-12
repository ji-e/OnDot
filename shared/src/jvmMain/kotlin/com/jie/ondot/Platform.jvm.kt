package com.jie.ondot

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
    override val appVersion: String = "1.0.0" // JVM 앱 버전 (필요시 수정)
}

actual fun getPlatform(): Platform = JVMPlatform()