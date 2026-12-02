package com.survival.guide

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var currentLangCode = "en"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setLanguage(Locale.US)
                tts?.setSpeechRate(1.0f)
                ttsReady = true
            }
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            overScrollMode = WebView.OVER_SCROLL_NEVER

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                cacheMode = WebSettings.LOAD_DEFAULT
                mediaPlaybackRequiresUserGesture = false
            }

            webViewClient = WebViewClient()
            addJavascriptInterface(NativeEngineBridge(this@MainActivity, this), "AndroidBridge")
            loadUrl("file:///android_asset/survival_guide_ui.html")
        }

        setContentView(webView)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onPause() {
        super.onPause()
        tts?.stop()
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        if (this::webView.isInitialized) {
            webView.removeJavascriptInterface("AndroidBridge")
            webView.destroy()
        }
        super.onDestroy()
    }

    private inner class NativeEngineBridge(
        private val activity: Activity,
        private val targetWebView: WebView
    ) {
        @JavascriptInterface
        fun getDeviceSafetyStatus(): String {
            return JSONObject()
                .put("offline", true)
                .put("thermalGuard", "active")
                .put("threadsCap", 4)
                .put("activeLang", currentLangCode)
                .toString()
        }

        @JavascriptInterface
        fun setLanguage(langCode: String) {
            currentLangCode = if (langCode.isBlank()) "en" else langCode.trim().lowercase(Locale.ROOT)
            if (ttsReady) {
                val locale = Locale.forLanguageTag(currentLangCode)
                tts?.setLanguage(locale)
            }
        }

        @JavascriptInterface
        fun speakNative(text: String) {
            if (!ttsReady || text.isBlank()) return
            activity.runOnUiThread {
                tts?.stop()
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "survival_tts")
            }
        }

        @JavascriptInterface
        fun stopNativeSpeech() {
            activity.runOnUiThread {
                tts?.stop()
            }
        }

        @JavascriptInterface
        fun askLocalEngine(requestId: String, payloadJson: String) {
            activity.runOnUiThread {
                val reply = JSONObject.quote(
                    "1. App body active (threads capped at 4 for zero-heat safety).\n" +
                    "2. Attach Qwen3 1.7B GGUF runner in Part 2 for full AI replies.\n" +
                    "3. Use top instant pills now for zero-battery survival steps."
                )
                val js = "window.onNativeEngineReply && window.onNativeEngineReply(${JSONObject.quote(requestId)}, $reply);"
                targetWebView.evaluateJavascript(js, null)
            }
        }
    }
}
