package com.raqeeb.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raqeeb.app.core.Crypto
import com.raqeeb.app.core.Fmt
import com.raqeeb.app.core.Kid
import com.raqeeb.app.core.Store
import com.raqeeb.app.ui.Nav
import com.raqeeb.app.ui.components.BigButton
import com.raqeeb.app.ui.components.Blob
import com.raqeeb.app.ui.components.CircleIconButton
import com.raqeeb.app.ui.components.Gap
import com.raqeeb.app.ui.components.Ico
import com.raqeeb.app.ui.components.Icon
import com.raqeeb.app.ui.components.KidAvatar
import com.raqeeb.app.ui.components.Keypad
import com.raqeeb.app.ui.components.Mood
import com.raqeeb.app.ui.components.Owl
import com.raqeeb.app.ui.components.PillField
import com.raqeeb.app.ui.components.PinDots
import com.raqeeb.app.ui.components.Sheet
import com.raqeeb.app.ui.components.Spinner
import com.raqeeb.app.ui.components.T
import com.raqeeb.app.ui.components.Toast
import com.raqeeb.app.ui.components.press
import com.raqeeb.app.ui.theme.Baloo
import com.raqeeb.app.ui.theme.Rq
import com.raqeeb.app.ui.theme.springy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object ParentUi {
    var selected by mutableStateOf("")
    var toast by mutableStateOf<String?>(null)
    const val NET_FAIL = "ما قدرنا نتصل بالجهاز، راح نحاول مرة ثانية"
}

private fun online(k: Kid) = System.currentTimeMillis() - k.lastSeen < 3 * 60_000

@Composable
private fun rememberKids(): List<Kid> {
    val v = Nav.version
    return remember(v) { Store.kids() }
}

/** Wraps every parent screen: background sync, the floating nav bar and the toast. */
@Composable
fun ParentShell(tab: String, content: @Composable BoxScope.() -> Unit) {
    val co = rememberCoroutineScope()
    LaunchedEffect(Unit) { while (true) { runCatching { ParentRepo.syncAll() }; delay(10_000) } }
    LaunchedEffect(ParentUi.toast) { if (ParentUi.toast != null) { delay(2600); ParentUi.toast = null } }
    Box(Modifier.fillMaxSize().background(Rq.parentBg)) {
        Blob(Rq.PeachLight.copy(alpha = .35f), 300.dp, Modifier.align(Alignment.TopEnd).offset(80.dp, (-120).dp), 22000)
        Box(Modifier.fillMaxSize().statusBarsPadding(), content = content)
        Row(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp).fillMaxWidth()
                .shadow(16.dp, CircleShape, spotColor = Rq.Violet.copy(alpha = .3f)).clip(CircleShape)
                .background(Color.White.copy(alpha = .9f)).border(1.dp, Color.White, CircleShape).padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(Triple("parentHome", "الرئيسية", Ico.home), Triple("timer", "المؤقت", Ico.clock), Triple("devices", "الأجهزة", Ico.phone), Triple("settings", "الإعدادات", Ico.sliders)).forEach { (r, label, ic) ->
                val on = r == tab
                val c by animateColorAsState(if (on) Color.White else Rq.InkSoft, label = "c")
                Column(
                    Modifier.weight(1f).height(54.dp).clip(CircleShape).background(if (on) Rq.primary else SolidColor(Color.Transparent))
                        .press { if (!on) Nav.root(r) },
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                ) {
                    Icon(ic, c, 20.dp)
                    T(label, 12.sp, FontWeight.Bold, c)
                }
            }
        }
        Toast(ParentUi.toast)
    }
}

