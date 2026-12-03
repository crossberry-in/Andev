package `in`.crossberry.andev

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * In-app DevTools entry point.
 *
 * The first project scaffold exposes console output and documents the CDP state.
 * Full Elements/Network/Sources panels require Chromium's DevTools frontend plus
 * an in-process CDP transport; Android WebView does not provide that frontend API.
 */
class DeveloperToolsActivity : Activity() {
    private lateinit var consoleView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(20, 23, 29))
            setPadding(16, 16, 16, 16)
        }
        val heading = TextView(this).apply {
            text = "Andev Developer Tools"
            textSize = 21f
            setTextColor(Color.WHITE)
        }
        root.addView(heading)

        val status = TextView(this).apply {
            text = if (BuildConfig.DEBUG) {
                "WebView debugging is enabled. CDP target is available to desktop Chrome via adb."
            } else {
                "Developer Tools are disabled in release builds."
            }
            textSize = 13f
            setTextColor(Color.rgb(150, 190, 255))
            setPadding(0, 12, 0, 12)
        }
        root.addView(status)

        val limitation = TextView(this).apply {
            text = "Full embedded Chrome DevTools (Elements, Network, Sources and debugger) " +
                "is not connected yet. It requires Chromium's DevTools frontend and a CDP " +
                "transport integrated into the browser engine. This screen does not pretend " +
                "to be the full Chrome DevTools frontend."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 4, 0, 16)
        }
        root.addView(limitation)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(Button(this).apply {
            text = "Refresh console"
            setOnClickListener { refreshConsole() }
        })
        row.addView(Button(this).apply {
            text = "Clear"
            setOnClickListener {
                DevToolsLogStore.clear()
                refreshConsole()
            }
        })
        root.addView(row)

        consoleView = TextView(this).apply {
            textSize = 12f
            typeface = android.graphics.Typeface.MONOSPACE
            setTextColor(Color.rgb(220, 225, 235))
            setPadding(0, 12, 0, 12)
            text = "Console output will appear here."
        }
        val scroll = ScrollView(this).apply { addView(consoleView) }
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        root.addView(Button(this).apply {
            text = "Remote inspect setup"
            setOnClickListener {
                android.widget.Toast.makeText(
                    this@DeveloperToolsActivity,
                    "Connect with USB debugging, then open chrome://inspect on desktop Chrome.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        })
        setContentView(root)
        refreshConsole()
    }

    override fun onResume() {
        super.onResume()
        if (::consoleView.isInitialized) refreshConsole()
    }

    private fun refreshConsole() {
        val lines = DevToolsLogStore.snapshot()
        consoleView.text = if (lines.isEmpty()) {
            "No console messages captured yet."
        } else lines.joinToString("\n")
    }
}
