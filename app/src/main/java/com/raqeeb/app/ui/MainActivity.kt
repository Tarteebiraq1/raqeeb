package com.raqeeb.app.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.LaunchedEffect
import com.raqeeb.app.child.LockCtl
import com.raqeeb.app.child.RestActivity
import com.raqeeb.app.core.Store
import com.raqeeb.app.ui.screens.AccountTypeScreen
import com.raqeeb.app.ui.screens.ChildHomeScreen
import com.raqeeb.app.ui.screens.ChildLoginScreen
import com.raqeeb.app.ui.screens.ChildSetupScreen
import com.raqeeb.app.ui.screens.DevicesScreen
import com.raqeeb.app.ui.screens.LinkCodeScreen
import com.raqeeb.app.ui.screens.ParentHomeScreen
import com.raqeeb.app.ui.screens.ParentLoginScreen
import com.raqeeb.app.ui.screens.SettingsScreen
import com.raqeeb.app.ui.screens.SignupScreen
import com.raqeeb.app.ui.screens.SplashScreen
import com.raqeeb.app.ui.screens.TimerScreen
import com.raqeeb.app.ui.theme.RaqeebTheme
import com.raqeeb.app.ui.theme.springy

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(this)
        Nav.start()
        if (Store.role == "child" && Store.paired) runCatching { LockCtl.startGuard(this) }
        setContent {
            RaqeebTheme {
                BackHandler(enabled = true) { if (!Nav.back()) finish() }
                AnimatedContent(
                    targetState = Nav.route,
                    transitionSpec = { (fadeIn(tween(280)) + slideInVertically(springy()) { it / 14 }) togetherWith fadeOut(tween(160)) },
                    label = "nav"
                ) { r ->
                    when (r) {
                        "splash" -> SplashScreen()
                        "type" -> AccountTypeScreen()
                        "signup" -> SignupScreen()
                        "childLogin" -> ChildLoginScreen()
                        "childSetup" -> ChildSetupScreen()
                        "link" -> LinkCodeScreen()
                        "childHome" -> ChildHomeScreen()
                        "parentLogin" -> ParentLoginScreen()
                        "parentHome" -> ParentHomeScreen()
                        "timer" -> TimerScreen()
                        "devices" -> DevicesScreen()
                        "settings" -> SettingsScreen()
                        else -> SplashScreen()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (Store.childLocked()) {
            startActivity(Intent(this, RestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