// ---------------------------------------------------------------- home
@Composable
fun ParentHomeScreen() = ParentShell("parentHome") {
    val kids = rememberKids()
    val co = rememberCoroutineScope()
    if (ParentUi.selected.isEmpty() || kids.none { it.id == ParentUi.selected }) ParentUi.selected = kids.firstOrNull()?.id ?: ""
    val kid = kids.firstOrNull { it.id == ParentUi.selected }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 120.dp)) {
        val day = SimpleDateFormat("EEEE", Locale("ar")).format(Date())
        T(day, 14.sp, color = Rq.InkSoft)
        T("هلا بيك، ${Store.name}", 26.sp, FontWeight.ExtraBold)
        Gap(18.dp)
        if (kids.isEmpty()) {
            EmptyKids()
            return@Column
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
            kids.forEach { k ->
                val on = k.id == ParentUi.selected
                val sc by animateFloatAsState(if (on) 1.06f else 1f, springy(), label = "s")
                Column(Modifier.press { ParentUi.selected = k.id }, horizontalAlignment = Alignment.CenterHorizontally) {
                    KidAvatar(k.boy, (62 * sc).dp, ring = if (on) Brush.linearGradient(listOf(Rq.Peach, Rq.Lavender)) else null)
                    T(k.name, 14.sp, if (on) FontWeight.ExtraBold else FontWeight.Medium)
                }
            }
            Column(Modifier.press { Nav.root("devices") }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(62.dp).clip(CircleShape).border(2.dp, Rq.Lav300, CircleShape), contentAlignment = Alignment.Center) { Icon(Ico.plus, Rq.Violet, 22.dp, 2.4f) }
                T("أضف طفل", 14.sp, color = Rq.InkSoft)
            }
        }
        Gap(18.dp)
        kid ?: return@Column
        val st = kid.status
        val dim = st?.paused == true || st?.locked == true
        Column(
            Modifier.fillMaxWidth().shadow(18.dp, RoundedCornerShape(32.dp), spotColor = Rq.Violet.copy(alpha = .35f)).clip(RoundedCornerShape(32.dp))
                .background(if (dim) Brush.linearGradient(listOf(Color(0xFFA79CE6), Color(0xFF7D72C4))) else Brush.linearGradient(listOf(Rq.Lavender, Rq.Violet)))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                T(kid.model.ifEmpty { "جهاز ${kid.name}" }, 14.sp, color = Color.White.copy(alpha = .9f), modifier = Modifier.weight(1f))
                Box(Modifier.clip(CircleShape).background(Color.White.copy(alpha = .2f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                    T(if (online(kid)) "متصل" else "غير متصل", 13.sp, FontWeight.Bold, Color.White)
                }
            }
            Gap(16.dp)
            T("باقي من وقته", 14.sp, color = Color.White.copy(alpha = .9f))
            T(
                when { st == null -> "—"; st.free -> "مفتوح لليوم"; st.paused -> "موقوف"; else -> Fmt.short(st.remSec) },
                44.sp, FontWeight.ExtraBold, Color.White, family = Baloo, lineHeight = 52.sp
            )
            T(
                when {
                    st == null -> "ننتظر أول تحديث من جهازه"
                    !online(kid) -> "آخر تحديث ${Fmt.ago(kid.lastSeen)}"
                    st.locked && !st.paused -> "خلص وقته اليوم ودخل وقت الراحة"
                    else -> "من ${Fmt.mins(st.limitMin)} اليوم"
                }, 15.sp, color = Color.White.copy(alpha = .92f)
            )
            Gap(14.dp)
            val frac = if (st == null || st.limitMin == 0) 0f else (st.remSec / (st.limitMin * 60f)).coerceIn(0f, 1f)
            val w by animateFloatAsState(frac, springy(), label = "w")
            Box(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(Color.White.copy(alpha = .25f))) {
                Box(Modifier.fillMaxWidth(w).fillMaxHeight().clip(CircleShape).background(Color.White))
            }
            Gap(18.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier.weight(1f).height(54.dp).clip(CircleShape).background(Color.White).press { Nav.root("timer") },
                    contentAlignment = Alignment.Center
                ) { T("حدد الوقت", 16.sp, FontWeight.Bold, Rq.Violet700) }
                val paused = st?.paused == true
                Box(
                    Modifier.weight(1f).height(54.dp).clip(CircleShape).background(Color.White.copy(alpha = .18f)).border(1.dp, Color.White.copy(alpha = .45f), CircleShape)
                        .press {
                            co.launch {
                                val ok = ParentRepo.send(kid, if (paused) "resume" else "pause", 0, logText = if (paused) "رجع الوقت" else "وقف الاستخدام")
                                ParentUi.toast = if (!ok) ParentUi.NET_FAIL else if (paused) "رجع الوقت" else "تم إيقاف الاستخدام"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) { T(if (paused) "رجع الوقت" else "وقف الاستخدام", 16.sp, FontWeight.Bold, Color.White) }
            }
            Gap(10.dp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                listOf(15, -15).forEach { m ->
                    Box(
                        Modifier.padding(horizontal = 4.dp).height(40.dp).clip(CircleShape).background(Color.White.copy(alpha = .14f))
                            .press {
                                co.launch {
                                    val ok = ParentRepo.send(kid, "add", m, logText = if (m > 0) "+15 دقيقة" else "−15 دقيقة")
                                    ParentUi.toast = if (ok) "تم تحديث الوقت" else ParentUi.NET_FAIL
                                }
                            }.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) { T(if (m > 0) "+15 دقيقة" else "−15 دقيقة", 14.sp, FontWeight.Bold, Color.White) }
                }
            }
        }
        Gap(26.dp)
        T("استخدام ${kid.name} هالأسبوع", 17.sp, FontWeight.ExtraBold)
        WeekBars(kid)
        Gap(24.dp)
        T("آخر العمليات", 17.sp, FontWeight.ExtraBold)
        val log = remember(Nav.version) { Store.log().take(4) }
        if (log.isEmpty()) T("بعد ما سويت شي اليوم", 14.sp, color = Rq.InkSoft, modifier = Modifier.padding(vertical = 10.dp))
        log.forEach { l ->
            Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(if (l.kind == "add") Rq.Peach else Rq.Lavender))
                Spacer(Modifier.width(12.dp))
                T("${l.kid} · ${l.text}", 15.sp, modifier = Modifier.weight(1f))
                T(Fmt.time(l.at), 13.sp, color = Rq.Muted)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFEDEAFB)))
        }
    }
}

