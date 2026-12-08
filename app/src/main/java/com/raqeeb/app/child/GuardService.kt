package com.raqeeb.app.child

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import com.raqeeb.app.core.Engine
import com.raqeeb.app.core.Fmt
import com.raqeeb.app.core.Store
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Runs on the child's phone: counts screen-on time, enforces rest time and
 * talks to the parent. Everything keeps working offline; the network only
 * delivers commands and reports.
 */
class GuardService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var started = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        Store.init(this)
        ServiceCompat.startForeground(
            this, NOTIF_ID, Notifier.guard(this, "نحسب وقتك بهدوء"),
            if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!started) {
            started = true
            scope.launch { timeLoop() }
            scope.launch { netLoop() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun timeLoop() {
        val pm = getSystemService(PowerManager::class.java)
        var last = SystemClock.elapsedRealtime()
        var carry = 0L
        var lastNotif = 0L
        var warned = false
        var wasLocked = Store.childLocked()
        LockCtl.prepareOwner(this)
        while (scope.isActive) {
            val now = SystemClock.elapsedRealtime()
            val d = (now - last).coerceIn(0, 10_000)
            last = now
            val interactive = pm.isInteractive
            if (Store.role != "child" || !Store.paired) { delay(5000); continue }

            if (interactive) carry += d
            val secs = carry / 1000; carry %= 1000
            val s = Store.updateChild { Engine.tick(it, secs, interactive) }
            val rem = Engine.remainingSec(s)

            if (!s.freeToday && !s.paused && rem in 1..300 && !warned) {
                warned = true
                Notifier.alert(this, "باقي 5 دقايق وبعدها نرتاح شوية")
            }
            if (rem > 300) warned = false

            val locked = Store.childLocked()
            if (locked != wasLocked) { wasLocked = locked; Store.statusDirty = true }
            if (locked && interactive && !RestActivity.showing && System.currentTimeMillis() > Store.sosUntil) {
                runCatching {
                    startActivity(
                        Intent(this, RestActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    )
                }
            }
            if (now - lastNotif > 60_000) {
                lastNotif = now
                val text = when {
                    s.paused -> "وقت راحة"
                    s.freeToday -> "وقت مفتوح لباقي اليوم"
                    locked -> "خلص وقت اليوم"
                    else -> "باقي ${Fmt.short(rem)}"
                }
                runCatching { NotificationManagerCompat.from(this).notify(NOTIF_ID, Notifier.guard(this, text)) }
            }
            delay(3000)
        }
    }

    private suspend fun netLoop() {
        val pm = getSystemService(PowerManager::class.java)
        while (scope.isActive) {
            val interactive = pm.isInteractive
            if (Store.role == "child" && Store.paired) {
                val due = System.currentTimeMillis() - ChildSync.lastStatusAt > (if (interactive) 10 else 30) * 60_000L
                runCatching { ChildSync.sync(this, forceStatus = due) }
            }
            delay(if (interactive) 15_000 else 60_000)
        }
    }

    companion object { const val NOTIF_ID = 7 }
}
