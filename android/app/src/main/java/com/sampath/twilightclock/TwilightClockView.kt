package com.sampath.twilightclock

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import java.util.Calendar

/** Full-screen live twilight clock. Redraws every second; tap toggles 12h / 24h. */
class TwilightClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var use24h: Boolean = false

    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            invalidate()
            handler.postDelayed(this, 1000)
        }
    }
    private val bg = Paint().apply { color = Color.rgb(6, 6, 8) }

    init {
        setOnClickListener {
            use24h = !use24h
            invalidate()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        handler.post(ticker)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(ticker)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)
        val margin = width * 0.03f
        val cardW = width - margin * 2
        val cardH = cardW * 0.775f
        val top = (height - cardH) / 2f
        canvas.save()
        canvas.translate(margin, top)
        TwilightRenderer.draw(
            canvas, cardW, cardH, Calendar.getInstance(), use24h,
            bg = PhotoStore.load(context), showSeconds = true
        )
        canvas.restore()
    }
}
