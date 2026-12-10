package com.nexus.virtualstudio

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val background = Color.rgb(9, 12, 22)
    private val panel = Color.rgb(20, 26, 42)
    private val accent = Color.rgb(91, 160, 235)
    private val muted = Color.rgb(157, 170, 193)
    private val white = Color.rgb(240, 245, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        window.decorView.systemUiVisibility = 0

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(26), dp(22), dp(28))
            setBackgroundColor(this@MainActivity.background)
        }

        page.addView(label("NEXUS  /  STUDIO", 12, accent, true))
        page.addView(space(14))
        page.addView(label("Your creative system.", 29, white, true))
        page.addView(space(8))
        page.addView(label("A unified workspace for virtual media and live production.", 15, muted))
        page.addView(space(24))

        val status = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            setBackgroundColor(this@MainActivity.panel)
        }
        status.addView(label("SYSTEM STATUS", 11, accent, true))
        status.addView(space(8))
        status.addView(label("CONTROL CENTER ONLINE", 17, white, true))
        status.addView(space(5))
        status.addView(label("Foundation build  •  v0.1.0", 13, muted))
        page.addView(status, matchWrap())
        page.addView(space(22))

        page.addView(label("WORKSPACES", 12, muted, true))
        page.addView(space(10))
        addCard(page, "01", "Virtual Environment", "App isolation and compatibility layer.", "IN DEVELOPMENT")
        addCard(page, "02", "Media Engine", "Manage media sources and processing tools.", "PLANNED")
        addCard(page, "03", "Camera Routing", "Route supported media sources into compatible apps.", "RESEARCH")
        addCard(page, "04", "Live Studio", "Prepare scenes and streaming output.", "PLANNED")

        page.addView(space(18))
        page.addView(label("Nexus is being built in stages. Camera routing depends on Android and app-level compatibility; this foundation does not yet replace a device camera.", 12, muted))
        page.addView(space(20))
        page.addView(label("NEXUS VIRTUAL STUDIO  •  BUILT FOR ANDROID", 10, muted, true))

        val scroll = ScrollView(this).apply {
            setBackgroundColor(this@MainActivity.background)
            isFillViewport = true
            addView(page)
        }
        setContentView(scroll)
    }

    private fun addCard(parent: LinearLayout, number: String, title: String, description: String, state: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(16), dp(17), dp(16))
            setBackgroundColor(this@MainActivity.panel)
        }
        card.addView(label("$number   /   $state", 10, accent, true))
        card.addView(space(8))
        card.addView(label(title, 19, white, true))
        card.addView(space(5))
        card.addView(label(description, 13, muted))
        parent.addView(card, matchWrap())
        parent.addView(space(10))
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.START
            setLineSpacing(dp(2).toFloat(), 1f)
        }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
