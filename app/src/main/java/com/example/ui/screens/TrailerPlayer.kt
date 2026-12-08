package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TrailerPlayer(
    youtubeVideoId: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                
                settings.apply {
                    javaScriptEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    domStorageEnabled = true
                    pluginState = WebSettings.PluginState.ON
                }
                
                val embedHtml = """
                    <html>
                    <body style="margin:0;padding:0;background-color:#000;">
                        <iframe width="100%" height="100%" 
                            src="https://www.youtube.com/embed/$youtubeVideoId?autoplay=1&mute=0&rel=0&showinfo=0" 
                            title="Trailer" 
                            frameborder="0" 
                            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" 
                            allowfullscreen
                            style="width:100%; height:100%; position:absolute; top:0; left:0;">
                        </iframe>
                    </body>
                    </html>
                """.trimIndent()
                
                loadDataWithBaseURL("https://www.youtube.com", embedHtml, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            val embedHtml = """
                <html>
                <body style="margin:0;padding:0;background-color:#000;">
                    <iframe width="100%" height="100%" 
                        src="https://www.youtube.com/embed/$youtubeVideoId?autoplay=1&mute=0&rel=0&showinfo=0" 
                        title="Trailer" 
                        frameborder="0" 
                        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" 
                        allowfullscreen
                        style="width:100%; height:100%; position:absolute; top:0; left:0;">
                    </iframe>
                </body>
                </html>
            """.trimIndent()
            webView.loadDataWithBaseURL("https://www.youtube.com", embedHtml, "text/html", "UTF-8", null)
        }
    )
}
