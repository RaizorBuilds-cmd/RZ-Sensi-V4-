package com.example.overlay

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.example.model.CrosshairConfig
import com.example.model.CrosshairPreset

class CrosshairOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: CrosshairView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            removeOverlay()
            stopSelf()
            return START_NOT_STICKY
        }

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        val config = readConfigFromIntent(intent)
        if (!config.enabled || config.hidden) {
            removeOverlay()
            if (!config.enabled) stopSelf()
            return START_NOT_STICKY
        }

        showOrUpdateOverlay(config)
        return START_STICKY
    }

    private fun showOrUpdateOverlay(config: CrosshairConfig) {
        val wm = windowManager ?: return
        val density = resources.displayMetrics.density
        val boxPx = ((config.sizeDp + 24f) * density).toInt().coerceAtLeast(64)
        val offsetXPx = (config.offsetXDp * density).toInt()
        val offsetYPx = (config.offsetYDp * density).toInt()

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = layoutParams ?: WindowManager.LayoutParams(
            boxPx,
            boxPx,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.CENTER
        }

        params.width = boxPx
        params.height = boxPx
        params.x = offsetXPx
        params.y = offsetYPx
        layoutParams = params

        val view = overlayView ?: CrosshairView(this)
        view.updateConfig(config)

        try {
            if (overlayView == null) {
                wm.addView(view, params)
                overlayView = view
            } else {
                wm.updateViewLayout(view, params)
            }
        } catch (_: Throwable) {
            removeOverlay()
            stopSelf()
        }
    }

    private fun removeOverlay() {
        val view = overlayView ?: return
        try {
            windowManager?.removeView(view)
        } catch (_: Throwable) {
        }
        overlayView = null
    }

    override fun onDestroy() {
        removeOverlay()
        super.onDestroy()
    }

    private class CrosshairView(context: Context) : View(context) {
        private var config: CrosshairConfig = CrosshairConfig()
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        fun updateConfig(next: CrosshairConfig) {
            config = next
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val density = resources.displayMetrics.density
            val cx = width / 2f
            val cy = height / 2f
            val radius = (config.sizeDp * density) / 2f
            val strokePx = (config.strokeWidthDp * density).coerceAtLeast(1.5f)
            val alphaInt = (config.opacity.coerceIn(0.15f, 1f) * 255).toInt()
            val argb = config.colorArgb.toInt()

            paint.color = argb
            paint.alpha = alphaInt
            paint.strokeWidth = strokePx

            dotPaint.color = argb
            dotPaint.alpha = alphaInt

            val gap = (radius * 0.28f).coerceAtLeast(4f)
            when (config.preset) {
                CrosshairPreset.DOT -> {
                    canvas.drawCircle(cx, cy, (strokePx * 1.45f).coerceAtLeast(4f), dotPaint)
                }
                CrosshairPreset.CROSS -> {
                    canvas.drawLine(cx - radius, cy, cx - gap, cy, paint)
                    canvas.drawLine(cx + gap, cy, cx + radius, cy, paint)
                    canvas.drawLine(cx, cy - radius, cx, cy - gap, paint)
                    canvas.drawLine(cx, cy + gap, cx, cy + radius, paint)
                }
                CrosshairPreset.CIRCLE_DOT -> {
                    canvas.drawCircle(cx, cy, radius * 0.72f, paint)
                    canvas.drawCircle(cx, cy, (strokePx * 1.15f).coerceAtLeast(3.5f), dotPaint)
                }
                CrosshairPreset.T_SHAPE -> {
                    canvas.drawLine(cx - radius, cy, cx - gap, cy, paint)
                    canvas.drawLine(cx + gap, cy, cx + radius, cy, paint)
                    canvas.drawLine(cx, cy + gap, cx, cy + radius, paint)
                    canvas.drawCircle(cx, cy, (strokePx * 0.9f).coerceAtLeast(2.5f), dotPaint)
                }
            }
        }
    }

    companion object {
        const val ACTION_UPDATE = "com.example.overlay.ACTION_UPDATE"
        const val ACTION_STOP = "com.example.overlay.ACTION_STOP"

        private const val EXTRA_ENABLED = "enabled"
        private const val EXTRA_HIDDEN = "hidden"
        private const val EXTRA_LOCKED = "locked"
        private const val EXTRA_PRESET = "preset"
        private const val EXTRA_SIZE = "size"
        private const val EXTRA_STROKE = "stroke"
        private const val EXTRA_COLOR = "color"
        private const val EXTRA_OPACITY = "opacity"
        private const val EXTRA_OFFSET_X = "offset_x"
        private const val EXTRA_OFFSET_Y = "offset_y"

        fun applyConfig(context: Context, config: CrosshairConfig) {
            if (!config.enabled) {
                stop(context)
                return
            }
            if (!Settings.canDrawOverlays(context)) return
            val intent = Intent(context, CrosshairOverlayService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_ENABLED, config.enabled)
                putExtra(EXTRA_HIDDEN, config.hidden)
                putExtra(EXTRA_LOCKED, config.locked)
                putExtra(EXTRA_PRESET, config.preset.name)
                putExtra(EXTRA_SIZE, config.sizeDp)
                putExtra(EXTRA_STROKE, config.strokeWidthDp)
                putExtra(EXTRA_COLOR, config.colorArgb)
                putExtra(EXTRA_OPACITY, config.opacity)
                putExtra(EXTRA_OFFSET_X, config.offsetXDp)
                putExtra(EXTRA_OFFSET_Y, config.offsetYDp)
            }
            try {
                context.startService(intent)
            } catch (_: Throwable) {
            }
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, CrosshairOverlayService::class.java))
            } catch (_: Throwable) {
            }
        }

        private fun readConfigFromIntent(intent: Intent?): CrosshairConfig {
            if (intent == null) return CrosshairConfig()
            val presetName = intent.getStringExtra(EXTRA_PRESET) ?: CrosshairPreset.CIRCLE_DOT.name
            val preset = runCatching { CrosshairPreset.valueOf(presetName) }.getOrDefault(CrosshairPreset.CIRCLE_DOT)
            return CrosshairConfig(
                enabled = intent.getBooleanExtra(EXTRA_ENABLED, false),
                hidden = intent.getBooleanExtra(EXTRA_HIDDEN, false),
                locked = intent.getBooleanExtra(EXTRA_LOCKED, false),
                preset = preset,
                sizeDp = intent.getFloatExtra(EXTRA_SIZE, 26f),
                strokeWidthDp = intent.getFloatExtra(EXTRA_STROKE, 2.2f),
                colorArgb = intent.getLongExtra(EXTRA_COLOR, 0xFF63D2FFL),
                opacity = intent.getFloatExtra(EXTRA_OPACITY, 0.9f),
                offsetXDp = intent.getFloatExtra(EXTRA_OFFSET_X, 0f),
                offsetYDp = intent.getFloatExtra(EXTRA_OFFSET_Y, 0f),
            )
        }
    }
}
