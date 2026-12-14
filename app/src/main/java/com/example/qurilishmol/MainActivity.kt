package com.example.qurilishmol

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

// Admin panel bilan ulangan sayt manzili. Sayt havolasi o'zgarsa, faqat shu qatorni almashtiring.
const val SITE_URL = "https://claude.ai/artifact/BcKLfV4TFoeBEjBiz73qk4"

private val Orange = Color(0xFFE8862A)
private val Cream = Color(0xFFF4F4EF)
private val Ink = Color(0xFF1C1B19)

class MainActivity : ComponentActivity() {
    private var webView: WebView? = null
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private var loading by mutableStateOf(true)
    private var failed by mutableStateOf(false)
    private var pausedAt = 0L

    private val picker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        fileCallback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
        fileCallback = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val w = webView
                if (w != null && w.canGoBack()) {
                    w.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Orange)) {
                Box(modifier = Modifier.fillMaxSize().background(Cream)) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx -> makeWebView(ctx) }
                    )
                    if (loading && !failed) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = Orange
                        )
                    }
                    if (!failed) {
                        SmallFloatingActionButton(
                            onClick = {
                                loading = true
                                webView?.reload()
                            },
                            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                            containerColor = Orange.copy(alpha = 0.9f),
                            contentColor = Color.White
                        ) {
                            Text("\u21BB", fontSize = 20.sp)
                        }
                    }
                    if (failed) {
                        Column(
                            modifier = Modifier.fillMaxSize().background(Cream).padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "QurilishMol",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Ink
                            )
                            Text(
                                "Internet bilan aloqa yo'q. Aloqani tekshirib, qayta urinib ko'ring.",
                                color = Ink,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                            Button(
                                onClick = {
                                    failed = false
                                    loading = true
                                    webView?.loadUrl(SITE_URL)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Orange)
                            ) {
                                Text("Qayta urinish")
                            }
                        }
                    }
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun makeWebView(ctx: Context): WebView {
        val w = WebView(ctx)
        w.settings.javaScriptEnabled = true
        w.settings.domStorageEnabled = true
        w.settings.allowFileAccess = false
        w.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                val scheme = uri.scheme ?: return false
                if (scheme == "tel") {
                    startActivity(Intent(Intent.ACTION_DIAL, uri))
                    return true
                }
                if (scheme == "mailto" || scheme == "geo") {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    return true
                }
                val host = uri.host ?: ""
                if (host == "claude.ai" || host.endsWith(".claude.ai") || host.endsWith(".claudeusercontent.com")) {
                    return false
                }
                startActivity(Intent(Intent.ACTION_VIEW, uri))
                return true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                loading = false
            }

            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                if (request?.isForMainFrame == true) {
                    failed = true
                    loading = false
                }
            }
        }
        w.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = filePathCallback
                picker.launch("image/*")
                return true
            }
        }
        w.loadUrl(SITE_URL)
        webView = w
        return w
    }

    override fun onPause() {
        pausedAt = System.currentTimeMillis()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        // Ilovaga 30 soniyadan keyin qaytilsa, admin paneldagi yangi ma'lumotlarni olish uchun sahifa yangilanadi
        if (pausedAt != 0L && System.currentTimeMillis() - pausedAt > 30_000 && !failed) {
            loading = true
            webView?.reload()
        }
    }

    override fun onDestroy() {
        webView?.destroy()
        webView = null
        super.onDestroy()
    }
}
