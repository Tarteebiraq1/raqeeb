package com.raqeeb.app.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.raqeeb.app.child.ChildSync
import com.raqeeb.app.child.LockCtl
import com.raqeeb.app.core.Crypto
import com.raqeeb.app.core.Engine
import com.raqeeb.app.core.Fmt
import com.raqeeb.app.core.Store
import com.raqeeb.app.net.Proto
import com.raqeeb.app.net.Relay
import com.raqeeb.app.ui.Nav
import com.raqeeb.app.ui.components.BigButton
import com.raqeeb.app.ui.components.Blob
import com.raqeeb.app.ui.components.CircleIconButton
import com.raqeeb.app.ui.components.Gap
import com.raqeeb.app.ui.components.Ico
import com.raqeeb.app.ui.components.Icon
import com.raqeeb.app.ui.components.KidAvatar
import com.raqeeb.app.ui.components.Mood
import com.raqeeb.app.ui.components.Owl
import com.raqeeb.app.ui.components.Spinner
import com.raqeeb.app.ui.components.T
import com.raqeeb.app.ui.components.Twinkle
import com.raqeeb.app.ui.components.press
import com.raqeeb.app.ui.theme.Baloo
import com.raqeeb.app.ui.theme.Rq
import com.raqeeb.app.ui.theme.springy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

/** Re-runs [block] every time the screen comes back to the front (after a settings page). */
@Composable
fun OnResume(block: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) block() }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
}

private class Step(val title: String, val desc: String, val done: Boolean, val action: () -> Unit)

// ---------------------------------------------------------------- setup (done by the parent on the child's phone)
@Composable
fun ChildSetupScreen() {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    OnResume { tick++ }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }
    val pkgUri = Uri.parse("package:${ctx.packageName}")
    val owner = remember(tick) { LockCtl.isOwner(ctx) }
    val steps = remember(tick) {
        buildList {
            if (Build.VERSION.SDK_INT >= 33) add(Step("الإشعارات", "حتى يوصل للطفل لما يتغير وقته", LockCtl.notificationsOn(ctx)) {
                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            })
            add(Step("الظهور فوق التطبيقات", "حتى تطلع شاشة الراحة بوقتها", LockCtl.overlayOn(ctx)) {
                ctx.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkgUri))
            })
            if (!owner) add(Step("خدمة حماية رقيب", "من «إمكانية الوصول» فعّل «رقيب». إذا طلع «إعداد مقيّد»: معلومات التطبيق ← ⋮ ← اسمح بالإعدادات المقيدة", LockCtl.accessibilityOn(ctx)) {
                ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            })
            if (!owner) add(Step("منع حذف رقيب", "تفعيل «مدير الجهاز» حتى ما ينحذف بسهولة", LockCtl.isAdmin(ctx)) {
                ctx.startActivity(LockCtl.adminIntent(ctx))
            })
            add(Step("يشتغل بالخلفية", "حتى ما يوقفه موفّر البطارية", LockCtl.batteryOk(ctx)) {
                runCatching {
                    @Suppress("BatteryLife")
                    ctx.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkgUri))
                }
            })
        }
    }
    val allDone = steps.all { it.done }
    Box(Modifier.fillMaxSize().background(Rq.parentBg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Owl(Mood.OPEN, Modifier.size(64.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    T("تجهيز جهاز ${Store.name}", 24.sp, FontWeight.ExtraBold)
                    T("هذي الخطوات يسويها بابا أو ماما مرة وحدة", 14.sp, color = Rq.InkSoft)
                }
            }
            Gap(18.dp)
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(if (owner) Rq.primary else Brush.linearGradient(listOf(Rq.Peach100, Rq.Peach100))).padding(18.dp)
            ) {
                Column {
                    T(if (owner) "القفل الكامل مفعّل" else "حماية عادية", 17.sp, FontWeight.ExtraBold, if (owner) Color.White else Rq.PeachText)
                    Gap(4.dp)
                    T(
                        if (owner) "رقيب هو مدير هذا الجهاز. بوقت الراحة ما يقدر الطفل يطلع لأي تطبيق، وتبقى مكالمات الطوارئ شغّالة."
                        else "شاشة الراحة ترجع كلما انفتح تطبيق ثاني. للقفل الكامل لازم إعداد من الكمبيوتر على جهاز بلا حساب Google (شوف دليل التثبيت).",
                        14.sp, color = if (owner) Color.White else Color(0xFF6B3415)
                    )
                }
            }
            Gap(18.dp)
            steps.forEach { s ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = .85f))
                        .press(!s.done, onClick = s.action).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(30.dp).clip(CircleShape).background(if (s.done) Rq.primary else Brush.linearGradient(listOf(Rq.Lav100, Rq.Lav100))),
                        contentAlignment = Alignment.Center
                    ) { if (s.done) Icon(Ico.check, Color.White, 16.dp, 3f) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        T(s.title, 16.sp, FontWeight.Bold)
                        T(s.desc, 13.sp, color = Rq.InkSoft)
                    }
                    if (!s.done) T("فعّل", 15.sp, FontWeight.ExtraBold, Rq.Violet600)
                }
            }
            Gap(22.dp)
            BigButton(if (allDone) "كمّل" else "كمّل هسه وأكمل بعدين", {
                Store.setupDone = true
                if (Store.paired) { LockCtl.startGuard(ctx); Nav.root("childHome") } else Nav.root("link")
            }, height = 58.dp)
        }
    }
}