@Composable
private fun EmptyKids() {
    Column(Modifier.fillMaxWidth().padding(top = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Owl(Mood.OPEN, Modifier.size(150.dp), waving = true)
        Gap(14.dp)
        T("بعد ما ربطت أي طفل", 22.sp, FontWeight.ExtraBold)
        T("افتح رقيب على جهاز طفلك، وراح يطلعلك رمز تكتبه هنا", 15.sp, color = Rq.InkSoft, align = TextAlign.Center)
        Gap(22.dp)
        BigButton("أضف طفل", { Nav.root("devices") })
    }
}

@Composable
private fun WeekBars(kid: Kid) {
    val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
    val names = listOf("ح", "ن", "ث", "ر", "خ", "ج", "س")
    val days = (6 downTo 0).map { back -> Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -back) } }
    val vals = days.map { (kid.history[fmt.format(it.time)] ?: 0L) }
    val max = (vals.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val today = vals.last()
    val yest = vals[5]
    T(
        if (today == 0L && vals.all { it == 0L }) "راح تبين الأرقام بعد أول يوم استخدام"
        else "اليوم ${Fmt.short(today)}" + if (yest > 0 && today < yest) "، أقل من البارحة" else "",
        15.sp, color = Rq.InkSoft
    )
    Gap(12.dp)
    Row(Modifier.fillMaxWidth().height(90.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
        days.forEachIndexed { i, c ->
            val h by animateFloatAsState((vals[i].toFloat() / max), springy(), label = "b")
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.widthIn(max = 22.dp).fillMaxWidth().height((8 + 56 * h).dp).clip(RoundedCornerShape(8.dp))
                        .background(if (i == 6) Rq.warm else SolidColor(Color(0xFFDDD7FB)))
                )
                Gap(6.dp)
                T(names[c.get(Calendar.DAY_OF_WEEK) - 1], 12.sp, if (i == 6) FontWeight.ExtraBold else FontWeight.Medium, if (i == 6) Rq.Ink else Rq.Muted)
            }
        }
    }
}

