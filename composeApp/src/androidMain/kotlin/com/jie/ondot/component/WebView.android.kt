package com.jie.ondot.component

import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
actual fun ODWebView(
    modifier: Modifier,
    url: String
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient() // progress나 JS 팝업 등을 위해 추가
                
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true // Notion 필수
                    databaseEnabled = true // Notion 필수
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    javaScriptCanOpenWindowsAutomatically = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    
                    // 텍스트가 작게 나올 경우 대비
                    setSupportZoom(true)
                    builtInZoomControls = true
                    displayZoomControls = false
                }
                loadUrl(url)
            }
        },
        update = { webView ->
            // Notion이 리다이렉트를 많이 하므로, 
            // 단순히 url이 다르다고 loadUrl을 호출하면 무한 로딩될 수 있음.
            // 초기 로드 이후에는 외부에서 url이 명시적으로 바뀌지 않는 한 호출 안 하도록 처리.
            val currentUrl = webView.url
            if (currentUrl == null || (currentUrl != url && !currentUrl.startsWith(url.substringBefore("?")))) {
                webView.loadUrl(url)
            }
        }
    )
}
