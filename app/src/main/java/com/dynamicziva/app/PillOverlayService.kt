package com.dynamicziva.app

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class PillOverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var pillView: View? = null
    private var hideWhenNoNotification = true
    private var currentWidth = 112
    private var currentHeight = 34
    private var currentTheme = "Klasik"
    private var latestTitle = ""
    private var latestText = ""
    private var latestApp = "Dynamic Ziva"

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SHOW -> {
                latestTitle = intent.getStringExtra(EXTRA_TITLE).orEmpty()
                latestText = intent.getStringExtra(EXTRA_TEXT).orEmpty()
                latestApp = intent.getStringExtra(EXTRA_APP) ?: "Notifikasi"
                showPill()
            }
            ACTION_HIDE -> if (hideWhenNoNotification) hidePill()
            else -> {
                currentWidth = intent?.getFloatExtra("width", 112f)?.toInt() ?: 112
                currentHeight = intent?.getFloatExtra("height", 34f)?.toInt() ?: 34
                currentTheme = intent?.getStringExtra("theme") ?: "Klasik"
                hideWhenNoNotification = intent?.getBooleanExtra("hideWhenNoNotification", true) ?: true
                showPill()
            }
        }
        return START_STICKY
    }

    private fun showPill() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        pillView?.let { windowManager?.removeView(it) }
        val bgColor = when (currentTheme) {
            "Neon Night" -> Color.rgb(30, 18, 48)
            "Crystal Glass" -> Color.rgb(65, 75, 86)
            "Merah Sinyal" -> Color.rgb(90, 22, 28)
            "Matcha" -> Color.rgb(45, 65, 48)
            "Vision Core" -> Color.rgb(18, 20, 24)
            else -> Color.BLACK
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 12, 24, 12)
            background = GradientDrawable().apply {
                setColor(bgColor)
                cornerRadius = 42f
            }
            isClickable = true
            setOnClickListener { hidePill() }
        }
        val title = TextView(this).apply {
            text = if (latestTitle.isBlank()) "Dynamic Ziva" else latestTitle
            setTextColor(Color.WHITE)
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            maxLines = 1
        }
        val body = TextView(this).apply {
            text = listOf(latestApp, latestText).filter { it.isNotBlank() }.joinToString(" · ")
            setTextColor(Color.LTGRAY)
            textSize = 11f
            maxLines = 2
        }
        card.addView(title)
        if (body.text.isNotBlank()) card.addView(body)
        val params = WindowManager.LayoutParams(
            if (latestTitle.isBlank()) currentWidth else maxOf(currentWidth, 220),
            if (latestTitle.isBlank()) currentHeight else WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 7
        }
        pillView = card
        try { windowManager?.addView(card, params) } catch (_: Exception) { pillView = null }
    }

    private fun hidePill() {
        pillView?.let { try { windowManager?.removeView(it) } catch (_: Exception) {} }
        pillView = null
    }

    override fun onDestroy() {
        hidePill()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_SHOW = "com.dynamicziva.app.SHOW_PILL"
        const val ACTION_HIDE = "com.dynamicziva.app.HIDE_PILL"
        const val EXTRA_TITLE = "notification_title"
        const val EXTRA_TEXT = "notification_text"
        const val EXTRA_APP = "notification_app"
    }
}