// ---------------------------------------------------------------- timer
@Composable
fun TimerScreen() = ParentShell("timer") {
    val kids = rememberKids()
    val co = rememberCoroutineScope()
    if (ParentUi.selected.isEmpty() || kids.none { it.id == ParentUi.selected }) ParentUi.selected = kids.firstOrNull()?.id ?: ""
    val kid = kids.firstOrNull { it.id == ParentUi.selected }
    var limitMode by remember { mutableStateOf(true) }
    var mins by remember(ParentUi.selected, limitMode) {
        mutableIntStateOf(if (limitMode) (kid?.status?.limitMin ?: 120) else ((kid?.status?.remSec ?: 3600L) / 60).toInt())
    }
    var custom by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf<Boolean?>(null) }
    var sending by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 120.dp)) {
        T("حدد وقت الاستخدام", 26.sp, FontWeight.ExtraBold)
        Gap(14.dp)
        if (kid == null) { EmptyKids(); return@Column }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            kids.forEach { k ->
                val on = k.id == kid.id
                Box(
                    Modifier.height(42.dp).clip(CircleShape).background(if (on) Rq.Ink else Color.White.copy(alpha = .75f)).press { ParentUi.selected = k.id }.padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) { T(k.name, 15.sp, FontWeight.Bold, if (on) Color.White else Rq.InkSoft) }
            }
        }
        Gap(14.dp)
        Segmented(listOf("الحد اليومي", "وقت اليوم بس"), if (limitMode) 0 else 1) { limitMode = it == 0 }
        Gap(18.dp)
        Box(Modifier.size(200.dp).align(Alignment.CenterHorizontally), contentAlignment = Alignment.Center) {
            val frac by animateFloatAsState(mins / 300f, springy(), label = "f")
            Canvas(Modifier.fillMaxSize()) {
                val sw = 16.dp.toPx()
                drawCircle(Color.White, size.minDimension / 2 - sw / 2)
                drawCircle(Color(0xFFEEEAFD), size.minDimension / 2 - sw / 2, style = Stroke(sw))
                drawArc(
                    Brush.sweepGradient(listOf(Rq.Peach, Rq.Lavender, Rq.Violet, Rq.Peach)), -90f, 360f * frac, false,
                    topLeft = Offset(sw / 2, sw / 2), size = androidx.compose.ui.geometry.Size(size.width - sw, size.height - sw), style = Stroke(sw, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                T(if (mins == 0) "إيقاف" else Fmt.short(mins * 60L), 36.sp, FontWeight.ExtraBold, family = Baloo)
                T(if (mins == 0) "ما راح يبقى وقت" else Fmt.mins(mins), 14.sp, color = Rq.InkSoft)
            }
        }
        Gap(10.dp)
        T(if (limitMode) "يتجدد كل يوم الساعة 12 بالليل" else "يتغير لليوم بس، وباچر يرجع الحد اليومي", 14.sp, color = Rq.InkSoft, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Gap(18.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15 to "15 دقيقة", 30 to "30 دقيقة", 60 to "ساعة", 120 to "ساعتين").forEach { (m, l) ->
                val on = m == mins
                Box(
                    Modifier.weight(1f).height(64.dp).clip(RoundedCornerShape(22.dp))
                        .background(if (on) Rq.primary else SolidColor(Color.White.copy(alpha = .85f)))
                        .press { mins = m; custom = false },
                    contentAlignment = Alignment.Center
                ) { T(l, 15.sp, FontWeight.ExtraBold, if (on) Color.White else Rq.Ink, align = TextAlign.Center) }
            }
        }
        Gap(10.dp)
        Box(
            Modifier.fillMaxWidth().height(48.dp).clip(CircleShape)
                .background(if (custom) SolidColor(Rq.Ink) else SolidColor(Color.Transparent))
                .border(1.5.dp, if (custom) Rq.Ink else Rq.Lav200, CircleShape).press { custom = !custom },
            contentAlignment = Alignment.Center
        ) { T("وقت مخصص", 15.sp, FontWeight.Bold, if (custom) Color.White else Rq.Violet600) }
        AnimatedVisibility(custom, enter = expandVertically(springy()) + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Row(Modifier.padding(top = 10.dp).clip(RoundedCornerShape(24.dp)).background(Color.White.copy(alpha = .85f)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).clip(CircleShape).background(Rq.Lav50).press { mins = (mins - 5).coerceAtLeast(0) }, contentAlignment = Alignment.Center) { Icon(Ico.minus, Rq.Violet600, 20.dp, 2.8f) }
                Slider(
                    value = mins.toFloat(), onValueChange = { mins = (it / 5).toInt() * 5 }, valueRange = 0f..300f,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    colors = SliderDefaults.colors(thumbColor = Rq.Violet, activeTrackColor = Rq.Lavender, inactiveTrackColor = Color(0xFFEEEAFD))
                )
                Box(Modifier.size(46.dp).clip(CircleShape).background(Rq.Lav50).press { mins = (mins + 5).coerceAtMost(300) }, contentAlignment = Alignment.Center) { Icon(Ico.plus, Rq.Violet600, 20.dp, 2.8f) }
            }
        }
        Gap(22.dp)
        BigButton("ثبّت الوقت لـ${kid.name}", {
            sending = true
            co.launch {
                val type = if (limitMode) "limit" else "remain"
                val text = (if (limitMode) "حد يومي: " else "وقت اليوم: ") + Fmt.mins(mins)
                sheet = ParentRepo.send(kid, type, mins, logText = text)
                sending = false
            }
        }, loading = sending, height = 60.dp)
    }
    Sheet(sheet != null, { sheet = null }) {
        val ok = sheet == true
        Box(Modifier.size(76.dp).clip(CircleShape).background(if (ok) Rq.warm else SolidColor(Rq.Lav100)), contentAlignment = Alignment.Center) {
            Icon(if (ok) Ico.check else Ico.clock, if (ok) Color.White else Rq.Violet, 36.dp, 2.8f)
        }
        Gap(14.dp)
        T(if (ok) "تم تحديث الوقت" else "انحفظ، وراح نرسله", 22.sp, FontWeight.ExtraBold)
        T(
            if (ok) "يوصل لجهاز ${kid?.name ?: ""} خلال ثواني" else ParentUi.NET_FAIL,
            15.sp, color = Rq.InkSoft, align = TextAlign.Center
        )
        Gap(20.dp)
        BigButton("رجوع للرئيسية", { sheet = null; Nav.root("parentHome") })
        Box(Modifier.heightIn(min = 44.dp).press { sheet = null }.padding(10.dp)) { T("عدّل مرة ثانية", 15.sp, FontWeight.Bold, Rq.Violet600) }
    }
}

