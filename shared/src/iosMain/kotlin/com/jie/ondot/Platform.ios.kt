package com.jie.ondot

import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIDevice

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
    override val appVersion: String
        get() = NSBundle.mainBundle.infoDictionary?.get("CFBundleShortVersionString") as? String ?: "Unknown"

    override fun openUrl(url: String) {
        // 공백 제거 및 URL 유효성 검사
        val trimmedUrl = url.trim()
        if (trimmedUrl.isEmpty()) return

        val nsUrl = NSURL.URLWithString(trimmedUrl)
        if (nsUrl != null) {
            // iOS 10+ 현대적인 방식 사용
            UIApplication.sharedApplication.openURL(
                url = nsUrl,
                options = emptyMap<Any?, Any?>(),
                completionHandler = null
            )
        }
    }
}

actual fun getPlatform(): Platform = IOSPlatform()
