package com.huyluong.vnedmontonwidget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.sin
import kotlin.random.Random

object WeatherVisualArt {

    fun createParticleBitmap(temp: Int, code: Int, seedMinute: Int): Bitmap {
        val w = 320
        val h = 240
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val isSnow = temp <= 0 || code in listOf(71, 73, 75, 77, 85, 86)
        val isRain = !isSnow && code in listOf(51, 53, 55, 61, 63, 65, 80, 81, 82, 95, 96, 99)

        if (!isSnow && !isRain) return bmp

        val rng = Random(seedMinute * 37 + code)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        if (isSnow) {
            // Soft bokeh snowflakes with gentle horizontal sway & depth layers
            for (i in 0 until 22) {
                val depth = i % 3 // 0=far bokeh, 1=mid soft flake, 2=near crisp flake
                val baseX = rng.nextFloat() * w
                val sway = sin((seedMinute * 0.45 + i).toDouble()).toFloat() * (4f + depth * 2.5f)
                val x = (baseX + sway + w) % w
                val baseY = rng.nextFloat() * h
                val speed = 11f + depth * 6f
                val y = (baseY + (seedMinute * speed)) % h

                val radius = when (depth) {
                    0 -> 2.2f + rng.nextFloat() * 1.4f
                    1 -> 3.0f + rng.nextFloat() * 1.8f
                    else -> 1.8f + rng.nextFloat() * 1.2f
                }

                // Soft glowing aura halo
                val haloAlpha = when (depth) {
                    0 -> 34
                    1 -> 52
                    else -> 28
                }
                paint.style = Paint.Style.FILL
                paint.shader = RadialGradient(
                    x, y, radius * 2.4f,
                    intArrayOf(
                        Color.argb(haloAlpha + 65, 255, 255, 255),
                        Color.argb(haloAlpha, 224, 242, 254),
                        Color.argb(0, 255, 255, 255)
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(x, y, radius * 2.4f, paint)
                paint.shader = null

                // Delicate snow core
                val coreAlpha = if (depth == 1) 175 else 125
                paint.color = Color.argb(coreAlpha, 255, 255, 255)
                canvas.drawCircle(x, y, radius * 0.72f, paint)
            }
        } else {
            // Fine diagonal silk rain streaks
            paint.style = Paint.Style.STROKE
            paint.strokeCap = Paint.Cap.ROUND
            for (i in 0 until 24) {
                val x = rng.nextFloat() * w
                val baseY = rng.nextFloat() * h
                val y = (baseY + (seedMinute * 26f)) % h
                val len = 8f + rng.nextFloat() * 9f
                val alpha = 55 + rng.nextInt(70)

                paint.strokeWidth = 1.1f
                paint.color = Color.argb(alpha, 186, 230, 253)
                canvas.drawLine(x, y, x - 2.2f, y + len, paint)
            }
        }
        return bmp
    }
}
