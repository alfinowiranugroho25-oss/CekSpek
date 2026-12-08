package com.venoo.cekspek

import android.content.Context
import android.graphics.*
import android.view.View

class PhoneSize(c: Context, private val inch: Double, private val col: Int, private val d: Float) : View(c) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onMeasure(w: Int, h: Int) = setMeasuredDimension(MeasureSpec.getSize(w), (120 * d).toInt())
    override fun onDraw(cv: Canvas) {
        val h = height.toFloat(); val w = h * 0.52f; val l = 10 * d; val t = 6 * d; val r = l + w; val b = h - 6 * d
        p.color = col; p.style = Paint.Style.STROKE; p.strokeWidth = 3 * d
        cv.drawRoundRect(l, t, r, b, 14 * d, 14 * d, p)
        p.style = Paint.Style.FILL
        cv.drawRoundRect(l + w * 0.36f, t + 6 * d, r - w * 0.36f, t + 10 * d, 4 * d, 4 * d, p)
        p.strokeWidth = 2 * d
        val x1 = l + 12 * d; val y1 = b - 14 * d; val x2 = r - 12 * d; val y2 = t + 20 * d
        cv.drawLine(x1, y1, x2, y2, p); cv.drawCircle(x1, y1, 4 * d, p); cv.drawCircle(x2, y2, 4 * d, p)
        p.textSize = 34 * d; p.typeface = Typeface.create("sans-serif-black", Typeface.NORMAL); p.textAlign = Paint.Align.LEFT
        cv.drawText(String.format(java.util.Locale.US, "%.1f\"", inch), r + 22 * d, h / 2 + 12 * d, p)
    }
}
