package com.venoo.cekspek

import android.app.*
import android.content.Context
import android.graphics.*
import android.hardware.*
import android.media.*
import android.view.*
import kotlin.math.*

object Tests {
    private const val BG = 0xFF101012.toInt()
    private fun full(a: Activity, v: View) = Dialog(a, android.R.style.Theme_Black_NoTitleBar_Fullscreen).apply { setContentView(v); show() }

    fun gyro(a: Activity, none: String) {
        val sm = a.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val g = sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val v = object : View(a), SensorEventListener {
            var bx = 0f; var by = 0f; var vx = 0f; var vy = 0f; var r = FloatArray(3)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            override fun onSensorChanged(e: SensorEvent) { r = e.values.clone(); vx += e.values[1] * 4; vy += e.values[0] * 4; invalidate() }
            override fun onAccuracyChanged(s: Sensor?, i: Int) {}
            override fun onDraw(c: Canvas) {
                c.drawColor(BG)
                if (bx == 0f) { bx = width / 2f; by = height / 2f }
                vx *= 0.9f; vy *= 0.9f
                bx = (bx + vx).coerceIn(60f, width - 60f); by = (by + vy).coerceIn(60f, height - 60f)
                p.shader = null; p.color = 0x552E9E50; p.style = Paint.Style.STROKE; p.strokeWidth = 4f
                c.drawCircle(width / 2f, height / 2f, min(width, height) / 3f, p)
                c.drawLine(width / 2f, 0f, width / 2f, height.toFloat(), p); c.drawLine(0f, height / 2f, width.toFloat(), height / 2f, p)
                p.style = Paint.Style.FILL
                p.shader = RadialGradient(bx - 15, by - 15, 70f, 0xFF8EE0A0.toInt(), 0xFF2E9E50.toInt(), Shader.TileMode.CLAMP)
                c.drawCircle(bx, by, 55f, p); p.shader = null
                p.color = Color.WHITE; p.textSize = 40f
                c.drawText(if (g == null) none else "X %.2f   Y %.2f   Z %.2f rad/s".format(r[0], r[1], r[2]), 40f, 90f, p)
            }
        }
        val d = full(a, v)
        if (g != null) { sm.registerListener(v, g, SensorManager.SENSOR_DELAY_GAME); d.setOnDismissListener { sm.unregisterListener(v) } }
    }

    fun touch(a: Activity) = full(a, object : View(a) {
        val bmp by lazy { Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888) }
        val bc by lazy { Canvas(bmp).apply { drawColor(BG) } }
        val last = HashMap<Int, PointF>()
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF8EE0A0.toInt(); strokeWidth = 18f; strokeCap = Paint.Cap.ROUND }
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; strokeWidth = 5f; textSize = 44f }
        override fun onTouchEvent(e: MotionEvent): Boolean {
            for (i in 0 until e.pointerCount) {
                val id = e.getPointerId(i); val x = e.getX(i); val y = e.getY(i)
                last[id]?.let { bc.drawLine(it.x, it.y, x, y, p) }; last[id] = PointF(x, y)
            }
            when (e.actionMasked) {
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> last.clear()
                MotionEvent.ACTION_POINTER_UP -> last.remove(e.getPointerId(e.actionIndex))
            }
            invalidate(); return true
        }
        override fun onDraw(c: Canvas) {
            c.drawBitmap(bmp, 0f, 0f, null)
            ring.style = Paint.Style.STROKE; last.values.forEach { c.drawCircle(it.x, it.y, 70f, ring) }
            ring.style = Paint.Style.FILL; c.drawText("👆 ${last.size}", 40f, 90f, ring)
        }
    })

    fun latency(a: Activity) = full(a, object : View(a) {
        var txt = "Tap"; val list = ArrayList<Long>(); var tap: PointF? = null
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        override fun onTouchEvent(e: MotionEvent): Boolean {
            if (e.actionMasked == MotionEvent.ACTION_DOWN) {
                val t0 = e.eventTime; tap = PointF(e.x, e.y); invalidate()
                Choreographer.getInstance().postFrameCallback { f ->
                    val ms = f / 1_000_000 - t0; list.add(ms); if (list.size > 20) list.removeAt(0)
                    txt = "$ms ms  •  avg ${list.average().roundToInt()} ms"; invalidate()
                }
            }
            return true
        }
        override fun onDraw(c: Canvas) {
            c.drawColor(BG)
            tap?.let { p.color = 0x662E9E50; c.drawCircle(it.x, it.y, 90f, p) }
            p.color = Color.WHITE; p.textSize = 64f; c.drawText(txt, width / 2f, height / 2f, p)
        }
    })

    fun color(a: Activity) {
        val cs = intArrayOf(Color.RED, Color.GREEN, Color.BLUE, Color.BLACK, Color.WHITE); var i = 0
        full(a, View(a).apply { setBackgroundColor(cs[0]); setOnClickListener { i = (i + 1) % 5; setBackgroundColor(cs[i]) } })
    }

    fun play(a: Activity, ear: Boolean) = Thread {
        val am = a.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val sr = 44100
        val notes = if (ear) List(12) { if (it % 2 == 0) 880.0 else 660.0 }
            else listOf(659, 659, 698, 784, 784, 698, 659, 587, 523, 523, 587, 659, 659, 587, 587).map { it.toDouble() }
        val nl = if (ear) sr / 4 else sr * 2 / 5
        val buf = ShortArray(notes.size * nl)
        notes.forEachIndexed { n, f ->
            for (k in 0 until nl) {
                val t = k.toDouble() / sr; val env = min(1.0, k / 400.0) * (1 - k.toDouble() / nl)
                buf[n * nl + k] = ((sin(2 * PI * f * t) * 0.7 + sin(4 * PI * f * t) * 0.2) * env * 20000).toInt().toShort()
            }
        }
        if (ear) { am.mode = AudioManager.MODE_IN_COMMUNICATION; @Suppress("DEPRECATION") am.isSpeakerphoneOn = false }
        val at = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(if (ear) AudioAttributes.USAGE_VOICE_COMMUNICATION else AudioAttributes.USAGE_MEDIA).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sr).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(buf.size * 2).build()
        at.write(buf, 0, buf.size); at.play(); Thread.sleep(buf.size * 1000L / sr + 300); at.release()
        if (ear) am.mode = AudioManager.MODE_NORMAL
    }.start()
}
