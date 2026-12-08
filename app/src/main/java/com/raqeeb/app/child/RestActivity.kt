package com.raqeeb.app.child

import android.app.ActivityManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import com.raqeeb.app.core.Store
import com.raqeeb.app.ui.theme.RaqeebTheme

/**
 * The full-screen rest screen. With device owner it pins itself (lock task);
 * otherwise GuardService and BlockerService keep bringing it back.
 */
class RestActivity : ComponentActivity() {
    companion object {
        @Volatile var showing = false
        @Volatile var lastIntroAt = 0L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(this)
        setShowWhenLocked(true)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { /* back does nothing during rest time */ }
        })
        setContent { RaqeebTheme { RestScreen(onDone = { leave() }) } }
    }

    override fun onResume() {
        super.onResume()
        showing = true
        if (!Store.childLocked()) { leave(); return }
        LockCtl.prepareOwner(this)
        if (LockCtl.isOwner(this)) {
            val am = getSystemService(ActivityManager::class.java)
            if (am.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) runCatching { startLockTask() }
        }
    }

    override fun onPause() {
        super.onPause()
        showing = false
    }

    fun leave() {
        runCatching {
            val am = getSystemService(ActivityManager::class.java)
            if (am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE) stopLockTask()
        }
        showing = false
        finish()
    }
}
