package com.survival.guide

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.os.PowerManager
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import android.graphics.Color
import android.os.Bundle
import android.os.Build
import android.view.WindowInsets
import android.os.Handler
import android.os.Looper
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

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var voicePreview: PrivateVoicePreview
    private lateinit var speech: android.speech.tts.TextToSpeech
    @Volatile private var speechReady = false
    private val splashHandler = Handler(Looper.getMainLooper())
    private var splashRunnable: Runnable? = null
    private var backCallback: OnBackInvokedCallback? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        voicePreview = PrivateVoicePreview(this)
        speech = android.speech.tts.TextToSpeech(this) { status ->
            runOnUiThread {
                if (!isFinishing && !isDestroyed && status == android.speech.tts.TextToSpeech.SUCCESS && ::speech.isInitialized) {
                    val offline = speech.voices?.firstOrNull { it.locale.language == "en" && !it.isNetworkConnectionRequired }
                    if (offline != null && speech.setVoice(offline) == android.speech.tts.TextToSpeech.SUCCESS) speechReady = true
                }
            }
        }

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            overScrollMode = WebView.OVER_SCROLL_NEVER

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                allowContentAccess = false
                allowFileAccessFromFileURLs = false
                allowUniversalAccessFromFileURLs = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                safeBrowsingEnabled = true
                javaScriptCanOpenWindowsAutomatically = false
                setSupportMultipleWindows(false)
                cacheMode = WebSettings.LOAD_DEFAULT
                mediaPlaybackRequiresUserGesture = true
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?
                ): Boolean {
                    val destination = request?.url?.toString() ?: return true
                    return !destination.startsWith("file:///android_asset/")
                }
            }
            addJavascriptInterface(NativeEngineBridge(this@MainActivity), "AndroidBridge")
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            backCallback = OnBackInvokedCallback { handleSystemBack() }
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                backCallback!!
            )
        }

        // Android 15+ enforces edge-to-edge for apps targeting API 35+.
        // Keep the WebView content inside the system-bar and display-cutout safe area.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            rootLayout.setOnApplyWindowInsetsListener { view, insets ->
                val safeInsets = insets.getInsets(
                    WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                )
                view.setPadding(
                    safeInsets.left,
                    safeInsets.top,
                    safeInsets.right,
                    safeInsets.bottom
                )
                insets
            }
            rootLayout.requestApplyInsets()
        }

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

    private fun handleSystemBack() {
        if (!this::webView.isInitialized) {
            finish()
            return
        }
        webView.evaluateJavascript(
            "(function(){return !!(window.donutBack && window.donutBack());})()"
        ) { handled ->
            if (handled != "true" && !isFinishing) {
                android.widget.Toast.makeText(this, "You are on the main screen", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            handleSystemBack()
        } else {
            super.onBackPressed()
        }
    }

    @Deprecated("Legacy document picker callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PrivateVoicePreview.PICK_REQUEST) voicePreview.onPicked(resultCode, data?.data)
    }

    override fun onPause() {
        if (::voicePreview.isInitialized) voicePreview.stop()
        if (::speech.isInitialized) speech.stop()
        super.onPause()
        if (this::webView.isInitialized) webView.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (this::webView.isInitialized) webView.onResume()
    }

    override fun onDestroy() {
        speechReady = false
        if (::speech.isInitialized) speech.shutdown()
        if (::voicePreview.isInitialized) voicePreview.close()
        splashRunnable?.let { splashHandler.removeCallbacks(it) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            backCallback?.let { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(it) }
            backCallback = null
        }
        if (this::webView.isInitialized) {
            webView.stopLoading()
            webView.removeJavascriptInterface("AndroidBridge")
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.loadUrl("about:blank")
            webView.destroy()
        }
        super.onDestroy()
    }

    private inner class NativeEngineBridge(
        private val activity: Activity
    ) {
        @JavascriptInterface
        fun speakText(text: String) {
            val message = text.trim().take(1500)
            if (message.isNotEmpty()) activity.runOnUiThread {
                if (speechReady && !isFinishing && !isDestroyed) speech.speak(message, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "donut_speech")
            }
        }

        @JavascriptInterface
        fun stopSpeech() { activity.runOnUiThread { if (::speech.isInitialized) speech.stop() } }

        @JavascriptInterface
        fun speechStatus(): String = if (speechReady) "Ready" else "Not ready - check Android TTS settings"

        @JavascriptInterface
        fun importVoiceSample() { activity.runOnUiThread { voicePreview.pick() } }

        @JavascriptInterface
        fun previewVoiceSample() { activity.runOnUiThread { voicePreview.play() } }

        @JavascriptInterface
        fun hasVoiceSample(): Boolean = voicePreview.exists()

        @JavascriptInterface
        fun shareText(text: String): Boolean {
            if (text.isBlank()) return false
            val safeText = text.take(5000)
            activity.runOnUiThread {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, safeText)
                }
                activity.startActivity(Intent.createChooser(sendIntent, "Share Donut report"))
            }
            return true
        }

        @JavascriptInterface
        fun getDeviceSafetyStatus(): String {
            val manager = activity.getSystemService(ACTIVITY_SERVICE) as ActivityManager
            val memory = ActivityManager.MemoryInfo()
            manager.getMemoryInfo(memory)
            val power = activity.getSystemService(POWER_SERVICE) as PowerManager

            val thermal = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                power.currentThermalStatus
            } else {
                -1
            }
            val thermalName = when (thermal) {
                PowerManager.THERMAL_STATUS_NONE -> "normal"
                PowerManager.THERMAL_STATUS_LIGHT -> "light"
                PowerManager.THERMAL_STATUS_MODERATE -> "moderate"
                PowerManager.THERMAL_STATUS_SEVERE -> "severe"
                PowerManager.THERMAL_STATUS_CRITICAL -> "critical"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "emergency"
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "shutdown"
                else -> "unavailable"
            }
            val threadHint = when {
                manager.isLowRamDevice || memory.lowMemory || memory.availMem < 512L * 1024L * 1024L -> 1
                memory.availMem < 1024L * 1024L * 1024L -> 2
                thermal >= PowerManager.THERMAL_STATUS_MODERATE -> 1
                else -> 2
            }

            return JSONObject()
                .put("offline", true)
                .put("engineConnected", false)
                .put("voiceSafetyReady", VoiceSafetyGate(activity).canStart())
                .put("thermalStatus", thermal)
                .put("thermalLabel", thermalName)
                .put("availableMemoryMb", memory.availMem / (1024 * 1024))
                .put("lowMemory", memory.lowMemory)
                .put("lowRamDevice", manager.isLowRamDevice)
                .put("recommendedThreads", threadHint)
                .put("androidSdk", Build.VERSION.SDK_INT)
                .put("deviceModel", Build.MANUFACTURER + " " + Build.MODEL)
                .put("appVersion", activity.packageManager.getPackageInfo(activity.packageName, 0).versionName ?: "unknown")
                .toString()
        }
    }
}