// ---------------------------------------------------------------- link code
@Composable
fun LinkCodeScreen() {
    val ctx = LocalContext.current
    var code by remember { mutableStateOf(Store.pairCode) }
    var until by remember { mutableLongStateOf(Store.pairCodeUntil) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var linked by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    val co = rememberCoroutineScope()

    fun newCode() {
        code = Crypto.pairCode(); until = System.currentTimeMillis() + 15 * 60_000
        Store.pairCode = code; Store.pairCodeUntil = until
    }
    if (code.isEmpty() || until < now) LaunchedEffect(Unit) { newCode() }

    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    // Listen for the parent's offer on the code's private topic.
    LaunchedEffect(code) {
        if (code.isEmpty()) return@LaunchedEffect
        var since = "15m"
        while (!linked) {
            val msgs = Relay.poll(Proto.pairTopic(code), since)
            if (msgs != null) for (m in msgs) {
                since = m.id
                val o = runCatching { JSONObject(m.body) }.getOrNull() ?: continue
                if (o.optString("t") != "pair") continue
                if (System.currentTimeMillis() - o.optLong("ts") > 15 * 60_000) continue
                val secret = o.optString("k"); if (secret.length < 16) continue
                Store.savePairing(secret, o.optString("pn"), o.optString("ps"), o.optString("ph"), System.currentTimeMillis() / 1000)
                Relay.publish(Proto.pairTopic(code), Proto.pairAck(secret, Store.name, Store.boy, Build.MODEL))
                Store.pairCode = ""
                ChildSync.sendStatus(ctx)
                LockCtl.startGuard(ctx)
                linked = true
                break
            }
            delay(3000)
        }
    }

    Box(Modifier.fillMaxSize().background(Rq.dawn).statusBarsPadding()) {
        Blob(Rq.Lav300.copy(alpha = .55f), 340.dp, Modifier.align(Alignment.BottomStart).offset((-100).dp, 120.dp))
        if (!linked) Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            BackRow({ if (!Nav.back()) Nav.root("childHome") })
            Gap(10.dp)
            T("خلي بابا أو ماما\nيكتبون هذا الرمز", 30.sp, FontWeight.ExtraBold, family = Baloo, align = TextAlign.Center, lineHeight = 40.sp)
            Gap(70.dp)
            Box(contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(Color.White).padding(top = 30.dp, bottom = 20.dp, start = 14.dp, end = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            code.forEachIndexed { i, c ->
                                if (i == 3) Box(Modifier.width(10.dp).height(5.dp).clip(CircleShape).background(Rq.Lav200))
                                Box(
                                    Modifier.size(42.dp, 58.dp).clip(RoundedCornerShape(16.dp)).background(if (i < 3) Color(0xFFFFF1E8) else Rq.Lav50),
                                    contentAlignment = Alignment.Center
                                ) { T(c.toString(), 30.sp, FontWeight.ExtraBold, if (i < 3) Color(0xFFB04F18) else Rq.Violet600, family = Baloo) }
                            }
                        }
                    }
                    Gap(18.dp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            Modifier.height(46.dp).clip(CircleShape).background(Rq.primary).press {
                                val cm = ctx.getSystemService(ClipboardManager::class.java)
                                cm.setPrimaryClip(ClipData.newPlainText("raqeeb", code))
                                copied = true; co.launch { delay(1600); copied = false }
                            }.padding(horizontal = 22.dp), contentAlignment = Alignment.Center
                        ) { T(if (copied) "انتسخ ✓" else "نسخ", 15.sp, FontWeight.Bold, Color.White) }
                        Box(
                            Modifier.height(46.dp).clip(CircleShape).background(Rq.Lav50).press { newCode() }.padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) { T("رمز جديد", 15.sp, FontWeight.Bold, Rq.Violet600) }
                    }
                    Gap(12.dp)
                    val left = ((until - now) / 1000).coerceAtLeast(0)
                    T("يخلص بعد %02d:%02d".format(left / 60, left % 60), 14.sp, color = Rq.InkSoft)
                }
                Owl(Mood.OPEN, Modifier.offset(y = (-92).dp).size(128.dp), wings = false, feet = false)
            }
            Gap(24.dp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spinner(Rq.Violet, 18.dp)
                Spacer(Modifier.width(10.dp))
                T("ننتظر بابا يكتب الرمز…", 18.sp, FontWeight.Bold, Rq.Violet700, family = Baloo)
            }
            Gap(8.dp)
            T("خلي التلفون مفتوح على هالشاشة والنت شغّال", 13.sp, color = Rq.InkSoft)
        } else Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Confetti()
            Owl(Mood.HAPPY, Modifier.size(190.dp), waving = true)
            Gap(20.dp)
            T("تم! 🎉", 32.sp, FontWeight.ExtraBold, family = Baloo)
            T("صرت مربوط ويا ${Store.parentName}", 18.sp, color = Rq.InkSoft)
            Gap(36.dp)
            BigButton("يلا نبدي!", { Nav.root("childHome") }, brush = Rq.warm, textColor = Rq.PeachDeep, height = 60.dp, family = Baloo)
        }
    }
}

