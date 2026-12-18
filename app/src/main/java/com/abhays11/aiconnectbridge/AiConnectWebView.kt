package com.abhays11.aiconnectbridge

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader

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
                // Serve assets/ over https://appassets.androidplatform.net so the
                // page gets a real https origin (needed by AI Connect) without a server.
                val assetLoader = WebViewAssetLoader.Builder()
                    .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
                    .build()
                webViewClient = object : WebViewClient() {
                    override fun onReceivedError(
                        view: WebView, request: WebResourceRequest, error: WebResourceError
                    ) {
                        if (request.isForMainFrame) {
                            onBridgeMessage(
                                BridgeMessage.Error("load_error", error.description?.toString() ?: "Page failed to load")
                            )
                        }
                    }
                    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest) =
                        assetLoader.shouldInterceptRequest(request.url)
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val url = request.url
                        return when (url.scheme) {
                            "https" -> {
                                // Keep the demo page local; send real sites to Custom Tabs.
                                if (url.host == "appassets.androidplatform.net") false
                                else { openCustomTab(context, url); true }
                            }
                            else -> true // reject intent://, file://, etc.
                        }
                    }
                }
                loadUrl("https://appassets.androidplatform.net/assets/aiconnect.html")
            }
        },
        onRelease = { webView ->
            webView.removeJavascriptInterface("AndroidBridge")
            webView.destroy()
        }
    )
}

private fun openCustomTab(context: android.content.Context, uri: Uri) {
    CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(context, uri)
}

class JsBridge(private val onMessage: (BridgeMessage) -> Unit) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun postMessage(json: String) {
        // @JavascriptInterface runs on a background thread; Compose state
        // updates belong on the main thread.
        val message = BridgeMessage.parse(json) ?: return
        mainHandler.post { onMessage(message) }
    }
}
