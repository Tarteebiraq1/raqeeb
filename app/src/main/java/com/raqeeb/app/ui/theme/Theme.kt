package com.raqeeb.app.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.raqeeb.app.R

object Rq {
    val Violet = Color(0xFF5B4BDB)
    val Violet600 = Color(0xFF4334B8)
    val Violet700 = Color(0xFF3A2E9E)
    val Lavender = Color(0xFF9A8BF7)
    val Lav300 = Color(0xFFB8ADFA)
    val Lav200 = Color(0xFFCFC6FB)
    val Lav100 = Color(0xFFECE9FF)
    val Lav50 = Color(0xFFF3F0FF)
    val Peach = Color(0xFFFF8A4C)
    val PeachLight = Color(0xFFFFB98F)
    val Peach100 = Color(0xFFFFE7D9)
    val PeachDeep = Color(0xFF4A1F05)
    val PeachText = Color(0xFF8A3A10)
    val Blush = Color(0xFFFFB3C4)
    val Ink = Color(0xFF2A2350)
    val InkSoft = Color(0xFF4A4270)
    val Muted = Color(0xFF5B5480)
    val Bg = Color(0xFFF7F5FF)
    val BgTop = Color(0xFFECE8FF)
    val Cream = Color(0xFFFFE8D2)
    val Night0 = Color(0xFF1C1749)
    val Night1 = Color(0xFF2E2580)
    val Night2 = Color(0xFF5141C9)
    val Night3 = Color(0xFF7464EC)
    val Horizon = Color(0xFFE9A98F)

    val primary = Brush.linearGradient(listOf(Lavender, Violet))
    val warm = Brush.linearGradient(listOf(PeachLight, Peach))
    val parentBg = Brush.verticalGradient(listOf(BgTop, Bg, Color(0xFFFBFAFF)))
    val childSky = Brush.verticalGradient(listOf(Color(0xFFDCD5FF), Color(0xFFEEEAFF), Color(0xFFFBF5FF), Color(0xFFFFE9DC)))
    val dawn = Brush.verticalGradient(listOf(Color(0xFFFFE7D9), Color(0xFFF8F3FF), Color(0xFFECE7FF)))
}

val Tajawal = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.Bold),
    Font(R.font.tajawal_extrabold, FontWeight.ExtraBold)
)

@OptIn(ExperimentalTextApi::class)
val Baloo = FontFamily(
    Font(R.font.baloo_bhaijaan2, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.baloo_bhaijaan2, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    Font(R.font.baloo_bhaijaan2, FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800)))
)

fun <T> springy() = spring<T>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)

@Composable
fun RaqeebTheme(content: @Composable () -> Unit) {
    val base = TextStyle(fontFamily = Tajawal, color = Rq.Ink)
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Rq.Violet, secondary = Rq.Peach, background = Rq.Bg, onBackground = Rq.Ink),
        typography = Typography(
            bodyLarge = base, bodyMedium = base, bodySmall = base, titleLarge = base, titleMedium = base,
            labelLarge = base, labelMedium = base, headlineMedium = base
        )
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides LayoutDirection.Rtl,
            LocalTextSelectionColors provides TextSelectionColors(Rq.Violet, Rq.Lav200)
        ) { content() }
    }
}
