package com.raqeeb.app.child

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raqeeb.app.core.Engine
import com.raqeeb.app.core.Store
import com.raqeeb.app.ui.components.BigButton
import com.raqeeb.app.ui.components.Gap
import com.raqeeb.app.ui.components.Ico
import com.raqeeb.app.ui.components.Icon
import com.raqeeb.app.ui.components.Keypad
import com.raqeeb.app.ui.components.Mood
import com.raqeeb.app.ui.components.Owl
import com.raqeeb.app.ui.components.OwlShapes
import com.raqeeb.app.ui.components.PinDots
import com.raqeeb.app.ui.components.Sheet
import com.raqeeb.app.ui.components.T
import com.raqeeb.app.ui.components.press
import com.raqeeb.app.ui.components.semanticsLabel
import com.raqeeb.app.ui.theme.Baloo
import com.raqeeb.app.ui.theme.Rq
import com.raqeeb.app.ui.theme.springy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val PIN_SCOPE = "parentOnChild"

@Composable
fun RestScreen(onDone: () -> Unit) {
    val ctx = LocalContext.current
    val co = rememberCoroutineScope()
    val reduceMotion = remember {
        runCatching { Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }.getOrDefault(false)
    }
    val skipIntro = reduceMotion || System.currentTimeMillis() - RestActivity.lastIntroAt < 10 * 60_000
    var phase by remember { mutableIntStateOf(if (skipIntro) 6 else 0) }
    var count by remember { mutableIntStateOf(if (skipIntro) 0 else 3) }
    var mood by remember { mutableStateOf(if (skipIntro) Mood.SLEEP else Mood.OPEN) }
    var bubble by remember { mutableStateOf<String?>(null) }
    var pokes by remember { mutableIntStateOf(0) }
    var sheet by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var pinErr by remember { mutableStateOf(false) }
    var woke by remember { mutableStateOf<String?>(null) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var sosNote by remember { mutableStateOf(false) }
    val paused = remember(now / 5000) { Store.childState().paused }

    LaunchedEffect(Unit) {
        if (skipIntro) return@LaunchedEffect
        RestActivity.lastIntroAt = System.currentTimeMillis()
        delay(500); count = 2; delay(500); count = 1; delay(500); count = 0
        delay(300); phase = 1; delay(800); phase = 2; delay(600); phase = 3
        delay(700); phase = 4; mood = Mood.OPEN; delay(800); mood = Mood.YAWN; delay(1000); mood = Mood.SLEEP
        delay(300); phase = 5; delay(600); phase = 6
    }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            if (woke == null && !Store.childLocked()) woke = "بابا فتحلك الوقت من تلفونه"
            delay(1000)
        }
    }
    LaunchedEffect(woke) { if (woke != null) { mood = Mood.HAPPY; sheet = ""; delay(4500); onDone() } }

    fun wake(msg: String, action: (com.raqeeb.app.core.ChildState) -> com.raqeeb.app.core.ChildState) {
        Store.updateChild(action)
        Store.statusDirty = true
        Store.addNotice(msg)
        woke = msg
    }

    val night = phase >= 1 && woke == null
    val dayAlpha by animateFloatAsState(if (night) 0f else 1f, tween(2200, easing = FastOutSlowInEasing), label = "day")
    val bedY by animateFloatAsState(if (phase >= 3) 0f else 320f, springy(), label = "bed")
    val owlIn by animateFloatAsState(if (phase >= 4) 1f else 0f, springy(), label = "owl")
    val textIn by animateFloatAsState(if (phase >= 5) 1f else 0f, tween(900), label = "txt")
    val inf = rememberInfiniteTransition(label = "rest")
    val drift by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(13000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "drift")
    val glow by inf.animateFloat(.55f, .85f, infiniteRepeatable(tween(3500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow")
    val zz by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3200, easing = LinearEasing)), label = "z")
    val hop = remember { Animatable(0f) }
    LaunchedEffect(woke, pokes) { if (woke != null || pokes > 0) { hop.animateTo(if (woke != null) -26f else -8f, springy()); hop.animateTo(0f, springy()) } }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Rq.Night0, Rq.Night1, Rq.Night2, Rq.Night3, Rq.Horizon))
        )
    ) {
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = dayAlpha }.background(Rq.childSky))

        BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            val w = maxWidth; val h = maxHeight
            // moon
            val moonA by animateFloatAsState(if (phase >= 3 && woke == null) 1f else 0f, tween(2000), label = "moon")
            Box(Modifier.offset(x = 42.dp, y = 70.dp).size(58.dp).graphicsLayer { alpha = moonA; translationY = (1 - moonA) * 40f }) {
                Box(Modifier.offset((-40).dp, (-40).dp).size(138.dp).graphicsLayer { alpha = glow }.background(Brush.radialGradient(listOf(Rq.Cream.copy(alpha = .35f), Color.Transparent)), CircleShape))
                Canvas(Modifier.fillMaxSize()) {
                    val r = size.minDimension / 2
                    val full = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(r, r), r)) }
                    val cut = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(r * 1.55f, r * .7f), r * .85f)) }
                    drawPath(Path().apply { op(full, cut, PathOperation.Difference) }, Rq.Cream)
                }
            }
            // far clouds
            val starsA by animateFloatAsState(if (phase >= 2 && woke == null) 1f else 0f, tween(1600), label = "stars")
            Box(Modifier.offset(x = (-40).dp + (drift * -22).dp, y = 190.dp).size(170.dp, 46.dp).graphicsLayer { alpha = starsA }.clip(CircleShape).background(Color.White.copy(alpha = .08f)))
            Box(Modifier.offset(x = w - 110.dp + (drift * 26).dp, y = 280.dp).size(140.dp, 38.dp).graphicsLayer { alpha = starsA }.clip(CircleShape).background(Color.White.copy(alpha = .07f)))
            // stars (tap to make one shine)
            val pts = listOf(34 to 60, 96 to 140, 150 to 36, 228 to 110, 292 to 190, 352 to 52, 62 to 252, 180 to 222, 330 to 300)
            pts.forEachIndexed { i, (x, y) -> Star(Modifier.offset(x = (x * w.value / 390f).dp - 22.dp, y = y.dp - 22.dp).graphicsLayer { alpha = starsA }, i) }

            // clock
            Column(
                Modifier.fillMaxWidth().offset(y = 52.dp).graphicsLayer { alpha = textIn; translationY = (1 - textIn) * -20f },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val c = java.util.Calendar.getInstance().apply { timeInMillis = now }
                val hh = c.get(java.util.Calendar.HOUR).let { if (it == 0) 12 else it }
                T("%d:%02d".format(hh, c.get(java.util.Calendar.MINUTE)), 56.sp, FontWeight.Bold, if (woke != null) Rq.Ink else Color.White, family = Baloo, lineHeight = 60.sp)
                T(
                    when { woke != null -> "رجع الوقت"; paused -> "بابا وقّف الاستخدام شوية"; else -> "خلص وقت اليوم" },
                    15.sp, FontWeight.Medium, if (woke != null) Rq.InkSoft else Color.White.copy(alpha = .85f)
                )
            }

            // countdown (intro)
            if (phase == 0) Box(Modifier.align(Alignment.Center).offset(y = (-40).dp).size(150.dp), contentAlignment = Alignment.Center) {
                val f by animateFloatAsState(count / 3f, tween(450), label = "cd")
                Canvas(Modifier.fillMaxSize()) {
                    val sw = 12.dp.toPx()
                    drawCircle(Color.White.copy(alpha = .4f), size.minDimension / 2 - sw / 2, style = Stroke(sw))
                    drawArc(Rq.Violet, -90f, 360f * f, false, topLeft = Offset(sw / 2, sw / 2), size = androidx.compose.ui.geometry.Size(size.width - sw, size.height - sw), style = Stroke(sw, cap = StrokeCap.Round))
                }
                T("0:0$count", 38.sp, FontWeight.ExtraBold, Rq.Violet700, family = Baloo)
            }

            // glow + cloud bed + owl
            Box(Modifier.align(Alignment.Center).offset(y = 20.dp).size(300.dp).graphicsLayer { alpha = owlIn * glow }.background(Brush.radialGradient(listOf(Rq.Lav300.copy(alpha = .55f), Color.Transparent)), CircleShape))
            Box(
                Modifier.align(Alignment.Center).offset(y = 60.dp).fillMaxWidth().padding(horizontal = 40.dp).height(200.dp)
                    .graphicsLayer { translationY = bedY * density; alpha = if (phase >= 3) 1f else 0f }
            ) {
                val puff = Brush.verticalGradient(listOf(Color.White, Color(0xFFE4DEFF)))
                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(96.dp).clip(CircleShape).background(Brush.verticalGradient(listOf(Color.White, Color(0xFFDCD5FF)))))
                Box(Modifier.align(Alignment.BottomStart).offset(18.dp, (-40).dp).size(124.dp).clip(CircleShape).background(puff))
                Box(Modifier.align(Alignment.BottomEnd).offset((-24).dp, (-34).dp).size(108.dp).clip(CircleShape).background(puff))

                bubble?.let { b ->
                    Box(Modifier.align(Alignment.TopStart).offset(y = (-36).dp).clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 6.dp)).background(Color.White.copy(alpha = .93f)).padding(horizontal = 14.dp, vertical = 8.dp)) {
                        T(b, 16.sp, FontWeight.Bold, Rq.Ink, family = Baloo)
                    }
                }
                Box(
                    Modifier.align(Alignment.TopCenter).offset(y = (-18).dp).size(190.dp)
                        .graphicsLayer { alpha = owlIn; scaleX = .7f + .3f * owlIn; scaleY = .7f + .3f * owlIn; translationY = hop.value * density }
                        .clip(CircleShape)
                        .press(woke == null && phase >= 6 && sheet.isEmpty()) {
                            val k = pokes % 3; pokes++
                            co.launch {
                                when (k) {
                                    0 -> { mood = Mood.PEEK; delay(1300); mood = Mood.SLEEP }
                                    1 -> { bubble = "ممم… خمس دقايق بعد"; delay(2200); bubble = null }
                                    else -> { mood = Mood.YAWN; bubble = "شششش… البومة نايمة"; delay(1100); mood = Mood.SLEEP; delay(1300); bubble = null }
                                }
                            }
                        }
                        .semanticsLabel(if (woke != null) "البومة صحت" else "البومة نايمة، المسها")
                ) {
                    Owl(mood, Modifier.fillMaxSize(), tilt = -14f, nightcap = woke == null, floating = false, breathing = mood == Mood.SLEEP, feet = false)
                    if (mood == Mood.SLEEP && woke == null) {
                        T("z", (16 + 8 * zz).sp, FontWeight.ExtraBold, Rq.Cream, family = Baloo,
                            modifier = Modifier.align(Alignment.TopEnd).offset(x = (-zz * 26).dp, y = (10 - zz * 56).dp).graphicsLayer { alpha = 1f - zz })
                    }
                }
                Box(Modifier.align(Alignment.BottomStart).offset((-10).dp, 6.dp).size(120.dp, 78.dp).clip(CircleShape).background(Brush.verticalGradient(listOf(Color.White, Color(0xFFE9E4FF)))))
                Box(Modifier.align(Alignment.BottomCenter).offset(y = 10.dp).size(150.dp, 86.dp).clip(CircleShape).background(Brush.verticalGradient(listOf(Color.White, Color(0xFFE6E0FF)))))
                Box(Modifier.align(Alignment.BottomEnd).offset(6.dp, 4.dp).size(118.dp, 74.dp).clip(CircleShape).background(Brush.verticalGradient(listOf(Color.White, Color(0xFFE9E4FF)))))
            }

            // words
            Column(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 76.dp, start = 24.dp, end = 24.dp).graphicsLayer { alpha = textIn; translationY = (1 - textIn) * 30f },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                T(if (woke != null) "رجع وقتك يا بطل!" else "هسه وقت الراحة يا بطل 💜", 30.sp, FontWeight.ExtraBold, if (woke != null) Rq.Ink else Color.White, family = Baloo, align = TextAlign.Center, lineHeight = 38.sp)
                Gap(8.dp)
                T(woke ?: "إذا تريد ترجع، خلي ماما أو بابا يفتحونلك الوقت", 15.sp, color = if (woke != null) Rq.InkSoft else Color.White.copy(alpha = .95f), align = TextAlign.Center)
            }

            // quiet corner actions
            if (phase >= 6 && woke == null) Row(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuietAction("طوارئ", Ico.call) { sheet = "sos"; sosNote = false }
                QuietAction("دخول الوالدين", Ico.lock) { sheet = "pin"; pin = "" }
            }
        }

        val lockedFor = ((Store.pinLockUntil(PIN_SCOPE) - now) / 1000).coerceAtLeast(0)
        Sheet(sheet.isNotEmpty(), { sheet = ""; pin = "" }, dark = true) {
            when (sheet) {
                "pin" -> {
                    Owl(Mood.SHY, Modifier.size(56.dp), floating = false, wings = false, feet = false)
                    Gap(6.dp)
                    T("دخول الوالدين", 21.sp, FontWeight.ExtraBold, Color.White)
                    T(
                        when { lockedFor > 0 -> "حاولت هواية مرات. استنى $lockedFor ثانية"; pinErr -> "الرمز غلط، جرّب مرة ثانية"; else -> "دخّل الرمز مالتك" },
                        14.sp, color = Color(0xFFD9D3FF)
                    )
                    Gap(14.dp)
                    PinDots(pin.length, 6, pinErr, dark = true, optionalFrom = 4)
                    Gap(16.dp)
                    Keypad({ k ->
                        when (k) {
                            "del" -> pin = pin.dropLast(1)
                            "ok" -> {
                                if (Store.paired && com.raqeeb.app.core.Crypto.verifyPin(Store.parentPinSalt, Store.parentPinHash, pin)) {
                                    Store.clearPinFails(PIN_SCOPE); pin = ""; sheet = "menu"
                                } else {
                                    Store.recordPinFail(PIN_SCOPE); pinErr = true
                                    co.launch { delay(700); pin = ""; pinErr = false }
                                }
                            }
                            else -> if (pin.length < 6) pin += k
                        }
                    }, dark = true, showOk = true, okEnabled = pin.length >= 4 && lockedFor == 0L, enabled = lockedFor == 0L)
                }
                "menu" -> {
                    T("هلا بيك", 22.sp, FontWeight.ExtraBold, Color.White)
                    T("شتريد تسوي؟", 15.sp, color = Color(0xFFD9D3FF))
                    Gap(18.dp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(15 to "15 دقيقة", 30 to "30 دقيقة", 60 to "ساعة").forEach { (m, l) ->
                            Box(
                                Modifier.weight(1f).height(72.dp).clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = .1f))
                                    .press { wake(if (m == 60) "انضافت لك ساعة" else "انضافت لك $m دقيقة") { Engine.apply(Engine.apply(it, "add", m), "resume", 0) } },
                                contentAlignment = Alignment.Center
                            ) { T("+ $l", 17.sp, FontWeight.ExtraBold, Color.White, family = Baloo) }
                        }
                    }
                    Gap(12.dp)
                    BigButton("إنهاء وقت الراحة لليوم", { wake("خلصت الاستراحة، استمتع") { Engine.apply(it, "unlock", 0) } })
                    Gap(6.dp)
                    Box(Modifier.heightIn(min = 44.dp).press { sheet = "remove" }.padding(10.dp)) { T("شيل رقيب من هذا الجهاز", 13.sp, FontWeight.Bold, Color(0xFFD9D3FF)) }
                }
                "remove" -> {
                    T("تشيل الحماية من هذا الجهاز؟", 20.sp, FontWeight.ExtraBold, Color.White, align = TextAlign.Center)
                    T("ينفك الربط ويرجع التلفون عادي. تقدر تربطه مرة ثانية بعدين.", 14.sp, color = Color(0xFFD9D3FF), align = TextAlign.Center)
                    Gap(18.dp)
                    BigButton("إي، شيلها", {
                        co.launch {
                            runCatching { ChildSync.sendBye() }
                            LockCtl.release(ctx)
                            Store.clearPairing()
                            woke = "انشالت الحماية"
                        }
                    }, brush = Rq.warm, textColor = Rq.PeachDeep)
                }
                "sos" -> {
                    T("اتصال طوارئ", 21.sp, FontWeight.ExtraBold, Color.White)
                    T("هذا يشتغل دائماً، حتى بوقت الراحة.", 14.sp, color = Color(0xFFD9D3FF))
                    Gap(18.dp)
                    BigButton("افتح الاتصال", {
                        Store.sosUntil = System.currentTimeMillis() + 5 * 60_000
                        runCatching { ctx.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        sheet = ""
                    }, brush = Brush.linearGradient(listOf(Rq.Cream, Rq.Cream)), textColor = Rq.PeachDeep)
                }
            }
            Box(Modifier.heightIn(min = 44.dp).press { sheet = ""; pin = "" }.padding(10.dp)) { T("رجوع", 15.sp, FontWeight.Bold, Color(0xFFD9D3FF)) }
        }
    }
}

