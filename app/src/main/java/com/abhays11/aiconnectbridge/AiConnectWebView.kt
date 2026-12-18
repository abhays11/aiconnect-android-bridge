package com.abhays11.aiconnectbridge

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.*
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Hosts the AI Connect web component in a hardened WebView.
 * External links leave via Custom Tabs; unknown schemes are rejected.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AiConnectWebView(modifier: Modifier, onBridgeMessage: (BridgeMessage) -> Unit) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.apply {
                    javaScriptEnabled = true // required by AI Connect
                    domStorageEnabled = true
                    allowFileAccess = false
                    allowContentAccess = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                }
                addJavascriptInterface(JsBridge(onBridgeMessage), "AndroidBridge")
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val url = request.url
                        return when (url.scheme) {
                            "https" -> {
                                // Keep the demo page local; send real sites to Custom Tabs.
                                if (url.host == "aiconnect.local") false
                                else { openCustomTab(context, url); true }
                            }
                            else -> true // reject intent://, file://, etc.
                        }
                    }
                }
                loadUrl("https://aiconnect.local/aiconnect.html")
            }
        }
    )
}

private fun openCustomTab(context: android.content.Context, uri: Uri) {
    CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(context, uri)
}

class JsBridge(private val onMessage: (BridgeMessage) -> Unit) {
    @JavascriptInterface
    fun postMessage(json: String) {
        BridgeMessage.parse(json)?.let(onMessage)
    }
}
