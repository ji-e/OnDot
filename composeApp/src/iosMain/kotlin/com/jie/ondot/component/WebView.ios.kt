package com.jie.ondot.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.WebKit.WKAudiovisualMediaTypeNone
import platform.WebKit.WKNavigation
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKProcessPool
import platform.WebKit.WKUserScript
import platform.WebKit.WKUserScriptInjectionTime
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.WebKit.WKWebsiteDataStore
import platform.darwin.NSObject

private class NotionNavigationDelegate : NSObject(), WKNavigationDelegateProtocol {

    override fun webView(
        webView: WKWebView,
        didFinishNavigation: WKNavigation?,
    ) {
        println("[ODWebView] ✅ Loaded: ${webView.URL?.absoluteString}")

        // JS 렌더링 확인
        webView.evaluateJavaScript(
            "document.getElementById('notion-app')?.children?.length ?? 'notion-app NOT FOUND'"
        ) { result, error ->
            println("[ODWebView] notion-app children: $result")
            println("[ODWebView] JS error: ${error?.localizedDescription}")
        }

        // 레이아웃 강제 갱신
        webView.setNeedsLayout()
        webView.layoutIfNeeded()
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun ODWebView(
    modifier: Modifier,
    url: String,
) {
    val nsUrl = remember(url) {
        val trimmed = url.trim()
        if (trimmed.isNotEmpty()) NSURL(string = trimmed) else null
    }

    val delegate = remember { NotionNavigationDelegate() }

    val userAgent =
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/16.1 Safari/605.1.15"

    key(url) {
        UIKitView(
            modifier = modifier.fillMaxSize(),
            factory = {
                val config = WKWebViewConfiguration().apply {
                    allowsInlineMediaPlayback = true
                    mediaTypesRequiringUserActionForPlayback = WKAudiovisualMediaTypeNone
                    websiteDataStore = WKWebsiteDataStore.defaultDataStore()
                    processPool = WKProcessPool()
                    defaultWebpagePreferences.apply {
                        allowsContentJavaScript = true
                    }

                    // ✅ 뷰포트 메타태그 강제 주입
                    val viewportScript = WKUserScript(
                        source = """
                            (function() {
                                var meta = document.querySelector('meta[name="viewport"]');
                                if (!meta) {
                                    meta = document.createElement('meta');
                                    meta.name = 'viewport';
                                    document.getElementsByTagName('head')[0].appendChild(meta);
                                }
                                meta.content = 'width=device-width, initial-scale=1.0, maximum-scale=1.0';
                            })();
                        """.trimIndent(),
                        injectionTime = WKUserScriptInjectionTime.WKUserScriptInjectionTimeAtDocumentEnd,
                        forMainFrameOnly = true
                    )
                    userContentController.addUserScript(viewportScript)

                    // ✅ UA 재정의 스크립트 (Notion 모바일 감지 우회)
                    val uaScript = WKUserScript(
                        source = """
                            Object.defineProperty(navigator, 'userAgent', {
                                get: function() {
                                    return '$userAgent';
                                }
                            });
                        """.trimIndent(),
                        injectionTime = WKUserScriptInjectionTime.WKUserScriptInjectionTimeAtDocumentStart,
                        forMainFrameOnly = false
                    )
                    userContentController.addUserScript(uaScript)
                }

                WKWebView(frame = CGRectZero.readValue(), configuration = config).apply {
                    customUserAgent = userAgent
                    allowsBackForwardNavigationGestures = true
                    scrollView.bounces = false
                    scrollView.showsVerticalScrollIndicator = false

                    // ✅ Auto Layout으로 크기 위임
                    translatesAutoresizingMaskIntoConstraints = false

                    navigationDelegate = delegate

                    nsUrl?.let {
                        loadRequest(NSURLRequest(uRL = it))
                    }
                }
            },
            update = { webView ->
                // ✅ UIKitView 프레임이 실제로 잡힌 후 레이아웃 갱신
                println("[ODWebView] frame: ${webView.frame}")
                webView.setNeedsLayout()
                webView.layoutIfNeeded()
            }
        )
    }
}