// ---------------------------------------------------------------- devices
@Composable
fun DevicesScreen() = ParentShell("devices") {
    val kids = rememberKids()
    val co = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    var open by remember { mutableStateOf("") }
    var removing by remember { mutableStateOf<Kid?>(null) }
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 120.dp)) {
        T("الأجهزة", 26.sp, FontWeight.ExtraBold)
        T(if (kids.isEmpty()) "ما في أطفال مربوطين بعد" else "${kids.size} أطفال مربوطين بحسابك", 15.sp, color = Rq.InkSoft)
        Gap(44.dp)
        Box {
            Column(
                Modifier.fillMaxWidth().shadow(16.dp, RoundedCornerShape(30.dp), spotColor = Rq.Violet.copy(alpha = .3f)).clip(RoundedCornerShape(30.dp))
                    .background(Brush.linearGradient(listOf(Rq.Lavender, Rq.Violet))).padding(18.dp)
            ) {
                T("أضف طفل", 18.sp, FontWeight.ExtraBold, Color.White)
                T("دخل الرمز اللي يطلع على جهاز طفلك", 14.sp, color = Color.White.copy(alpha = .92f), modifier = Modifier.widthIn(max = 230.dp))
                Gap(14.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    PillField(code, { code = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(6) }, "K7M4P2", Modifier.weight(1f), ltr = true, center = true, big = true)
                    Box(
                        Modifier.size(88.dp, 56.dp).clip(CircleShape).background(Rq.Ink).press(!busy) {
                            busy = true; msg = "نتأكد من الرمز… خلي الطفل فاتح شاشة الرمز"
                            co.launch {
                                val (kid, err) = ParentRepo.pair(code)
                                busy = false
                                if (kid != null) { msg = "هلا ${kid.name}! تم الربط"; code = ""; ParentUi.selected = kid.id; open = kid.id } else msg = err
                            }
                        },
                        contentAlignment = Alignment.Center
                    ) { if (busy) Spinner(Color.White) else T("ربط", 16.sp, FontWeight.Bold, Color.White) }
                }
                msg?.let { Gap(10.dp); T(it, 14.sp, FontWeight.Medium, Color.White) }
            }
            Owl(Mood.OPEN, Modifier.align(Alignment.TopStart).offset(x = 18.dp, y = (-46).dp).size(84.dp), tilt = -6f, light = true, wings = false, feet = false)
        }
        Gap(20.dp)
        kids.forEach { k ->
            val isOpen = open == k.id
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(if (isOpen) Color.White.copy(alpha = .7f) else Color.Transparent)) {
                Row(Modifier.fillMaxWidth().press { open = if (isOpen) "" else k.id }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    KidAvatar(k.boy, 52.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        T(k.name, 17.sp, FontWeight.ExtraBold)
                        T(k.model, 13.sp, color = Rq.InkSoft)
                    }
                    val on = online(k)
                    Box(Modifier.clip(CircleShape).background(if (on) Rq.Lav100 else Rq.Peach100).padding(horizontal = 12.dp, vertical = 6.dp)) {
                        T(if (on) "متصل" else "غير متصل", 13.sp, FontWeight.Bold, if (on) Rq.Violet700 else Rq.PeachText)
                    }
                }
                AnimatedVisibility(isOpen, enter = expandVertically(springy()) + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    Column(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 14.dp)) {
                        val st = k.status
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceAround) {
                            Stat(if (st == null || st.battery < 0) "—" else "${st.battery}%", "البطارية")
                            Stat(if (st == null) "—" else Fmt.short(st.usedSec), "استخدام اليوم")
                            Stat(Fmt.ago(k.lastSeen).replace("قبل ", ""), "آخر تحديث")
                        }
                        Gap(10.dp)
                        T(
                            when {
                                st == null -> "ننتظر أول تحديث من جهازه"
                                st.owner -> "قفل كامل مفعّل: ما يقدر يطلع لأي تطبيق بوقت الراحة"
                                st.guarded -> "حماية عادية مفعّلة. للقفل الكامل شوف دليل التثبيت"
                                else -> "الحماية ناقصة على جهازه. افتح رقيب عنده وكمّل خطوات التجهيز"
                            }, 13.sp, color = if (st?.guarded == true) Rq.Violet700 else Rq.PeachText
                        )
                        Gap(8.dp)
                        Box(Modifier.heightIn(min = 44.dp).press { removing = k }.padding(vertical = 10.dp)) { T("فك الربط", 14.sp, FontWeight.Bold, Rq.PeachText) }
                    }
                }
            }
        }
    }
    Sheet(removing != null, { removing = null }) {
        val k = removing
        T("تفك الربط ويا ${k?.name ?: ""}؟", 22.sp, FontWeight.ExtraBold)
        T("راح تنشال الحماية من جهازه ويرجع تلفون عادي.", 15.sp, color = Rq.InkSoft, align = TextAlign.Center)
        Gap(20.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).height(54.dp).clip(CircleShape).background(Rq.Lav50).press { removing = null }, contentAlignment = Alignment.Center) { T("لا، خليه", 16.sp, FontWeight.Bold) }
            Box(
                Modifier.weight(1f).height(54.dp).clip(CircleShape).background(Rq.Ink).press {
                    val kk = k ?: return@press
                    removing = null
                    co.launch {
                        val ok = ParentRepo.send(kk, "unpair")
                        Store.saveKids(Store.kids().filter { it.id != kk.id })
                        Store.addLog(kk.name, "فك الربط", "bye")
                        Nav.bump()
                        ParentUi.toast = if (ok) "انفك الربط" else "انحذف من عندك، وراح يوصل الأمر لجهازه من يتصل"
                    }
                },
                contentAlignment = Alignment.Center
            ) { T("فك الربط", 16.sp, FontWeight.Bold, Color.White) }
        }
    }
}

