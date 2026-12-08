package com.raqeeb.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raqeeb.app.core.Store
import com.raqeeb.app.ui.Nav
import com.raqeeb.app.ui.components.BackChevron
import com.raqeeb.app.ui.components.BigButton
import com.raqeeb.app.ui.components.Blob
import com.raqeeb.app.ui.components.CircleIconButton
import com.raqeeb.app.ui.components.FieldLabel
import com.raqeeb.app.ui.components.Gap
import com.raqeeb.app.ui.components.Ico
import com.raqeeb.app.ui.components.Icon
import com.raqeeb.app.ui.components.KidAvatar
import com.raqeeb.app.ui.components.Keypad
import com.raqeeb.app.ui.components.Mood
import com.raqeeb.app.ui.components.Owl
import com.raqeeb.app.ui.components.PillField
import com.raqeeb.app.ui.components.PinDots
import com.raqeeb.app.ui.components.T
import com.raqeeb.app.ui.components.Twinkle
import com.raqeeb.app.ui.components.press
import com.raqeeb.app.ui.theme.Baloo
import com.raqeeb.app.ui.theme.Rq
import com.raqeeb.app.ui.theme.springy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BackRow(onBack: () -> Unit = { Nav.back() }, end: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        CircleIconButton("رجوع", onBack) { BackChevron() }
        end()
    }
}

@Composable
fun SplashScreen() {
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFFB9AEFA), Color(0xFFD9D2FF), Color(0xFFF3EFFF), Color(0xFFFFE7D9)))
        ).statusBarsPadding()
    ) {
        Blob(Color.White.copy(alpha = .6f), 300.dp, Modifier.offset((-80).dp, (-90).dp))
        Blob(Rq.PeachLight.copy(alpha = .55f), 320.dp, Modifier.align(Alignment.BottomEnd).offset(120.dp, (-60).dp), 24000)
        Twinkle(Modifier.offset(52.dp, 150.dp).size(22.dp), Rq.Peach)
        Twinkle(Modifier.align(Alignment.TopEnd).offset((-64).dp, 210.dp).size(14.dp), Color.White, 3600, 800)
        Twinkle(Modifier.offset(40.dp, 420.dp).size(18.dp), Rq.Violet, 4000, 1400)
        val appear = remember { Animatable(0f) }
        LaunchedEffect(Unit) { appear.animateTo(1f, springy()) }
        Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(1f))
            Owl(Mood.OPEN, Modifier.size(210.dp).graphicsLayer { scaleX = appear.value; scaleY = appear.value; alpha = appear.value.coerceIn(0f, 1f) }, waving = true)
            Gap(18.dp)
            T("رقيب", 64.sp, FontWeight.ExtraBold, Rq.Violet700, family = Baloo, lineHeight = 70.sp)
            Gap(10.dp)
            T("صديقك اللي ينظّم وقتك", 18.sp, FontWeight.Medium, Rq.InkSoft)
            Spacer(Modifier.weight(1f))
            BigButton("يلا نبدي", { Nav.go("type") }, height = 60.dp)
            Gap(16.dp)
        }
    }
}

@Composable
fun AccountTypeScreen() {
    var child by remember { mutableStateOf(true) }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFE4DEFF), Color(0xFFF5F2FF), Color(0xFFFFF1E8)))).statusBarsPadding()) {
        Blob(Rq.Lav300.copy(alpha = .6f), 320.dp, Modifier.align(Alignment.TopEnd).offset(100.dp, (-120).dp))
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            BackRow()
            Gap(28.dp)
            T("منو راح يستخدم\nهالجهاز؟", 34.sp, FontWeight.ExtraBold, family = Baloo, lineHeight = 44.sp)
            Gap(28.dp)
            ChoiceTile(child, "أني طفل", "أشوف وقتي وألعب براحتي", true) { child = true }
            Gap(16.dp)
            ChoiceTile(!child, "أني ولي أمر", "أنظّم وقت أطفالي بهدوء", false) { child = false }
            Spacer(Modifier.weight(1f))
            T(
                if (child) "بعدين راح يطلعلك رمز صغير تنطيه لبابا أو ماما" else "راح تحتاج الرمز اللي يطلع على جهاز طفلك",
                14.sp, color = Rq.InkSoft, align = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
            Gap(16.dp)
            BigButton("كمّل", { Nav.go("signup", if (child) "child" else "parent") }, height = 60.dp)
        }
    }
}