@Composable
fun Confetti() {
    val cols = listOf(Rq.Peach, Rq.Lavender, Rq.Violet, Rq.Blush, Rq.PeachLight)
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) { anim.animateTo(1f, tween(3200, easing = LinearEasing)) }
    Canvas(Modifier.fillMaxWidth().height(1.dp)) {
        val h = 900.dp.toPx()
        repeat(18) { i ->
            val x = (i * 53 % 380).dp.toPx()
            val y = -40f + anim.value * h * (0.8f + (i % 5) * .08f)
            drawRect(cols[i % 5], Offset(x, y - 300.dp.toPx()), androidx.compose.ui.geometry.Size(if (i % 2 == 0) 12f else 8f, if (i % 2 == 0) 8f else 14f) * density / 2f, alpha = 1f - anim.value * .3f)
        }
    }
}

// ---------------------------------------------------------------- child home
@Composable
fun ChildHomeScreen() {
    val ctx = LocalContext.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var poked by remember { mutableIntStateOf(0) }
    var pokeUntil by remember { mutableLongStateOf(0L) }
    var notesOpen by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    LaunchedEffect(Unit) { if (Store.paired) LockCtl.startGuard(ctx) }
    val s = remember(now) { Engine.rollover(Store.childState(), Store.today()) }
    val paired = Store.paired
    val rem = Engine.remainingSec(s)
    val total = (s.limitMin * 60L + s.bonusSec).coerceAtLeast(1)
    val frac = if (s.freeToday) 1f else (rem.toFloat() / total).coerceIn(0f, 1f)
    val happy = now < Store.happyUntil || now < pokeUntil
    val pokeLines = listOf("هيهي! دغدغتني", "البومة مشتاقتلك!", "شلونك اليوم؟")
    val (bubble, mood) = when {
        now < pokeUntil -> pokeLines[(poked - 1).coerceAtLeast(0) % 3] to Mood.HAPPY
        now < Store.happyUntil -> "ياي! زادلك وقت" to Mood.HAPPY
        !paired -> "اربطني ويا بابا أو ماما" to Mood.OPEN
        s.freeToday -> "وقتك مفتوح اليوم، استمتع!" to Mood.HAPPY
        s.paused -> "هسه وقت استراحة" to Mood.SLEEP
        rem <= 0 -> "أحسنت يا شاطر! خلص وقت اليوم 💛" to Mood.HAPPY
        frac > .5f -> "يلا استمتع بوقتك" to Mood.OPEN
        rem > 15 * 60 -> "باقي عندك وقت حلو!" to Mood.OPEN
        else -> "باقي شوية ونرتاح 🌱" to Mood.DROWSY
    }
    val ring by animateFloatAsState(frac, tween(900), label = "ring")
    val hop = remember { Animatable(0f) }
    LaunchedEffect(happy) { if (happy) { hop.animateTo(-22f, springy()); hop.animateTo(0f, springy()) } }

    Box(Modifier.fillMaxSize().background(Rq.childSky).statusBarsPadding()) {
        Blob(Color.White.copy(alpha = .7f), 360.dp, Modifier.offset((-140).dp, 180.dp))
        Blob(Rq.PeachLight.copy(alpha = .5f), 340.dp, Modifier.align(Alignment.BottomEnd).offset(100.dp, 80.dp), 24000)
        Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                KidAvatar(Store.boy, 48.dp)
                Spacer(Modifier.width(10.dp))
                T("هلا بالبطل!", 28.sp, FontWeight.ExtraBold, family = Baloo, modifier = Modifier.weight(1f))
                if (!LockCtl.guarded(ctx) && paired) CircleIconButton("الحماية ناقصة", { Nav.go("childSetup") }) { Icon(Ico.shield, Rq.Peach, 20.dp) }
            }
            Gap(16.dp)
            Box(Modifier.height(46.dp), contentAlignment = Alignment.BottomCenter) {
                Box(
                    Modifier.clip(RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp)).background(Color.White.copy(alpha = .8f))
                        .border(1.dp, Color.White, RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp)).padding(horizontal = 18.dp, vertical = 8.dp)
                ) { T(bubble, 18.sp, FontWeight.Bold, family = Baloo) }
            }
            Gap(8.dp)
            Box(Modifier.size(288.dp), contentAlignment = Alignment.Center) {
                Twinkle(Modifier.align(Alignment.TopStart).padding(6.dp).size(18.dp), Rq.Peach)
                Twinkle(Modifier.align(Alignment.BottomEnd).padding(bottom = 30.dp).size(12.dp), Rq.Violet, 3600, 900)
                Canvas(Modifier.fillMaxSize()) {
                    val sw = 18.dp.toPx(); val r = size.minDimension / 2 - sw / 2
                    drawCircle(Color.White.copy(alpha = .5f), r)
                    drawCircle(Color.White.copy(alpha = .75f), r, style = Stroke(sw))
                    drawArc(
                        Brush.sweepGradient(listOf(Rq.Peach, Rq.Lavender, Rq.Violet, Rq.Peach)), -90f, 360f * ring, false,
                        topLeft = Offset(sw / 2, sw / 2), size = androidx.compose.ui.geometry.Size(size.width - sw, size.height - sw),
                        style = Stroke(sw, cap = StrokeCap.Round)
                    )
                }
                Box(
                    Modifier.size(200.dp).graphicsLayer { translationY = hop.value * density }.clip(CircleShape)
                        .press { poked++; pokeUntil = System.currentTimeMillis() + 1800 }
                ) {
                    Owl(mood, Modifier.fillMaxSize(), breathing = mood == Mood.SLEEP)
                }
            }
            Gap(6.dp)
            if (s.freeToday) T("وقت مفتوح", 48.sp, FontWeight.ExtraBold, Rq.Violet700, family = Baloo)
            else CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(verticalAlignment = Alignment.Bottom) {
                    T("%d:%02d".format(rem / 3600, (rem % 3600) / 60), 64.sp, FontWeight.ExtraBold, Rq.Violet700, family = Baloo, lineHeight = 70.sp)
                    T(":%02d".format(rem % 60), 22.sp, FontWeight.Bold, Rq.Lavender, family = Baloo, modifier = Modifier.padding(bottom = 12.dp))
                }
            }
            T(if (rem <= 0 && !s.freeToday) "خلص وقت اليوم" else if (s.freeToday) "لباقي اليوم" else "باقي من وقتك: ${Fmt.mins(((rem + 59) / 60).toInt())}", 16.sp, FontWeight.Medium, Rq.InkSoft)
            Gap(14.dp)
            if (paired) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(if (ChildSync.lastOk > now - 120_000) "متصل" else "غير متصل")
                Chip("${Store.parentName} وياك 💛")
            }
            Gap(4.dp)
            val notes = remember(now / 5000) { Store.notices() }
            if (notes.isNotEmpty()) Row(
                Modifier.heightIn(min = 44.dp).clip(CircleShape).press { notesOpen = !notesOpen }.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Ico.bell, Rq.InkSoft, 16.dp)
                Spacer(Modifier.width(8.dp))
                T("آخر رسالة: ${notes.first().text}", 14.sp, color = Rq.InkSoft)
            }
            Spacer(Modifier.weight(1f))
            if (!paired) BigButton("اربطني ويا بابا أو ماما", { Nav.go("link") }, brush = Rq.warm, textColor = Rq.PeachDeep, family = Baloo)
        }
        AnimatedVisibility(notesOpen, Modifier.align(Alignment.BottomCenter).padding(22.dp), enter = fadeIn() + slideInVertically(springy()) { it / 3 }, exit = fadeOut()) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White.copy(alpha = .92f)).press { notesOpen = false }.padding(16.dp)) {
                Store.notices().take(4).forEach { n ->
                    Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(Rq.Peach))
                        Spacer(Modifier.width(10.dp))
                        T(n.text, 15.sp, modifier = Modifier.weight(1f))
                        T(Fmt.time(n.at), 12.sp, color = Rq.Muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun Chip(text: String) {
    Box(
        Modifier.height(36.dp).clip(CircleShape).background(Color.White.copy(alpha = .6f)).border(1.dp, Color.White, CircleShape).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) { T(text, 14.sp, FontWeight.Bold, Rq.Violet700) }
}
