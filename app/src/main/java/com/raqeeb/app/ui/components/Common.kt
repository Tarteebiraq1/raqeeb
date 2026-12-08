package com.raqeeb.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import com.raqeeb.app.ui.theme.Baloo
import com.raqeeb.app.ui.theme.Rq
import com.raqeeb.app.ui.theme.Tajawal
import com.raqeeb.app.ui.theme.springy

@Composable
fun T(
    text: String, size: TextUnit = 15.sp, weight: FontWeight = FontWeight.Normal, color: Color = Rq.Ink,
    modifier: Modifier = Modifier, family: FontFamily = Tajawal, align: TextAlign? = null, lineHeight: TextUnit = TextUnit.Unspecified
) = Text(
    text, modifier, color = color, fontSize = size, fontWeight = weight, fontFamily = family,
    textAlign = align, lineHeight = if (lineHeight == TextUnit.Unspecified) size * 1.45f else lineHeight
)

/** Springy press feedback for anything clickable. */
fun Modifier.press(enabled: Boolean = true, role: Role = Role.Button, onClick: () -> Unit): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) .94f else 1f, springy(), label = "press")
    this.graphicsLayer { scaleX = s; scaleY = s }
        .clickable(src, null, enabled = enabled, role = role, onClick = onClick)
}

@Composable
fun BigButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier, brush: Brush = Rq.primary,
    textColor: Color = Color.White, enabled: Boolean = true, loading: Boolean = false, height: Dp = 58.dp, family: FontFamily = Tajawal
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .then(if (enabled) Modifier.shadow(12.dp, CircleShape, ambientColor = Rq.Violet, spotColor = Rq.Violet.copy(alpha = .35f)) else Modifier)
            .clip(CircleShape)
            .background(if (enabled) brush else SolidColor(Color.White.copy(alpha = .6f)))
            .press(enabled && !loading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (loading) Spinner(Color.White) else
            T(text, 18.sp, FontWeight.Bold, if (enabled) textColor else Rq.Muted, family = family)
    }
}

