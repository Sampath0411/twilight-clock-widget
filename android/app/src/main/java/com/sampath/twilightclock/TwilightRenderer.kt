package com.sampath.twilightclock

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

/** Draws the twilight clock scene (sky, moon, bougainvillea, time, date) onto any canvas. */
object TwilightRenderer {

    private val cream = Color.rgb(253, 243, 216)
    private val serif = Typeface.create("serif", Typeface.BOLD)
    private val script = Typeface.create("cursive", Typeface.BOLD)

    fun renderBitmap(width: Int, height: Int, use24h: Boolean = false, bg: Bitmap? = null): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        draw(Canvas(bmp), width.toFloat(), height.toFloat(), Calendar.getInstance(), use24h, bg = bg)
        return bmp
    }

    fun draw(canvas: Canvas, w: Float, h: Float, now: Calendar, use24h: Boolean, bg: Bitmap? = null, showSeconds: Boolean = false) {
        val u = w / 1000f // unit scale, design is authored on a 1000-wide canvas

        // Rounded frame + sky gradient
        val frame = RectF(0f, 0f, w, h)
        val clip = Path().apply { addRoundRect(frame, 52f * u * 2, 52f * u * 2, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clip)
        val sky = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h,
                intArrayOf(
                    Color.rgb(38, 43, 77), Color.rgb(61, 53, 96), Color.rgb(110, 74, 104),
                    Color.rgb(168, 90, 104), Color.rgb(221, 127, 92), Color.rgb(242, 163, 94)
                ),
                floatArrayOf(0f, 0.26f, 0.46f, 0.62f, 0.80f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        if (bg != null) drawPhotoCover(canvas, bg, frame)
        if (bg != null) sky.alpha = 165
        canvas.drawRect(frame, sky)

        drawClouds(canvas, w, h, u)
        drawMoon(canvas, w, u)
        drawSparkle(canvas, w * 0.335f, h * 0.16f, 26f * u * 2)
        drawSparkle(canvas, w * 0.625f, h * 0.615f, 21f * u * 2)
        drawSwoosh(canvas, w, h)
        drawBranch(canvas, w, h, u)
        drawRoof(canvas, w, h)
        drawClock(canvas, w, h, now, use24h, u, showSeconds)
        canvas.restore()
    }

    /** Centre-crop a photo to fill the frame (like a wallpaper). */
    private fun drawPhotoCover(canvas: Canvas, bg: Bitmap, frame: RectF) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val scale = maxOf(frame.width() / bg.width, frame.height() / bg.height)
        val dw = bg.width * scale
        val dh = bg.height * scale
        val left = frame.left + (frame.width() - dw) / 2f
        val top = frame.top + (frame.height() - dh) / 2f
        canvas.drawBitmap(bg, null, RectF(left, top, left + dw, top + dh), paint)
    }

    private fun drawClouds(canvas: Canvas, w: Float, h: Float, u: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        fun cloud(cx: Float, cy: Float, rw: Float, rh: Float, color: Int, alpha: Int) {
            p.color = color; p.alpha = alpha
            canvas.drawOval(RectF(cx - rw, cy - rh, cx + rw, cy + rh), p)
        }
        cloud(w * 0.20f, h * 0.22f, w * 0.24f, h * 0.055f, Color.rgb(201, 111, 131), 130)
        cloud(w * 0.78f, h * 0.36f, w * 0.27f, h * 0.065f, Color.rgb(215, 126, 116), 130)
        cloud(w * 0.52f, h * 0.86f, w * 0.31f, h * 0.075f, Color.rgb(240, 145, 95), 170)
        cloud(w * 0.82f, h * 0.68f, w * 0.19f, h * 0.05f, Color.rgb(229, 138, 114), 140)
        cloud(w * 0.22f, h * 0.50f, w * 0.17f, h * 0.045f, Color.rgb(180, 95, 116), 120)
        cloud(w * 0.44f, h * 0.97f, w * 0.36f, h * 0.06f, Color.rgb(247, 178, 103), 150)
        @Suppress("UNUSED_EXPRESSION") u
    }

    private fun drawMoon(canvas: Canvas, w: Float, u: Float) {
        val cx = w * 0.815f; val cy = 120f * u * 2; val r = 52f * u * 2
        canvas.saveLayer(RectF(cx - r * 1.4f, cy - r * 1.4f, cx + r * 1.4f, cy + r * 1.4f), null)
        val moon = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(247, 227, 176) }
        canvas.drawCircle(cx, cy, r, moon)
        val cut = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
        }
        canvas.drawCircle(cx + r * 0.42f, cy - r * 0.28f, r * 0.86f, cut)
        canvas.restore()
    }

    private fun drawSparkle(canvas: Canvas, cx: Float, cy: Float, s: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cream; style = Paint.Style.FILL }
        val path = Path().apply {
            moveTo(cx, cy - s); lineTo(cx + s * 0.16f, cy - s * 0.16f); lineTo(cx + s, cy)
            lineTo(cx + s * 0.16f, cy + s * 0.16f); lineTo(cx, cy + s)
            lineTo(cx - s * 0.16f, cy + s * 0.16f); lineTo(cx - s, cy)
            lineTo(cx - s * 0.16f, cy - s * 0.16f); close()
        }
        canvas.drawPath(path, p)
    }

    private fun drawSwoosh(canvas: Canvas, w: Float, h: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cream; alpha = 225; style = Paint.Style.STROKE
            strokeWidth = w * 0.004f; strokeCap = Paint.Cap.ROUND
        }
        val path = Path().apply {
            moveTo(w * 0.335f, h * 0.66f)
            cubicTo(w * 0.30f, h * 0.76f, w * 0.44f, h * 0.80f, w * 0.55f, h * 0.70f)
            cubicTo(w * 0.70f, h * 0.57f, w * 0.76f, h * 0.30f, w * 0.715f, h * 0.20f)
            cubicTo(w * 0.69f, h * 0.13f, w * 0.58f, h * 0.17f, w * 0.545f, h * 0.26f)
        }
        canvas.drawPath(path, p)
    }

    private fun drawBranch(canvas: Canvas, w: Float, h: Float, u: Float) {
        val dark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(29, 20, 32); style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        dark.strokeWidth = 15f * u * 2
        val trunk = Path().apply {
            moveTo(-10f, h * 0.06f)
            cubicTo(w * 0.07f, h * 0.09f, w * 0.10f, h * 0.22f, w * 0.125f, h * 0.36f)
            cubicTo(w * 0.15f, h * 0.52f, w * 0.13f, h * 0.66f, w * 0.20f, h * 0.82f)
        }
        canvas.drawPath(trunk, dark)
        dark.strokeWidth = 9f * u * 2
        val limb = Path().apply {
            moveTo(w * 0.03f, h * 0.30f)
            cubicTo(w * 0.09f, h * 0.32f, w * 0.13f, h * 0.40f, w * 0.16f, h * 0.50f)
        }
        canvas.drawPath(limb, dark)

        // Leaves + bougainvillea flowers, deterministic scatter along the branch
        val leaf = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(36, 26, 38) }
        val flowerColors = intArrayOf(
            Color.rgb(164, 19, 60), Color.rgb(194, 24, 71),
            Color.rgb(142, 14, 53), Color.rgb(214, 51, 108)
        )
        val flower = Paint(Paint.ANTI_ALIAS_FLAG)
        val clusters = arrayOf(
            floatArrayOf(0.035f, 0.20f), floatArrayOf(0.075f, 0.26f), floatArrayOf(0.115f, 0.34f),
            floatArrayOf(0.055f, 0.44f), floatArrayOf(0.10f, 0.53f), floatArrayOf(0.14f, 0.61f),
            floatArrayOf(0.08f, 0.68f), floatArrayOf(0.13f, 0.75f), floatArrayOf(0.175f, 0.79f)
        )
        var seed = 7
        fun rand(range: Float): Float {
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            return (seed / 0x7fffffff.toFloat() - 0.5f) * 2f * range
        }
        for ((ci, cluster) in clusters.withIndex()) {
            val fx = cluster[0]; val fy = cluster[1]
            val cx = w * fx; val cy = h * fy
            for (i in 0 until 4) {
                canvas.save()
                canvas.translate(cx + rand(w * 0.02f), cy + rand(h * 0.02f))
                canvas.rotate(rand(50f))
                canvas.drawOval(RectF(-11f * u * 2, -4.5f * u * 2, 11f * u * 2, 4.5f * u * 2), leaf)
                canvas.restore()
            }
            for (i in 0 until 7) {
                flower.color = flowerColors[(i + ci) % flowerColors.size]
                canvas.drawCircle(cx + rand(w * 0.022f), cy + rand(h * 0.022f), (5f + (rand(4f) + 4f)) * u * 2, flower)
            }
        }
        @Suppress("UNUSED_EXPRESSION") cos(0.0); @Suppress("UNUSED_EXPRESSION") sin(0.0)
    }

    private fun drawRoof(canvas: Canvas, w: Float, h: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(239, 233, 228) }
        val roof = Path().apply {
            moveTo(0f, h * 0.885f); lineTo(w * 0.37f, h * 0.885f); lineTo(w * 0.42f, h * 0.925f)
            lineTo(w * 0.42f, h); lineTo(0f, h); close()
        }
        canvas.drawPath(roof, p)
        val win = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(43, 35, 48) }
        canvas.drawRect(RectF(w * 0.315f, h * 0.925f, w * 0.42f, h), win)
    }

    private fun drawClock(canvas: Canvas, w: Float, h: Float, now: Calendar, use24h: Boolean, u: Float, showSeconds: Boolean = false) {
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cream; typeface = serif }
        var hour = now.get(Calendar.HOUR_OF_DAY)
        val ampm = if (hour >= 12) "PM" else "AM"
        if (!use24h) hour = if (hour % 12 == 0) 12 else hour % 12

        text.textSize = w * 0.205f
        val hourStr = hour.toString().padStart(2, '0')
        canvas.drawText(hourStr, w * 0.315f, h * 0.415f, text)

        if (!use24h) {
            val ap = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = cream; typeface = script; textSize = w * 0.05f
            }
            canvas.drawText(ampm, w * 0.615f, h * 0.35f, ap)
        }

        text.textSize = w * 0.185f
        val minStr = now.get(Calendar.MINUTE).toString().padStart(2, '0')
        canvas.drawText(minStr, w * 0.435f, h * 0.685f, text)

        if (showSeconds) {
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = cream; typeface = script; textSize = w * 0.045f; alpha = 210
            }
            val secStr = ":" + now.get(Calendar.SECOND).toString().padStart(2, '0')
            canvas.drawText(secStr, w * 0.435f + text.measureText(minStr) + w * 0.012f, h * 0.685f, sp)
        }

        // Date, right side — "Sat, Dec 06" + line / heart / line
        val days = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val months = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val dateStr = "${days[now.get(Calendar.DAY_OF_WEEK) - 1]}, ${months[now.get(Calendar.MONTH)]} " +
            now.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
        val dp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cream; typeface = script; textSize = w * 0.048f
        }
        val dateW = dp.measureText(dateStr)
        val dx = w * 0.965f - dateW
        val dy = h * 0.615f
        canvas.drawText(dateStr, dx, dy, dp)

        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cream; style = Paint.Style.STROKE; strokeWidth = 2.2f * u * 2; strokeCap = Paint.Cap.ROUND
        }
        val ly = dy + h * 0.035f
        val heartCx = dx + dateW / 2f
        canvas.drawLine(dx + w * 0.01f, ly, heartCx - w * 0.022f, ly, line)
        canvas.drawLine(heartCx + w * 0.022f, ly, dx + dateW - w * 0.01f, ly, line)
        drawHeart(canvas, heartCx, ly, w * 0.013f, line)
    }

    private fun drawHeart(canvas: Canvas, cx: Float, cy: Float, s: Float, paint: Paint) {
        val p = Path().apply {
            moveTo(cx, cy + s * 0.85f)
            cubicTo(cx - s * 1.5f, cy, cx - s * 0.9f, cy - s * 1.1f, cx, cy - s * 0.35f)
            cubicTo(cx + s * 0.9f, cy - s * 1.1f, cx + s * 1.5f, cy, cx, cy + s * 0.85f)
        }
        canvas.drawPath(p, paint)
    }
}
