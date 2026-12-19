package com.realmelite.desktop

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val backgroundColor = Color.rgb(20, 25, 38)
    private val surfaceColor = Color.rgb(35, 43, 62)
    private val accentColor = Color.rgb(133, 169, 255)
    private lateinit var root: LinearLayout
    private lateinit var browser: WebView
    private lateinit var browserPanel: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        showDesktop()
    }

    private fun shape(color: Int, radius: Float = 20f) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius
    }

    private fun text(value: String, size: Float, color: Int = Color.WHITE) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
        setPadding(14, 10, 14, 10)
    }

    private fun button(value: String, onClick: () -> Unit) = text(value, 14f).apply {
        background = shape(surfaceColor, 18f)
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }

    private fun showDesktop() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 12, 18, 8)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(27, 45, 78), backgroundColor, Color.rgb(37, 33, 67))
            )
        }
        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }
        header.addView(text("●", 18f, accentColor))
        header.addView(text("REALME DESKTOP", 16f, Color.WHITE).apply {
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }, LinearLayout.LayoutParams(0, 54, 1f))
        header.addView(button("Wi-Fi  ·  Settings") { showQuickSettings() })
        root.addView(header)

        val welcome = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        welcome.addView(text("Good to see you", 30f).apply { setTypeface(null, Typeface.BOLD) })
        welcome.addView(text("Your phone, with room to work.", 15f, Color.LTGRAY))
        val search = EditText(this).apply {
            hint = "Search the web or enter an address"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            textSize = 16f
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(22, 0, 22, 0)
            background = shape(surfaceColor)
            setOnEditorActionListener { _, action, event ->
                if (action == EditorInfo.IME_ACTION_GO || event?.keyCode == KeyEvent.KEYCODE_ENTER) {
                    openBrowser(text.toString())
                    true
                } else false
            }
        }
        welcome.addView(search, LinearLayout.LayoutParams(-1, 58).apply {
            setMargins(36, 22, 36, 8)
        })
        val shortcuts = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }
        listOf("Google", "YouTube", "Gmail", "Drive").forEachIndexed { index, name ->
            val urls = listOf("https://google.com", "https://youtube.com", "https://mail.google.com", "https://drive.google.com")
            shortcuts.addView(button("●\n$name") { openBrowser(urls[index]) },
                LinearLayout.LayoutParams(110, 92).apply { setMargins(7, 8, 7, 8) })
        }
        welcome.addView(shortcuts)
        val appButton = button("All apps  ⠿") { showAppLauncher() }
        welcome.addView(appButton, LinearLayout.LayoutParams(-2, 48).apply { setMargins(0, 12, 0, 0) })
        root.addView(welcome, LinearLayout.LayoutParams(-1, 0, 1f))

        val taskbar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            setPadding(8, 5, 8, 5)
            background = shape(Color.rgb(29, 36, 53), 24f)
        }
        taskbar.addView(button("●") { showAppLauncher() })
        taskbar.addView(button("⌂  Home") { showDesktop() })
        taskbar.addView(button("🌐  Browser") { openBrowser("https://google.com") })
        taskbar.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        taskbar.addView(button("Quick settings  ▾") { showQuickSettings() })
        root.addView(taskbar, LinearLayout.LayoutParams(-1, 58))
        setContentView(root)
    }

    private fun showAppLauncher() {
        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        ).sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        apps.forEach { info ->
            val label = info.loadLabel(packageManager).toString()
            list.addView(button("▣   $label") {
                try {
                    startActivity(packageManager.getLaunchIntentForPackage(info.activityInfo.packageName))
                } catch (_: Exception) {
                    Toast.makeText(this, "Unable to open $label", Toast.LENGTH_SHORT).show()
                }
            }, LinearLayout.LayoutParams(-1, 52).apply { setMargins(4, 3, 4, 3) })
        }
        val scroll = ScrollView(this).apply { addView(list) }
        AlertDialog.Builder(this).setTitle("Apps").setView(scroll).setNegativeButton("Close", null).show()
    }

    private fun showQuickSettings() {
        val actions = arrayOf("Internet settings", "Bluetooth settings", "Display settings", "Sound settings", "Cast screen")
        val intents = arrayOf(
            Settings.ACTION_WIFI_SETTINGS,
            Settings.ACTION_BLUETOOTH_SETTINGS,
            Settings.ACTION_DISPLAY_SETTINGS,
            Settings.ACTION_SOUND_SETTINGS,
            Settings.ACTION_CAST_SETTINGS
        )
        AlertDialog.Builder(this)
            .setTitle("Quick settings")
            .setItems(actions) { _, index ->
                try {
                    startActivity(Intent(intents[index]))
                } catch (_: Exception) {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun openBrowser(value: String) {
        val destination = when {
            value.startsWith("https://") || value.startsWith("http://") -> value
            value.contains(".") && !value.contains(" ") -> "https://$value"
            else -> "https://www.google.com/search?q=" + Uri.encode(value)
        }
        if (::browserPanel.isInitialized) root.removeView(browserPanel)
        browserPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }
        val bar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            setPadding(8, 4, 8, 6)
        }
        bar.addView(button("← Desktop") { root.removeView(browserPanel) })
        bar.addView(button("↻") { browser.reload() })
        browserPanel.addView(bar)
        browser = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
        }
        browserPanel.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(browserPanel, LinearLayout.LayoutParams(-1, -1))
        browser.loadUrl(destination)
    }

    override fun onBackPressed() {
        if (::browser.isInitialized && browser.canGoBack()) browser.goBack() else showDesktop()
    }

    override fun onDestroy() {
        if (::browser.isInitialized) browser.destroy()
        super.onDestroy()
    }
}
