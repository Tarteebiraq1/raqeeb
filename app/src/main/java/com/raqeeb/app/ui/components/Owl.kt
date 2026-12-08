package com.raqeeb.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import com.raqeeb.app.ui.theme.Rq

enum class Mood { OPEN, HAPPY, DROWSY, SLEEP, YAWN, PEEK, SHY, SAD }

private fun p(d: String): Path = PathParser().parsePathString(d).toPath()

/** The Raqeeb owl, drawn from the same 200x200 shapes as the design. */
object OwlShapes {
    val body by lazy { p("M100 24c44 0 72 34 72 82 0 46-32 74-72 74S28 152 28 106c0-48 28-82 72-82z") }
    val tufts by lazy { p("M54 46 42 14 80 34Z M146 46 158 14 120 34Z") }
    val wingL by lazy { p("M32 108c-16 4-22 28-10 42 8-12 12-28 10-42z") }
    val wingR by lazy { p("M168 108c16 4 22 28 10 42-8-12-12-28-10-42z") }
    val feathers by lazy { p("M86 132l6 5 6-5M102 132l6 5 6-5M94 146l6 5 6-5") }
    val beak by lazy { p("M100 104l9 9-9 10-9-10z") }
    val beakTop by lazy { p("M91 104h18l-9 7z") }
    val happy by lazy { p("M64 94q14-16 28 0M108 94q14-16 28 0") }
    val sleep by lazy { p("M64 90q14 10 28 0M108 90q14 10 28 0") }
    val yawn by lazy { p("M64 90q14 7 28 0M108 90q14 7 28 0") }
    val leftClosed by lazy { p("M64 90q14 10 28 0") }
    val lids by lazy { p("M64 88q14 4 28 0M108 88q14 4 28 0") }
    val brows by lazy { p("M58 70l26 8M142 70l-26 8") }
    val cap by lazy { p("M118 32c6-28 50-36 70-10-14-3-28 2-38 16z") }
    val capBand by lazy { p("M118 32c12-6 24-8 32 6") }
    val star by lazy { p("M12 0c1 7 5 11 12 12-7 1-11 5-12 12-1-7-5-11-12-12 7-1 11-5 12-12z") }
}

private val Pupil = Color(0xFF2A2350)

