package com.nda.countdown

import android.content.Context
import android.graphics.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

object Countdown {
    // Change these two dates if you ever need to
    val START: LocalDate = LocalDate.of(2026, 12, 10)
    val EXAM: LocalDate = LocalDate.of(2027, 9, 19)

    fun render(ctx: Context, w: Int, h: Int): Bitmap {
        val today = LocalDate.now()
        val total = (ChronoUnit.DAYS.between(START, EXAM) + 1).toInt()
        val passed = ChronoUnit.DAYS.between(START, today).toInt().coerceIn(0, total - 1)
        val left = ChronoUnit.DAYS.between(today, EXAM).toInt().coerceAtLeast(0)
        val u = w / 1080f
        val v = h / 2400f

        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        ctx.assets.open("bg.jpg").use { BitmapFactory.decodeStream(it) }.let { bg ->
            val s = max(w / bg.width.toFloat(), h / bg.height.toFloat())
            val dw = bg.width * s
            val dh = bg.height * s
            c.drawBitmap(bg, null, RectF((w - dw) / 2, (h - dh) / 2, (w + dw) / 2, (h + dh) / 2), Paint(Paint.FILTER_BITMAP_FLAG))
            bg.recycle()
        }

        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        // faint watermark
        p.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        p.textSize = 150 * u
        p.color = Color.argb(22, 233, 239, 228)
        p.textAlign = Paint.Align.CENTER
        c.drawText("NDA", w / 2f, 2100 * v, p)
        c.drawText("Academy", w / 2f, 2250 * v, p)

        // texts
        p.textAlign = Paint.Align.LEFT
        p.typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        p.textSize = 150 * u
        p.color = Color.rgb(233, 239, 228)
        c.drawText("$left days", 90 * u, 470 * v, p)
        p.typeface = Typeface.DEFAULT
        p.textSize = 40 * u
        p.color = Color.rgb(160, 175, 166)
        c.drawText("until the NDA exam, 19 Sep 2027", 94 * u, 560 * v, p)
        p.color = Color.rgb(255, 122, 47)
        c.drawText("${passed * 100 / total}% of the way there", 94 * u, 618 * v, p)

        // dots grid
        val ax = 90 * u; val ay = 820 * v; val aw = 900 * u; val ah = 1000 * v
        var size = 0f
        var cols = 1
        for (cc in 8..39) {
            val r = ceil(total / cc.toFloat())
            val sz = min(aw / cc, ah / r)
            if (sz > size) { size = sz; cols = cc }
        }
        val rows = ceil(total / cols.toFloat()).toInt()
        val rad = size * 0.27f
        val ox = ax + (aw - cols * size) / 2
        val oy = ay + (ah - rows * size) / 2
        for (i in 0 until total) {
            val cx = ox + (i % cols) * size + size / 2
            val cy = oy + (i / cols) * size + size / 2
            when {
                i < passed -> { p.color = Color.argb(56, 233, 239, 228); c.drawCircle(cx, cy, rad, p) }
                i == passed -> {
                    p.shader = RadialGradient(cx, cy, rad * 2.4f, Color.argb(130, 255, 122, 47), Color.argb(0, 255, 122, 47), Shader.TileMode.CLAMP)
                    c.drawCircle(cx, cy, rad * 2.4f, p)
                    p.shader = null
                    p.color = Color.rgb(255, 122, 47)
                    c.drawCircle(cx, cy, rad * 1.2f, p)
                }
                else -> { p.color = Color.rgb(233, 239, 228); c.drawCircle(cx, cy, rad, p) }
            }
        }
        return bmp
    }
}
