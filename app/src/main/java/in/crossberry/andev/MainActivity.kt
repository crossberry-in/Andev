package `in`.crossberry.andev

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var address: EditText
    private lateinit var pageTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Android's WebView exposes its CDP target to desktop Chrome when enabled.
        // Keep this enabled only in debug builds; never expose the inspector in release.
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(8), dp(8), dp(8))
            setBackgroundColor(Color.rgb(247, 248, 250))
        }

        val brand = TextView(this).apply {
            text = "A"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(36, 99, 235), 12)
        }
        toolbar.addView(brand, LinearLayout.LayoutParams(dp(38), dp(38)))

        address = EditText(this).apply {
            hint = "Search or enter URL"
            textSize = 15f
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(dp(12), 0, dp(8), 0)
            background = rounded(Color.WHITE, 18)
            setTextColor(Color.rgb(25, 30, 40))
            setHintTextColor(Color.GRAY)
        }
        toolbar.addView(address, LinearLayout.LayoutParams(0, dp(42), 1f).apply {
            leftMargin = dp(9)
            rightMargin = dp(5)
        })
        address.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                loadAddress(address.text.toString())
                true
            } else false
        }

        val menuButton = ImageButton(this).apply {
            contentDescription = "More options"
            setImageResource(android.R.drawable.ic_menu_more)
            setBackgroundColor(Color.TRANSPARENT)
            setColorFilter(Color.DKGRAY)
            setOnClickListener { showMenu(it) }
        }
        toolbar.addView(menuButton, LinearLayout.LayoutParams(dp(42), dp(42)))
        root.addView(toolbar)

        pageTitle = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.DKGRAY)
            setPadding(dp(14), dp(4), dp(14), dp(4))
            maxLines = 1
        }
        root.addView(pageTitle)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean = false

                override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                    address.setText(url)
                    pageTitle.text = "Loading…"
                }

                override fun onPageFinished(view: WebView, url: String) {
                    address.setText(url)
                    pageTitle.text = view.title ?: url
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                    DevToolsLogStore.add(
                        "[${message.messageLevel()}] ${message.message()} " +
                            "(${message.sourceId()}:${message.lineNumber()})"
                    )
                    return true
                }
            }
        }
        root.addView(webView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
        if (savedInstanceState == null) {
            loadAddress("https://www.google.com")
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    private fun showMenu(anchor: View) {
        PopupMenu(this, anchor).apply {
            menu.add("New tab").setOnMenuItemClickListener {
                loadAddress("https://www.google.com")
                true
            }
            menu.add("Reload").setOnMenuItemClickListener {
                webView.reload()
                true
            }
            menu.add("Share page").setOnMenuItemClickListener {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, webView.url ?: "")
                }
                startActivity(Intent.createChooser(send, "Share page"))
                true
            }
            menu.add("Developer Tools").setOnMenuItemClickListener {
                startActivity(Intent(this@MainActivity, DeveloperToolsActivity::class.java))
                true
            }
            show()
        }
    }

    private fun loadAddress(input: String) {
        val value = input.trim()
        if (value.isEmpty()) return
        val url = when {
            value.startsWith("https://", true) || value.startsWith("http://", true) -> value
            value.contains(" ") || !value.contains(".") -> {
                "https://www.google.com/search?q=" + android.net.Uri.encode(value)
            }
            else -> "https://$value"
        }
        webView.loadUrl(url)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radiusDp: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }
}