@Composable
fun Spinner(color: Color, size: Dp = 22.dp) {
    val t = rememberInfiniteTransition(label = "spin")
    val a by t.animateFloat(0f, 360f, infiniteRepeatable(tween(800, easing = androidx.compose.animation.core.LinearEasing)), label = "a")
    Canvas(Modifier.size(size).graphicsLayer { rotationZ = a }) {
        drawArc(color.copy(alpha = .3f), 0f, 360f, false, style = Stroke(3.dp.toPx()))
        drawArc(color, 0f, 90f, false, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
fun CircleIconButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, bg: Color = Color.White.copy(alpha = .7f), content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.size(46.dp).clip(CircleShape).background(bg).border(1.dp, Color.White, CircleShape)
            .press(onClick = onClick)
            .then(Modifier.semanticsLabel(label)),
        contentAlignment = Alignment.Center, content = content
    )
}

fun Modifier.semanticsLabel(label: String): Modifier =
    this.semantics { contentDescription = label }

@Composable
fun BackChevron(color: Color = Rq.Ink) {
    Canvas(Modifier.size(20.dp)) {
        val k = size.width / 24f
        val path = PathParser().parsePathString("M9 6l6 6-6 6").toPath()
        androidx.compose.ui.graphics.drawscope.scale(k, k, pivot = Offset.Zero) {
            drawPath(path, color, style = Stroke(2.4f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        }
    }
}

@Composable
fun Icon(d: String, color: Color, size: Dp = 20.dp, stroke: Float = 2.2f, fill: Boolean = false) {
    val path = remember(d) { PathParser().parsePathString(d).toPath() }
    Canvas(Modifier.size(size)) {
        val k = this.size.width / 24f
        androidx.compose.ui.graphics.drawscope.scale(k, k, pivot = Offset.Zero) {
            if (fill) drawPath(path, color)
            else drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        }
    }
}

object Ico {
    const val clock = "M12 5a8 8 0 1 0 0.01 0zM12 9v4l2.5 2M9 2h6"
    const val bell = "M6 8a6 6 0 0112 0c0 7 3 8 3 8H3s3-1 3-8M10 20a2 2 0 004 0"
    const val home = "M3 10.5L12 3l9 7.5V20a1 1 0 01-1 1h-5v-6h-6v6H4a1 1 0 01-1-1z"
    const val phone = "M8 2.5h8a3 3 0 013 3v13a3 3 0 01-3 3H8a3 3 0 01-3-3v-13a3 3 0 013-3zM11 18.5h2"
    const val sliders = "M4 7h10M18 7h2M4 17h4M12 17h8M16 5a2 2 0 1 0 0.01 0zM10 15a2 2 0 1 0 0.01 0z"
    const val plus = "M12 5v14M5 12h14"
    const val minus = "M5 12h14"
    const val check = "M5 12.5l4.5 4.5L19 7.5"
    const val link = "M10 14a3.5 3.5 0 005 0l3-3a3.5 3.5 0 00-5-5l-1 1M14 10a3.5 3.5 0 00-5 0l-3 3a3.5 3.5 0 005 5l1-1"
    const val lock = "M7 11h10a2 2 0 012 2v6a2 2 0 01-2 2H7a2 2 0 01-2-2v-6a2 2 0 012-2zM8 11V8a4 4 0 018 0v3"
    const val call = "M22 16.9v3a2 2 0 01-2.2 2 19.8 19.8 0 01-8.6-3.1 19.5 19.5 0 01-6-6A19.8 19.8 0 012.1 4.2 2 2 0 014.1 2h3a2 2 0 012 1.7c.1 1 .4 1.9.7 2.8a2 2 0 01-.5 2.1L8 9.9a16 16 0 006 6l1.3-1.3a2 2 0 012.1-.5c.9.3 1.8.6 2.8.7a2 2 0 011.7 2z"
    const val del = "M21 5H9l-6 7 6 7h12zM17 9.5l-5 5M12 9.5l5 5"
    const val chevDown = "M6 9l6 6 6-6"
    const val moon = "M20 14.5A8 8 0 119.5 4a6.5 6.5 0 0010.5 10.5z"
    const val close = "M6 6l12 12M18 6L6 18"
    const val shield = "M12 3l7 3v5.5c0 4.5-3 8-7 9.5-4-1.5-7-5-7-9.5V6z"
    const val pause = "M7 5h3v14H7zM14 5h3v14h-3z"
    const val play = "M8 5.5v13l10.5-6.5z"
}

@Composable
fun PillField(
    value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier,
    keyboard: KeyboardType = KeyboardType.Text, password: Boolean = false, ltr: Boolean = false,
    center: Boolean = false, big: Boolean = false, height: Dp = 56.dp
) {
    val style = TextStyle(
        fontFamily = if (big) Baloo else Tajawal, fontSize = if (big) 24.sp else 16.sp,
        fontWeight = if (big) FontWeight.ExtraBold else FontWeight.Medium, color = Rq.Ink,
        textAlign = if (center) TextAlign.Center else TextAlign.Start,
        letterSpacing = if (big) 6.sp else 0.sp
    )
    CompositionLocalProvider(LocalLayoutDirection provides if (ltr) LayoutDirection.Ltr else LayoutDirection.Rtl) {
        BasicTextField(
            value, onChange, singleLine = true, textStyle = style,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            cursorBrush = SolidColor(Rq.Violet),
            modifier = modifier.fillMaxWidth().height(height).clip(CircleShape).background(Color.White.copy(alpha = .8f)),
            decorationBox = { inner ->
                Box(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentAlignment = if (center) Alignment.Center else Alignment.CenterStart) {
                    if (value.isEmpty()) T(placeholder, if (big) 20.sp else 16.sp, color = Rq.Muted.copy(alpha = .7f), align = if (center) TextAlign.Center else null, modifier = Modifier.fillMaxWidth())
                    inner()
                }
            }
        )
    }
}

@Composable
fun FieldLabel(text: String) = T(text, 14.sp, FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 6.dp))

/** 0-9 keypad. dark = for the night rest screen. */
@Composable
fun Keypad(onKey: (String) -> Unit, dark: Boolean = false, okEnabled: Boolean = false, showOk: Boolean = false, enabled: Boolean = true) {
    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", if (showOk) "del" else "", "0", if (showOk) "ok" else "del")
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            keys.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    row.forEach { k ->
                        val base = Modifier.size(66.dp).clip(CircleShape)
                        when (k) {
                            "" -> Spacer(Modifier.size(66.dp))
                            "del" -> Box(base.press(enabled) { onKey("del") }.semanticsLabel("حذف"), contentAlignment = Alignment.Center) {
                                Icon(Ico.del, if (dark) Color.White else Rq.InkSoft, 26.dp)
                            }
                            "ok" -> Box(
                                base.background(if (okEnabled) Rq.warm else SolidColor(Color.White.copy(alpha = .08f)))
                                    .press(enabled && okEnabled) { onKey("ok") }.semanticsLabel("تم"),
                                contentAlignment = Alignment.Center
                            ) { Icon(Ico.check, if (okEnabled) Rq.PeachDeep else Color.White.copy(alpha = .4f), 26.dp, 2.8f) }
                            else -> Box(
                                base.background(if (dark) Color.White.copy(alpha = .08f) else Color.White.copy(alpha = .65f))
                                    .border(1.dp, if (dark) Color.White.copy(alpha = .14f) else Color.White, CircleShape)
                                    .press(enabled) { onKey(k) },
                                contentAlignment = Alignment.Center
                            ) { T(k, 26.sp, FontWeight.Bold, if (dark) Color.White else Rq.Ink, family = Baloo) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PinDots(filled: Int, total: Int, error: Boolean, dark: Boolean = false, optionalFrom: Int = total) {
    val shake = remember { Animatable(0f) }
    LaunchedEffect(error) {
        if (error) { repeat(2) { shake.animateTo(-9f, tween(60)); shake.animateTo(9f, tween(60)) }; shake.animateTo(0f, tween(60)) }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(Modifier.offset(x = shake.value.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(total) { i ->
                val on = i < filled
                val s by animateFloatAsState(if (on) 1.15f else 1f, springy(), label = "dot")
                val fillC = when { !on -> Color.Transparent; error -> Rq.Peach; dark -> Rq.PeachLight; else -> Rq.Peach }
                val ring = if (dark) Color.White.copy(alpha = if (i >= optionalFrom) .3f else .55f) else Rq.Lav200
                Box(
                    Modifier.size(17.dp).graphicsLayer { scaleX = s; scaleY = s }.clip(CircleShape)
                        .background(if (on) fillC else if (dark) Color.Transparent else Color.White.copy(alpha = .7f))
                        .border(if (on) 0.dp else 2.dp, ring, CircleShape)
                )
            }
        }
    }
}

/** Soft moving blob for backgrounds. Transform-only so it stays light on the battery. */
@Composable
fun Blob(color: Color, size: Dp, modifier: Modifier = Modifier, periodMs: Int = 20000) {
    val t = rememberInfiniteTransition(label = "blob")
    val d by t.animateFloat(0f, 1f, infiniteRepeatable(tween(periodMs / 2, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "d")
    Box(
        modifier.size(size).graphicsLayer { translationX = d * 20.dp.toPx(); translationY = -d * 14.dp.toPx() }
            .background(Brush.radialGradient(listOf(color, color.copy(alpha = 0f))), CircleShape)
    )
}

/** Bottom sheet with a scrim and spring slide. */
@Composable
fun Sheet(visible: Boolean, onDismiss: () -> Unit, dark: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier.fillMaxSize().background(Color(0xFF0E0A28).copy(alpha = if (dark) .5f else .35f))
                    .clickable(remember { MutableInteractionSource() }, null) { onDismiss() }
            )
        }
        AnimatedVisibility(
            visible, modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(springy()) { it }, exit = slideOutVertically(tween(220)) { it }
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                    .background(if (dark) Brush.verticalGradient(listOf(Rq.Night1, Rq.Night0)) else SolidColor(Color.White))
                    .clickable(remember { MutableInteractionSource() }, null) {}
                    .navigationBarsPadding()
                    .padding(PaddingValues(24.dp, 26.dp, 24.dp, 22.dp)),
                horizontalAlignment = Alignment.CenterHorizontally, content = content
            )
        }
    }
}

/** Small dark pill message at the bottom of the screen. */
@Composable
fun BoxScope.Toast(message: String?, bottom: Dp = 110.dp) {
    AnimatedVisibility(
        message != null, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottom),
        enter = fadeIn() + slideInVertically(springy()) { it / 2 }, exit = fadeOut()
    ) {
        Box(Modifier.padding(horizontal = 24.dp).clip(CircleShape).background(Rq.Ink).padding(horizontal = 20.dp, vertical = 12.dp)) {
            T(message ?: "", 14.sp, FontWeight.Bold, Color.White, align = TextAlign.Center)
        }
    }
}

/** Simple drawn child avatar (boy or girl). */
@Composable
fun KidAvatar(boy: Boolean, size: Dp, modifier: Modifier = Modifier, ring: Brush? = null) {
    val face = remember(boy) {
        if (boy) listOf(
            "M15 33c0-12 8-19 17-19s17 7 17 19c-3-6-9-9-17-9s-14 3-17 9z" to Color(0xFF5A3D2B)
        ) else listOf(
            "M14 35c0-13 8-21 18-21s18 8 18 21c-3-8-10-11-18-11s-15 3-18 11z" to Color(0xFF3B2F5C)
        )
    }
    val paths = remember(boy) { face.map { PathParser().parsePathString(it.first).toPath() to it.second } }
    Box(
        modifier.size(size).clip(CircleShape).then(if (ring != null) Modifier.background(ring) else Modifier).padding(if (ring != null) 3.dp else 0.dp)
            .clip(CircleShape).background(if (boy) Rq.Peach100 else Rq.Lav100).border(3.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(size * .78f)) {
            val k = this.size.width / 64f
            androidx.compose.ui.graphics.drawscope.scale(k, k, pivot = Offset.Zero) {
                if (!boy) { drawCircle(Color(0xFF3B2F5C), 7f, Offset(12f, 30f)); drawCircle(Color(0xFF3B2F5C), 7f, Offset(52f, 30f)) }
                drawCircle(if (boy) Color(0xFFF6CBA9) else Color(0xFFF2C3A0), 17f, Offset(32f, 36f))
                paths.forEach { (p, c) -> drawPath(p, c) }
                drawCircle(Rq.Ink, 2.2f, Offset(26f, 37f)); drawCircle(Rq.Ink, 2.2f, Offset(38f, 37f))
                drawPath(PathParser().parsePathString("M27 44q5 4 10 0").toPath(), Rq.Ink, style = Stroke(2f, cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
fun Gap(h: Dp) = Spacer(Modifier.height(h))

@Composable
fun HGap(w: Dp) = Spacer(Modifier.width(w))
