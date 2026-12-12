package com.survival.guide

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var currentLangCode = "en"

    private val splashHandler = Handler(Looper.getMainLooper())
    private var splashRunnable: Runnable? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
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
            loadUrl("file:///android_asset/Donut%20AI_ui.html")
        }

        val rootLayout = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val splashOverlay = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        val centerBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }

        val brandTitle = TextView(this).apply {
            text = "Donut"
            setTextColor(Color.WHITE)
            textSize = 34f
            gravity = Gravity.CENTER
        }

        val companyFooter = TextView(this).apply {
            text = "Feriodx"
            setTextColor(Color.parseColor("#8E8E93"))
            textSize = 13f
            letterSpacing = 0.12f
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            ).apply {
                bottomMargin = 72
            }
        }

        centerBox.addView(brandTitle)
        splashOverlay.addView(centerBox)
        splashOverlay.addView(companyFooter)

        rootLayout.addView(webView)
        rootLayout.addView(splashOverlay)
        setContentView(rootLayout)

        splashRunnable = Runnable {
            splashOverlay.animate()
                .alpha(0f)
                .setDuration(250)
                .withEndAction {
                    splashOverlay.visibility = View.GONE
                }
                .start()
        }
        splashHandler.postDelayed(splashRunnable!!, 700)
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
        splashRunnable?.let { splashHandler.removeCallbacks(it) }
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
                .put("kernelGuard", "active")
                .put("threadsCap", 4)
                .put("activeLang", currentLangCode)
                .toString()
        }

        @JavascriptInterface
        fun setLanguage(langCode: String) {
            currentLangCode = if (langCode.isBlank()) "en" else langCode.trim().lowercase(Locale.ROOT)
            if (ttsReady) {
                val locale = Locale.forLanguageTag(currentLangCode)
                tts?.language = locale
            }
        }

                    @JavascriptInterface       
        fun speakNative(text: String) {
            if (!ttsReady || text.isBlank()) return
            activity.runOnUiThread {
                tts?.stop()
                tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        activity.runOnUiThread {
                            targetWebView.evaluateJavascript("window.onNativeSpeechEnd && window.onNativeSpeechEnd();", null)
                        }
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        activity.runOnUiThread {
                            targetWebView.evaluateJavascript("window.onNativeSpeechEnd && window.onNativeSpeechEnd();", null)
                        }
                    }
                })
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "donut_tts")
            }
        }
        @JavascriptInterface
        fun stopNativeSpeech() {
            activity.runOnUiThread {
                try {
                    tts?.setOnUtteranceProgressListener(null)
                    tts?.stop()
                    tts?.shutdown()
                } catch (_: Exception) {}
                tts = null
                ttsReady = false
                tts = TextToSpeech(activity) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        val locale = Locale.forLanguageTag(currentLangCode)
                        tts?.language = locale
                        tts?.setSpeechRate(1.0f)
                        ttsReady = true
                    }
                }
                targetWebView.evaluateJavascript(
                    "window.onNativeSpeechEnd && window.onNativeSpeechEnd();",
                    null
                )
            }
        }

        @JavascriptInterface
        fun askLocalEngine(query: String) {
            activity.runOnUiThread {
                val reply = JSONObject.quote(
                    "Donut offline guide active (${query.trim()}). Check Water, Shelter, Navigation, Signals & Power, First Aid, Food & Fire, or Travel Prep."
                )
                val js = "window.onNativeEngineReply && window.onNativeEngineReply($reply);"
                targetWebView.evaluateJavascript(js, null)
            }
        }
    }
}
