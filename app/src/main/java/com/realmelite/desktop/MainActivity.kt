package com.realmelite.desktop

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import android.provider.Settings
import android.net.Uri

class MainActivity : Activity() {
    private lateinit var browser: WebView
    private lateinit var address: EditText
    private lateinit var status: TextView
    private val bg = Color.rgb(16, 19, 27)
    private val panel = Color.rgb(29, 34, 47)
    private val accent = Color.rgb(124, 156, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildDesktop()
        browser.loadUrl("https://www.google.com")
    }

    private fun rounded(color: Int, radius: Float = 18f): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = radius }

    private fun label(text: String, size: Float = 14f, color: Int = Color.WHITE): TextView =
        TextView(this).apply { this.text = text; textSize = size; setTextColor(color); gravity = Gravity.CENTER; setPadding(12, 8, 12, 8) }

    private fun action(text: String, onClick: () -> Unit): TextView = label(text, 15f).apply {
        background = rounded(panel, 14f)
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
        minWidth = 42
    }

    private fun buildDesktop() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(10, 8, 10, 8) }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(4, 2, 4, 8) }
        val brand = label("REALME DESKTOP", 13f, accent).apply { setTypeface(null, Typeface.BOLD) }
        top.addView(brand, LinearLayout.LayoutParams(-2, 44))
        top.addView(action("‹") { if (browser.canGoBack()) browser.goBack() })
        top.addView(action("›") { if (browser.canGoForward()) browser.goForward() })
        top.addView(action("↻") { browser.reload() })
        address = EditText(this).apply {
            setSingleLine(true); textSize = 14f; setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY)
            hint = "Search or enter website address"; setPadding(16, 0, 16, 0); background = rounded(panel, 16f)
            imeOptions = EditorInfo.IME_ACTION_GO
            setOnEditorActionListener { _, actionId, event ->
                if (actionId == EditorInfo.IME_ACTION_GO || event?.keyCode == KeyEvent.KEYCODE_ENTER) { navigate(text.toString()); true } else false
            }
        }
        top.addView(address, LinearLayout.LayoutParams(0, 44, 1f).apply { setMargins(8, 0, 8, 0) })
        top.addView(action("＋") { browser.loadUrl("https://www.google.com") })
        root.addView(top)

        browser = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            settings.setSupportZoom(true)
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.userAgentString = settings.userAgentString.replace("; wv", "")
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
                override fun onPageFinished(view: WebView?, url: String?) {
                    address.setText(url ?: "")
                    status.text = "Ready  •  ${url?.substringAfter("//")?.substringBefore("/") ?: "Browser"}"
                }
            }
        }
        root.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f))

        val dock = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(4, 8, 4, 0) }
        dock.addView(action("⌂ Home") { browser.loadUrl("https://www.google.com") })
        dock.addView(action("▶ YouTube") { browser.loadUrl("https://www.youtube.com") })
        dock.addView(action("✉ Gmail") { browser.loadUrl("https://mail.google.com") })
        dock.addView(action("＋ New tab") { browser.loadUrl("https://www.google.com") })
        dock.addView(action("Cast help") { openCastSettings() })
        status = label("Ready  •  Realme Lite Desktop", 11f, Color.LTGRAY).apply { gravity = Gravity.CENTER_VERTICAL }
        dock.addView(status, LinearLayout.LayoutParams(0, 40, 1f))
        root.addView(dock)
        setContentView(root)
    }

    private fun navigate(raw: String) {
        val value = raw.trim()
        if (value.isEmpty()) return
        val url = when {
            value.startsWith("https://") || value.startsWith("http://") -> value
            value.contains(".") && !value.contains(" ") -> "https://$value"
            else -> "https://www.google.com/search?q=" + Uri.encode(value)
        }
        browser.loadUrl(url)
        browser.clearFocus()
    }

    private fun openCastSettings() {
        try {
            startActivity(Intent(Settings.ACTION_CAST_SETTINGS))
        } catch (_: Exception) {
            Toast.makeText(this, "Open Settings and search for Screencast / Cast to connect your Realme TV.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onBackPressed() {
        if (::browser.isInitialized && browser.canGoBack()) browser.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::browser.isInitialized) browser.destroy()
        super.onDestroy()
    }
}