@Composable
private fun ChoiceTile(on: Boolean, title: String, desc: String, kid: Boolean, onClick: () -> Unit) {
    val lift by animateFloatAsState(if (on) -4f else 0f, springy(), label = "lift")
    val bg = if (kid) Brush.linearGradient(listOf(Color(0xFFFFD2B5), Color(0xFFFFA56E))) else Brush.linearGradient(listOf(Color.White, Color.White))
    Row(
        Modifier.fillMaxWidth().heightIn(min = 150.dp).offset(y = lift.dp)
            .then(if (on) Modifier.shadow(18.dp, RoundedCornerShape(32.dp), spotColor = if (kid) Rq.Peach else Rq.Violet) else Modifier)
            .clip(RoundedCornerShape(32.dp)).background(bg)
            .border(3.dp, if (on) (if (kid) Color.White.copy(alpha = .7f) else Rq.Lavender) else Color.Transparent, RoundedCornerShape(32.dp))
            .graphicsLayer { alpha = if (on || !kid) 1f else .85f }
            .press(onClick = onClick).padding(22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            T(title, 26.sp, FontWeight.ExtraBold, if (kid) Rq.PeachDeep else Rq.Ink, family = Baloo)
            T(desc, 15.sp, color = if (kid) Color(0xFF6B3415) else Rq.InkSoft)
        }
        if (kid) Owl(Mood.HAPPY, Modifier.size(104.dp))
        else Box(Modifier.size(96.dp)) {
            KidAvatar(false, 62.dp, Modifier.align(Alignment.TopStart))
            KidAvatar(true, 50.dp, Modifier.align(Alignment.BottomEnd))
        }
    }
}

@Composable
fun SignupScreen() {
    var child by remember { mutableStateOf(Nav.arg != "parent") }
    var name by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var boy by remember { mutableStateOf(true) }
    val pinOk = if (child) Regex("^\\d{4}$").matches(pin) else Regex("^\\d{4,6}$").matches(pin) && pin == pin2
    val valid = name.trim().length > 1 && pinOk
    Box(Modifier.fillMaxSize().background(if (child) Rq.dawn else Rq.parentBg).statusBarsPadding().imePadding()) {
        Blob(Rq.Lav300.copy(alpha = .5f), 300.dp, Modifier.align(Alignment.TopEnd).offset(90.dp, (-110).dp))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
            BackRow { Owl(Mood.OPEN, Modifier.size(56.dp)) }
            Gap(12.dp)
            T(if (child) "يلا نسوي حسابك!" else "هلا بيك برقيب", 32.sp, FontWeight.ExtraBold, family = Baloo, lineHeight = 40.sp)
            T(if (child) "خطوتين بس وتكون جاهز" else "دقيقة وحدة وتكون جاهز", 15.sp, color = Rq.InkSoft)
            Gap(20.dp)
            Segmented(listOf("طفل", "ولي أمر"), if (child) 0 else 1) { child = it == 0; pin = ""; pin2 = "" }
            Gap(20.dp)
            FieldLabel(if (child) "شسمك؟" else "اسمك")
            PillField(name, { name = it.take(24) }, if (child) "مثلاً: يوسف" else "مثلاً: أحمد")
            Gap(14.dp)
            if (child) {
                FieldLabel("أنت ولد لو بنت؟")
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    listOf(true, false).forEach { b ->
                        val sel = boy == b
                        Row(
                            Modifier.clip(CircleShape).background(if (sel) Color.White else Color.White.copy(alpha = .45f))
                                .border(2.dp, if (sel) Rq.Lavender else Color.Transparent, CircleShape)
                                .press { boy = b }.padding(start = 6.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            KidAvatar(b, 40.dp)
                            Spacer(Modifier.size(8.dp))
                            T(if (b) "ولد" else "بنت", 16.sp, FontWeight.Bold)
                        }
                    }
                }
                Gap(14.dp)
                FieldLabel("رمز سري من 4 أرقام")
                PillField(pin, { v -> pin = v.filter { it.isDigit() }.take(4) }, "• • • •", keyboard = KeyboardType.NumberPassword, password = true, ltr = true, center = true, big = true, height = 64.dp)
            } else {
                FieldLabel("رمز الوالدين (4 إلى 6 أرقام)")
                PillField(pin, { v -> pin = v.filter { it.isDigit() }.take(6) }, "••••", keyboard = KeyboardType.NumberPassword, password = true, ltr = true, center = true, big = true, height = 64.dp)
                Gap(10.dp)
                PillField(pin2, { v -> pin2 = v.filter { it.isDigit() }.take(6) }, "عيد الرمز", keyboard = KeyboardType.NumberPassword, password = true, ltr = true, center = true, big = true, height = 64.dp)
                Gap(10.dp)
                T("بهذا الرمز تفتح التطبيق، وتفتح وقت الراحة على جهاز طفلك. لا تنطيه للطفل.", 13.sp, color = Rq.InkSoft, modifier = Modifier.padding(horizontal = 8.dp))
                if (pin2.length >= 4 && pin != pin2) T("الرمزين مو نفس الشي", 13.sp, FontWeight.Bold, Rq.PeachText, modifier = Modifier.padding(8.dp))
            }
            Gap(24.dp)
            BigButton(
                "سوّي الحساب", {
                    Store.role = if (child) "child" else "parent"
                    Store.name = name.trim()
                    Store.boy = boy
                    Store.setOwnPin(pin)
                    if (child) Nav.root("childSetup") else Nav.root("parentHome")
                }, enabled = valid, brush = if (child) Rq.warm else Rq.primary, textColor = if (child) Rq.PeachDeep else Color.White, height = 60.dp
            )
        }
    }
}