fun DrawScope.drawOwl(
    mood: Mood, blink: Float = 1f, wave: Float = 0f, tilt: Float = 0f,
    nightcap: Boolean = false, wings: Boolean = true, feet: Boolean = true,
    bodyTop: Color = Rq.Lavender, bodyBottom: Color = Rq.Violet, light: Boolean = false
) {
    val k = size.minDimension / 200f
    withTransform({
        scale(k, k, pivot = Offset.Zero)
        rotate(tilt, pivot = Offset(100f, 150f))
    }) {
        val wingColor = if (light) Color.White else Rq.Violet
        if (feet) {
            drawOval(Rq.Peach, Offset(73f, 174f), Size(22f, 12f))
            drawOval(Rq.Peach, Offset(105f, 174f), Size(22f, 12f))
        }
        if (wings) {
            drawPath(OwlShapes.wingL, wingColor)
            withTransform({ rotate(-wave, pivot = Offset(166f, 112f)) }) { drawPath(OwlShapes.wingR, wingColor) }
        }
        drawPath(OwlShapes.tufts, if (light) Rq.Lav300 else Color(0xFF8576F2))
        drawPath(
            OwlShapes.body,
            if (light) Brush.verticalGradient(listOf(Color.White, Color.White))
            else Brush.verticalGradient(listOf(bodyTop, bodyBottom), startY = 24f, endY = 180f)
        )
        drawOval(Color(0xFFF1EEFF), Offset(60f, 108f), Size(80f, 64f))
        drawPath(OwlShapes.feathers, Rq.Lav200, style = Stroke(3f, cap = StrokeCap.Round))
        val white = if (light) Color(0xFFF1EEFF) else Color.White
        drawCircle(white, 27f, Offset(76f, 88f))
        drawCircle(white, 27f, Offset(124f, 88f))

        when (mood) {
            Mood.OPEN, Mood.SAD -> withTransform({ scale(1f, blink, pivot = Offset(100f, 90f)) }) {
                val r = if (mood == Mood.SAD) 11f else 13f
                val y = if (mood == Mood.SAD) 94f else 90f
                drawCircle(Pupil, r, Offset(78f, y)); drawCircle(Pupil, r, Offset(122f, y))
                drawCircle(Color.White, 4.5f, Offset(83f, y - 5f)); drawCircle(Color.White, 4.5f, Offset(127f, y - 5f))
            }
            Mood.HAPPY -> drawPath(OwlShapes.happy, Pupil, style = Stroke(7f, cap = StrokeCap.Round))
            Mood.SLEEP -> drawPath(OwlShapes.sleep, Pupil, style = Stroke(6f, cap = StrokeCap.Round))
            Mood.YAWN -> drawPath(OwlShapes.yawn, Pupil, style = Stroke(6f, cap = StrokeCap.Round))
            Mood.PEEK -> {
                drawPath(OwlShapes.leftClosed, Pupil, style = Stroke(6f, cap = StrokeCap.Round))
                drawCircle(Pupil, 12f, Offset(122f, 92f)); drawCircle(Color.White, 4f, Offset(126f, 87f))
            }
            Mood.DROWSY -> {
                drawCircle(Pupil, 11f, Offset(78f, 94f)); drawCircle(Pupil, 11f, Offset(122f, 94f))
                listOf(76f, 124f).forEach { cx ->
                    clipPath(Path().apply { addOval(Rect(Offset(cx, 88f), 27f)) }) {
                        drawRect(white, Offset(cx - 28f, 58f), Size(56f, 30f))
                    }
                }
                drawPath(OwlShapes.lids, if (light) Rq.Lav300 else Color(0xFF7464EC), style = Stroke(4f, cap = StrokeCap.Round))
            }
            Mood.SHY -> {}
        }
        if (mood == Mood.SAD) drawPath(OwlShapes.brows, Rq.Violet, style = Stroke(6f, cap = StrokeCap.Round))

        drawOval(Rq.Blush.copy(alpha = .85f), Offset(51f, 109f), Size(18f, 10f))
        drawOval(Rq.Blush.copy(alpha = .85f), Offset(131f, 109f), Size(18f, 10f))
        if (mood == Mood.YAWN) {
            drawOval(Rq.PeachDeep, Offset(92f, 106f), Size(16f, 20f))
            drawPath(OwlShapes.beakTop, Rq.Peach)
        } else drawPath(OwlShapes.beak, Rq.Peach)

        if (mood == Mood.SHY) {
            drawOval(Rq.Violet, Offset(44f, 66f), Size(64f, 50f))
            drawOval(Rq.Violet, Offset(92f, 66f), Size(64f, 50f))
        }
        if (nightcap) {
            drawPath(OwlShapes.cap, Rq.Peach)
            drawPath(OwlShapes.capBand, Rq.PeachLight, style = Stroke(5f, cap = StrokeCap.Round))
            drawCircle(Rq.Cream, 10f, Offset(190f, 24f))
        }
    }
}

/** Animated owl: blinks every few seconds, floats gently, can wave or breathe. */
@Composable
fun Owl(
    mood: Mood, modifier: Modifier = Modifier, tilt: Float = 0f, nightcap: Boolean = false,
    floating: Boolean = true, waving: Boolean = false, breathing: Boolean = false, light: Boolean = false,
    wings: Boolean = true, feet: Boolean = true
) {
    val t = rememberInfiniteTransition(label = "owl")
    val blink by t.animateFloat(
        1f, 1f,
        infiniteRepeatable(keyframes { durationMillis = 5000; 1f at 4650; 0.08f at 4800; 1f at 4950 }),
        label = "blink"
    )
    val float by t.animateFloat(0f, -8f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float")
    val wave by t.animateFloat(
        0f, 0f,
        infiniteRepeatable(keyframes { durationMillis = 2400; 0f at 0; 30f at 400; 12f at 700; 30f at 1000; 0f at 1400; 0f at 2400 }),
        label = "wave"
    )
    val breath by t.animateFloat(1f, 1.045f, infiniteRepeatable(tween(2100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breath")
    Canvas(
        modifier.graphicsLayer {
            translationY = if (floating) float * density else 0f
            if (breathing) { scaleY = breath; scaleX = 1f + (breath - 1f) * .55f; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(.5f, .9f) }
        }
    ) {
        drawOwl(mood, blink, if (waving) wave else 0f, tilt, nightcap, wings, feet, light = light)
    }
}

@Composable
fun Twinkle(modifier: Modifier, color: Color, periodMs: Int = 3000, delayMs: Int = 0) {
    val t = rememberInfiniteTransition(label = "tw")
    val a by t.animateFloat(
        .35f, 1f,
        infiniteRepeatable(tween(periodMs / 2, delayMs, LinearEasing), RepeatMode.Reverse),
        label = "a"
    )
    Canvas(modifier.graphicsLayer { alpha = a; scaleX = .7f + a * .3f; scaleY = .7f + a * .3f }) {
        val k = size.minDimension / 24f
        scale(k, k, pivot = Offset.Zero) { drawPath(OwlShapes.star, color) }
    }
}
