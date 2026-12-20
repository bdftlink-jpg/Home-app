package com.example.ui.components

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * Continuous-curvature superellipse (Squircle) shape mimicking authentic
 * iOS app icons and smooth rounded glass containers.
 */
class SquircleShape(
    private val smoothness: Float = 4.6f,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = Path()
        val halfW = size.width / 2f
        val halfH = size.height / 2f
        val exp = 2f / smoothness
        val steps = 72

        for (i in 0..steps) {
            val theta = (i.toDouble() / steps) * (2.0 * Math.PI)
            val cosT = cos(theta).toFloat()
            val sinT = sin(theta).toFloat()
            val x = halfW + sign(cosT) * abs(cosT).pow(exp) * halfW
            val y = halfH + sign(sinT) * abs(sinT).pow(exp) * halfH
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

val IconSquircleShape = SquircleShape(smoothness = 4.8f)
val GlassCardSquircleShape = SquircleShape(smoothness = 5.4f)
val MiniSquircleShape = SquircleShape(smoothness = 4.4f)