@Composable
fun Segmented(items: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(CircleShape).background(Color.White.copy(alpha = .55f)).border(1.dp, Color.White, CircleShape).padding(5.dp)) {
        items.forEachIndexed { i, s ->
            val on = i == selected
            Box(
                Modifier.weight(1f).heightIn(min = 46.dp).clip(CircleShape)
                    .background(if (on) Color.White else Color.Transparent)
                    .press { onSelect(i) },
                contentAlignment = Alignment.Center
            ) { T(s, 16.sp, FontWeight.Bold, if (on) Rq.Ink else Rq.Muted) }
        }
    }
}

/** PIN screen used for the child's login and the parent's login. */
@Composable
fun PinLogin(
    scope: String, title: String, maxLen: Int, dark: Boolean = false, childStyle: Boolean,
    check: (String) -> Boolean, onOk: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var err by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var errCount by remember { mutableIntStateOf(0) }
    val co = rememberCoroutineScope()
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    val lockedFor = ((Store.pinLockUntil(scope) - now) / 1000).coerceAtLeast(0)
    val ok = pin.length >= 4 && (childStyle || pin.length >= 4)

    fun submit() {
        if (lockedFor > 0) return
        if (check(pin)) { Store.clearPinFails(scope); onOk() }
        else {
            Store.recordPinFail(scope); err = true; errCount++
            co.launch { delay(900); pin = ""; err = false }
        }
    }

    val typing = pin.isNotEmpty() && !err
    val bubble = when {
        lockedFor > 0 -> "حاولت هواية مرات. استنى $lockedFor ثانية"
        err -> "الرمز غلط، جرّب مرة ثانية"
        childStyle && typing -> "ما أشوف! 🙈"
        else -> title
    }
    Box(Modifier.fillMaxSize().background(if (childStyle) Rq.dawn else Rq.parentBg).statusBarsPadding()) {
        Blob(Rq.PeachLight.copy(alpha = .5f), 300.dp, Modifier.offset((-90).dp, (-100).dp))
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Gap(20.dp)
            Box(
                Modifier.clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = .85f)).padding(horizontal = 16.dp, vertical = 8.dp)
            ) { T(bubble, 17.sp, FontWeight.Bold, if (err || lockedFor > 0) Rq.PeachText else Rq.Ink, family = Baloo, align = TextAlign.Center) }
            Gap(6.dp)
            Owl(
                when { err -> Mood.SAD; childStyle && typing -> Mood.SHY; pin.length == maxLen -> Mood.HAPPY; else -> Mood.OPEN },
                Modifier.size(130.dp)
            )
            Gap(18.dp)
            PinDots(pin.length, maxLen, err, optionalFrom = if (maxLen > 4) 4 else maxLen)
            Spacer(Modifier.weight(1f))
            Keypad({ k ->
                when (k) {
                    "del" -> pin = pin.dropLast(1)
                    "ok" -> submit()
                    else -> if (pin.length < maxLen && !err) {
                        pin += k
                        if (pin.length == maxLen) submit()
                    }
                }
            }, showOk = maxLen > 4, okEnabled = ok, enabled = lockedFor == 0L)
            Gap(18.dp)
        }
    }
}

@Composable
fun ChildLoginScreen() = PinLogin("childApp", "هلا ${Store.name}! اكتب رمزك", 4, childStyle = true, check = { Store.checkOwnPin(it) }) {
    Nav.root("childHome")
}

@Composable
fun ParentLoginScreen() = PinLogin("parentApp", "هلا بيك من جديد، ${Store.name}", 6, childStyle = false, check = { Store.checkOwnPin(it) }) {
    Nav.root("parentHome")
}
