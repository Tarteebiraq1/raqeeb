package com.raqeeb.app.child

import android.content.Context
import android.os.BatteryManager
import com.raqeeb.app.core.Engine
import com.raqeeb.app.core.Fmt
import com.raqeeb.app.core.KidStatus
import com.raqeeb.app.core.Store
import com.raqeeb.app.net.Proto
import com.raqeeb.app.net.Relay

/** Child side of the remote link: reads the parent's signed commands and reports status. */
object ChildSync {
    @Volatile var lastStatusAt = 0L
    @Volatile var lastOk = 0L

    suspend fun sync(ctx: Context, forceStatus: Boolean = false) {
        if (!Store.paired) return
        val secret = Store.secret
        val msgs = Relay.poll(Proto.cmdTopic(secret), Store.cmdSince)
        if (msgs != null) {
            lastOk = System.currentTimeMillis()
            for (m in msgs) {
                Proto.verify(secret, m.body)?.let { handle(ctx, it) }
                Store.cmdSince = m.id
                if (!Store.paired) return
            }
        }
        if (forceStatus || Store.statusDirty) sendStatus(ctx)
    }

    private fun handle(ctx: Context, m: Proto.In) {
        val pn = Store.parentName.ifEmpty { "بابا" }
        val text: String? = when (m.type) {
            "add" -> if (m.arg >= 0) "$pn ضاف لك ${Fmt.mins(m.arg)}" else "$pn نقّص ${Fmt.mins(-m.arg)} من وقتك"
            "pause" -> "$pn وقّف الاستخدام شوية"
            "resume" -> "$pn رجّعلك الوقت"
            "unlock" -> "$pn فتحلك الوقت لباقي اليوم"
            "limit" -> "وقتك اليومي صار ${Fmt.mins(m.arg)}"
            "remain" -> "وقتك اليوم صار ${Fmt.mins(m.arg)}"
            else -> null
        }
        when (m.type) {
            "add", "pause", "resume", "unlock", "limit", "remain" -> {
                Store.updateChild { Engine.apply(it, m.type, m.arg) }
                if ((m.type == "add" && m.arg > 0) || m.type == "resume" || m.type == "unlock") {
                    Store.happyUntil = System.currentTimeMillis() + 4000
                }
            }
            "pin" -> m.data?.let { Store.updateParentPin(it.optString("ps"), it.optString("ph")) }
            "unpair" -> {
                LockCtl.release(ctx)
                Store.clearPairing()
                Store.addNotice("انفك الربط ويا $pn")
                Notifier.alert(ctx, "انفك الربط ويا $pn")
                return
            }
        }
        text?.let { Store.addNotice(it); Notifier.alert(ctx, it) }
        Store.statusDirty = true
    }

    fun status(ctx: Context): KidStatus {
        val s = Engine.rollover(Store.childState(), Store.today())
        val bat = runCatching {
            ctx.getSystemService(BatteryManager::class.java).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        }.getOrDefault(-1)
        return KidStatus(
            Engine.remainingSec(s), s.limitMin, s.usedSec, s.paused, Engine.shouldLock(s), s.freeToday,
            bat, LockCtl.isOwner(ctx), LockCtl.guarded(ctx), Store.today()
        )
    }

    suspend fun sendStatus(ctx: Context): Boolean {
        if (!Store.paired) return false
        val ok = Relay.publish(Proto.statTopic(Store.secret), Proto.signed(Store.secret, "status", 0, status(ctx).toJson()))
        if (ok) { Store.statusDirty = false; lastStatusAt = System.currentTimeMillis() }
        return ok
    }

    /** Child tells the parent it unlinked itself (after the parent PIN). */
    suspend fun sendBye() {
        if (Store.paired) Relay.publish(Proto.statTopic(Store.secret), Proto.signed(Store.secret, "bye"))
    }
}
