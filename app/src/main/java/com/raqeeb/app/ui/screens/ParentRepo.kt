package com.raqeeb.app.ui.screens

import com.raqeeb.app.core.Crypto
import com.raqeeb.app.core.Kid
import com.raqeeb.app.core.KidStatus
import com.raqeeb.app.core.Pending
import com.raqeeb.app.core.Store
import com.raqeeb.app.net.Proto
import com.raqeeb.app.net.Relay
import com.raqeeb.app.ui.Nav
import kotlinx.coroutines.delay
import org.json.JSONObject

/** Parent side of the link: reads each child's signed status and sends commands. */
object ParentRepo {
    @Volatile var lastOk = 0L

    suspend fun syncAll() {
        var changed = false
        for (k in Store.kids()) {
            val msgs = Relay.poll(Proto.statTopic(k.secret), k.since) ?: continue
            lastOk = System.currentTimeMillis()
            var kid = k
            var removed = false
            for (m in msgs) {
                kid = kid.copy(since = m.id)
                val v = Proto.verify(k.secret, m.body) ?: continue
                when (v.type) {
                    "status" -> v.data?.let { d ->
                        val st = KidStatus.from(d)
                        kid = kid.copy(status = st, lastSeen = m.time * 1000, history = (kid.history + (st.day to st.usedSec)).toList().takeLast(14).toMap())
                    }
                    "bye" -> removed = true
                }
            }
            if (removed) {
                Store.saveKids(Store.kids().filter { it.id != k.id })
                Store.addLog(k.name, "فك الربط من جهازه", "bye")
            } else Store.updateKid(k.id) { kid }
            changed = true
        }
        retryPending()
        if (changed) Nav.bump()
    }

    private suspend fun retryPending() {
        val pend = Store.pending(); if (pend.isEmpty()) return
        val left = mutableListOf<Pending>()
        val kids = Store.kids().associateBy { it.id }
        for (p in pend) {
            val k = kids[p.kidId] ?: continue
            val data = if (p.extra.isNotEmpty()) JSONObject(p.extra) else null
            if (!Relay.publish(Proto.cmdTopic(k.secret), Proto.signed(k.secret, p.type, p.arg, data))) left += p
        }
        Store.setPending(left)
    }

    /** Sends a command. On failure it is queued and retried on the next sync. Returns true if delivered now. */
    suspend fun send(kid: Kid, type: String, arg: Int = 0, data: JSONObject? = null, logText: String? = null): Boolean {
        val ok = Relay.publish(Proto.cmdTopic(kid.secret), Proto.signed(kid.secret, type, arg, data))
        if (!ok) Store.setPending(Store.pending() + Pending(kid.id, type, arg, data?.toString() ?: ""))
        kid.status?.let { st -> Store.updateKid(kid.id) { it.copy(status = predict(st, type, arg)) } }
        logText?.let { Store.addLog(kid.name, it, type) }
        Nav.bump()
        return ok
    }

    /** What the child's status will look like once it applies the command (shown until it reports back). */
    fun predict(s: KidStatus, type: String, arg: Int): KidStatus = when (type) {
        "add" -> s.copy(remSec = (s.remSec + arg * 60L).coerceAtLeast(0)).let { it.copy(locked = it.paused || (!it.free && it.remSec <= 0)) }
        "pause" -> s.copy(paused = true, locked = true)
        "resume" -> s.copy(paused = false, locked = !s.free && s.remSec <= 0)
        "unlock" -> s.copy(paused = false, free = true, locked = false)
        "limit" -> s.copy(limitMin = arg, remSec = (arg * 60L - s.usedSec).coerceAtLeast(0)).let { it.copy(locked = it.paused || (!it.free && it.remSec <= 0)) }
        "remain" -> s.copy(remSec = arg * 60L, free = false, locked = s.paused || arg <= 0)
        else -> s
    }

    /** Pairs with a child who is showing [code]. Returns the new kid or an error message. */
    suspend fun pair(code: String): Pair<Kid?, String?> {
        val c = code.uppercase().filter { it.isLetterOrDigit() }
        if (c.length != 6) return null to "الرمز 6 حروف وأرقام"
        val secret = Crypto.randomHex(20)
        val topic = Proto.pairTopic(c)
        val since = (System.currentTimeMillis() / 1000 - 5).toString()
        if (!Relay.publish(topic, Proto.pairOffer(Store.name, secret, Store.ownPinSalt, Store.ownPinHash)))
            return null to "ما قدرنا نتصل بالنت، تأكد من الاتصال وجرّب مرة ثانية"
        val end = System.currentTimeMillis() + 45_000
        var s = since
        while (System.currentTimeMillis() < end) {
            delay(2500)
            val msgs = Relay.poll(topic, s) ?: continue
            for (m in msgs) {
                s = m.id
                val o = runCatching { JSONObject(m.body) }.getOrNull() ?: continue
                if (o.optString("t") != "ack") continue
                val ts = o.optLong("ts"); val cn = o.optString("cn")
                if (!Crypto.eq(Crypto.hmacHex(secret, "ack|$ts|$cn"), o.optString("s"))) continue
                val kid = Kid(Crypto.randomHex(4), cn.ifEmpty { "طفلي" }, o.optBoolean("boy", true), o.optString("m"), secret, "1h")
                Store.saveKids(Store.kids() + kid)
                Store.addLog(kid.name, "انربط ويا حسابك", "pair")
                Nav.bump()
                return kid to null
            }
        }
        return null to "ما لقينا الجهاز. تأكد من الرمز وأن الطفل فاتح شاشة الرمز والنت شغّال عنده"
    }
}