@Composable
private fun QuietAction(label: String, icon: String, onClick: () -> Unit) {
    Row(Modifier.heightIn(min = 44.dp).clip(CircleShape).press(onClick = onClick).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, Rq.PeachDeep.copy(alpha = .85f), 15.dp, 2.2f)
        Spacer(Modifier.width(6.dp))
        T(label, 13.sp, FontWeight.Bold, Rq.PeachDeep.copy(alpha = .85f))
    }
}

@Composable
private fun Star(modifier: Modifier, i: Int) {
    val inf = rememberInfiniteTransition(label = "s$i")
    val tw by inf.animateFloat(.35f, 1f, infiniteRepeatable(tween(1200 + (i % 4) * 350, delayMillis = i * 120, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "tw")
    val shine = remember { Animatable(1f) }
    val ring = remember { Animatable(0f) }
    val co = rememberCoroutineScope()
    val sz = listOf(14, 9, 11, 8, 12, 9, 10, 8, 11)[i % 9]
    Box(
        modifier.size(44.dp).clip(CircleShape).press {
            co.launch { shine.animateTo(2.1f, springy()); shine.animateTo(1f, springy()) }
            co.launch { ring.snapTo(0f); ring.animateTo(1f, tween(800)) }
        }.semanticsLabel("نجمة"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(30.dp).graphicsLayer { val s = .3f + ring.value * 1.5f; scaleX = s; scaleY = s; alpha = if (ring.value in 0.01f..0.99f) 1f - ring.value else 0f }) {
            drawCircle(Rq.Cream, size.minDimension / 2 - 2f, style = Stroke(2.dp.toPx()))
        }
        Canvas(Modifier.size(sz.dp).graphicsLayer { alpha = if (shine.value > 1.01f) 1f else tw; scaleX = shine.value * (.75f + tw * .25f); scaleY = shine.value * (.75f + tw * .25f); rotationZ = (shine.value - 1f) * 40f }) {
            val k = size.minDimension / 24f
            scale(k, k, pivot = Offset.Zero) { drawPath(OwlShapes.star, if (i % 3 == 0) Rq.Cream else Color.White) }
        }
    }
}
