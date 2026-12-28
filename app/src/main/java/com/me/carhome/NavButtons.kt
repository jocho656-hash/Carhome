package com.me.carhome

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

/** Small floating Back / Car Home buttons, shown only while another app is in front. */
class NavButtons : AccessibilityService() {
    companion object {
        var running: NavButtons? = null
        var homeInFront = false
            set(v) { field = v; running?.refresh() }
    }

    private var bar: View? = null

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onServiceConnected() {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val d = resources.displayMetrics.density
        fun px(v: Int) = (v * d).toInt()
        val prefs = getSharedPreferences("nav", Context.MODE_PRIVATE)
        val lp = WindowManager.LayoutParams(px(122), px(54), WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.END
            x = prefs.getInt("x", px(12)); y = prefs.getInt("y", px(8))
        }
        val view = object : View(this) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            override fun onDraw(c: Canvas) {
                c.scale(d, d)
                val box = RectF(1f, 1f, 121f, 53f)
                p.style = Paint.Style.FILL; p.color = 0xE6151A22.toInt(); c.drawRoundRect(box, 26f, 26f, p)
                p.style = Paint.Style.STROKE; p.strokeWidth = 1.5f; p.color = 0xFFFF9D3C.toInt(); c.drawRoundRect(box, 26f, 26f, p)
                p.style = Paint.Style.FILL; p.color = 0xFF777777.toInt(); c.drawRoundRect(RectF(9f, 14f, 14f, 40f), 3f, 3f, p)
                p.color = 0xFF2B3240.toInt(); c.drawCircle(45f, 27f, 22f, p)
                p.color = 0xFFFF9D3C.toInt(); c.drawCircle(94f, 27f, 22f, p)
                p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.ROUND; p.strokeJoin = Paint.Join.ROUND
                p.strokeWidth = 3.5f; p.color = -1
                c.drawPath(Path().apply { moveTo(49f, 18f); lineTo(40f, 27f); lineTo(49f, 36f) }, p)
                p.strokeWidth = 3f; p.color = 0xFF111111.toInt()
                c.drawPath(Path().apply {
                    moveTo(83f, 27f); lineTo(94f, 17f); lineTo(105f, 27f)
                    moveTo(86f, 25f); lineTo(86f, 37f); lineTo(102f, 37f); lineTo(102f, 25f)
                }, p)
            }
        }
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0; var moved = false
        view.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { downX = e.rawX; downY = e.rawY; startX = lp.x; startY = lp.y; moved = false }
                MotionEvent.ACTION_MOVE -> {
                    // dragging anywhere on the pill moves it; a small wobble still counts as a tap
                    if (Math.hypot((e.rawX - downX).toDouble(), (e.rawY - downY).toDouble()) > 16 * d) moved = true
                    if (moved) {
                        lp.x = maxOf(0, startX - (e.rawX - downX).toInt()); lp.y = maxOf(0, startY + (e.rawY - downY).toInt())
                        wm.updateViewLayout(v, lp)
                    }
                }
                MotionEvent.ACTION_UP ->
                    if (moved) prefs.edit().putInt("x", lp.x).putInt("y", lp.y).apply()
                    else if (e.x > 69 * d) goHome()
                    else if (e.x > 20 * d) performGlobalAction(GLOBAL_ACTION_BACK)
            }
            true
        }
        wm.addView(view, lp)
        bar = view
        running = this
        refresh()
    }

    fun refresh() { bar?.visibility = if (homeInFront) View.GONE else View.VISIBLE }

    private fun goHome() {
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    override fun onDestroy() {
        bar?.let { (getSystemService(Context.WINDOW_SERVICE) as WindowManager).removeView(it) }
        bar = null; running = null
        super.onDestroy()
    }
}
