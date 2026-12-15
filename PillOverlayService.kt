package com.pulseisland

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager

class PillOverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var pill: View? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!android.provider.Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        removePill()
        val prefs = getSharedPreferences("pill", Context.MODE_PRIVATE)
        val width = prefs.getFloat("width", 120f).toInt()
        val height = prefs.getFloat("height", 34f).toInt()
        val x = prefs.getFloat("x", 0f).toInt()
        val y = prefs.getFloat("y", 70f).toInt()

        val view = View(this)
        val shape = GradientDrawable().apply {
            setColor(Color.BLACK)
            cornerRadius = height.toFloat() / 2f
        }
        view.background = shape

        val params = WindowManager.LayoutParams(
            width, height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = x
            y = y
        }
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        pill = view
        windowManager?.addView(view, params)
        return START_STICKY
    }

    private fun removePill() {
        pill?.let { view ->
            try { windowManager?.removeView(view) } catch (_: Exception) {}
        }
        pill = null
    }

    override fun onDestroy() {
        removePill()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
