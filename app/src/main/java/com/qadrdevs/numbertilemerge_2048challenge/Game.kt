package com.qadrdevs.numbertilemerge_2048challenge

import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

class Game : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enables Chrome DevTools (chrome://inspect) for debugging your JS/CSS
        WebView.setWebContentsDebuggingEnabled(true)

        setContent {
            WebViewScreen()
        }
    }
}

@Composable
fun WebViewScreen() {
    AndroidView(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        factory = { context ->
            WebView(context).apply {
                // Ensure the WebView fills the parent container
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )

                // Standard WebView boilerplate
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    // Improvement: Allow local file access for assets
                    allowFileAccess = true
                    allowContentAccess = true
                }

                /**
                 * THE BRIDGE: This allows your JavaScript code in index.html
                 * to call window.Android.exit() to close the Activity.
                 */
                addJavascriptInterface(object {
                    @JavascriptInterface
                    fun exit() {
                        // We cast the context to ComponentActivity to call finish()
                        (context as? ComponentActivity)?.finish()
                    }
                }, "Android")

                // Load your game from the assets folder
                loadUrl("file:///android_asset/index.html")
            }
        }
    )
}