@Composable
private fun Stat(v: String, l: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        T(v, 18.sp, FontWeight.ExtraBold, family = Baloo)
        T(l, 12.sp, color = Rq.InkSoft)
    }
}

// ---------------------------------------------------------------- settings
@Composable
fun SettingsScreen() = ParentShell("settings") {
    val co = rememberCoroutineScope()
    var how by remember { mutableStateOf(false) }
    var pinSheet by remember { mutableStateOf(false) }
    var logout by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 120.dp)) {
        T("الإعدادات", 26.sp, FontWeight.ExtraBold)
        Gap(18.dp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(60.dp).clip(CircleShape).background(Rq.primary).border(3.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                T(Store.name.take(1), 24.sp, FontWeight.ExtraBold, Color.White)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                T(Store.name, 18.sp, FontWeight.ExtraBold)
                T("ولي أمر · ${Store.kids().size} أطفال", 14.sp, color = Rq.InkSoft)
            }
        }
        Gap(24.dp)
        SettingRow("غيّر رمز الوالدين", "الرمز اللي يفتح وقت الراحة على أجهزة أطفالك") { pinSheet = true }
        Gap(10.dp)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Color.White.copy(alpha = .85f))) {
            Row(Modifier.fillMaxWidth().press { how = !how }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Owl(Mood.OPEN, Modifier.size(40.dp), floating = false)
                Spacer(Modifier.width(12.dp))
                T("شلون يوقف رقيب الجهاز؟", 16.sp, FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(Ico.chevDown, Rq.Muted, 18.dp, 2.4f)
            }
            AnimatedVisibility(how, enter = expandVertically(springy()) + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(Modifier.padding(start = 18.dp, end = 18.dp, bottom = 18.dp)) {
                    T("من يخلص الوقت أو توقفه، تطلع للطفل شاشة الراحة. ويه الحماية العادية ترجع الشاشة كلما فتح تطبيق ثاني.", 14.sp, color = Rq.InkSoft)
                    Gap(8.dp)
                    T("القفل الكامل يحتاج يكون رقيب «مدير الجهاز»، وهذا ينفعّل من الكمبيوتر على جهاز ما بيه حساب Google (يعني غالباً بعد Factory Reset).", 14.sp, color = Rq.InkSoft)
                    Gap(8.dp)
                    T("رمزك يفتح الوقت حتى لو النت مقطوع، ومكالمات الطوارئ تبقى شغّالة دائماً.", 14.sp, color = Rq.InkSoft)
                }
            }
        }
        Gap(24.dp)
        Box(Modifier.fillMaxWidth().height(56.dp).clip(CircleShape).background(Rq.Peach100).press { logout = true }, contentAlignment = Alignment.Center) {
            T("تسجيل الخروج", 16.sp, FontWeight.Bold, Rq.PeachText)
        }
        Gap(14.dp)
        T("رقيب ${com.raqeeb.app.BuildConfig.VERSION_NAME}", 13.sp, color = Rq.Muted, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
    Sheet(logout, { logout = false }) {
        T("تطلع من حسابك؟", 22.sp, FontWeight.ExtraBold)
        T("أجهزة أطفالك تبقى مربوطة والأوقات تبقى شغّالة.", 15.sp, color = Rq.InkSoft, align = TextAlign.Center)
        Gap(20.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).height(54.dp).clip(CircleShape).background(Rq.Lav50).press { logout = false }, contentAlignment = Alignment.Center) { T("أبقى", 16.sp, FontWeight.Bold) }
            Box(Modifier.weight(1f).height(54.dp).clip(CircleShape).background(Rq.Ink).press { logout = false; Nav.root("parentLogin") }, contentAlignment = Alignment.Center) { T("اطلع", 16.sp, FontWeight.Bold, Color.White) }
        }
    }
    var newPin by remember { mutableStateOf("") }
    Sheet(pinSheet, { pinSheet = false; newPin = "" }) {
        T("رمز جديد", 22.sp, FontWeight.ExtraBold)
        T("من 4 إلى 6 أرقام. لا تنطيه للطفل.", 14.sp, color = Rq.InkSoft)
        Gap(16.dp)
        PinDots(newPin.length, 6, false, optionalFrom = 4)
        Gap(18.dp)
        Keypad({ k ->
            when (k) {
                "del" -> newPin = newPin.dropLast(1)
                "ok" -> {
                    Store.setOwnPin(newPin)
                    val data = JSONObject().put("ps", Store.ownPinSalt).put("ph", Store.ownPinHash)
                    pinSheet = false; newPin = ""
                    co.launch {
                        var all = true
                        Store.kids().forEach { if (!ParentRepo.send(it, "pin", 0, data)) all = false }
                        ParentUi.toast = if (all) "تغيّر الرمز" else "تغيّر الرمز، وراح يوصل لكل الأجهزة من تتصل"
                    }
                }
                else -> if (newPin.length < 6) newPin += k
            }
        }, showOk = true, okEnabled = newPin.length >= 4)
    }
}

@Composable
private fun SettingRow(title: String, desc: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Color.White.copy(alpha = .85f)).press(onClick = onClick).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            T(title, 16.sp, FontWeight.Bold)
            T(desc, 13.sp, color = Rq.InkSoft)
        }
        Icon(Ico.lock, Rq.Violet, 20.dp)
    }
}
