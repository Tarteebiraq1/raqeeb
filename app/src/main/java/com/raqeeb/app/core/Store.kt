package com.raqeeb.app.core

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class KidStatus(
    val remSec: Long, val limitMin: Int, val usedSec: Long, val paused: Boolean,
    val locked: Boolean, val free: Boolean, val battery: Int, val owner: Boolean,
    val guarded: Boolean, val day: String
) {
    fun toJson(): JSONObject = JSONObject()
        .put("rem", remSec).put("lim", limitMin).put("used", usedSec).put("paused", paused)
        .put("locked", locked).put("free", free).put("bat", battery).put("owner", owner)
        .put("guard", guarded).put("day", day)

    companion object {
        fun from(o: JSONObject) = KidStatus(
            o.optLong("rem"), o.optInt("lim", 120), o.optLong("used"), o.optBoolean("paused"),
            o.optBoolean("locked"), o.optBoolean("free"), o.optInt("bat", -1), o.optBoolean("owner"),
            o.optBoolean("guard"), o.optString("day")
        )
    }
}

data class Kid(
    val id: String, val name: String, val boy: Boolean, val model: String, val secret: String,
    val since: String = "1h", val status: KidStatus? = null, val lastSeen: Long = 0,
    val history: Map<String, Long> = emptyMap()
) {
    fun toJson(): JSONObject {
        val h = JSONObject(); history.forEach { (k, v) -> h.put(k, v) }
        return JSONObject().put("id", id).put("name", name).put("boy", boy).put("model", model)
            .put("secret", secret).put("since", since).put("seen", lastSeen).put("hist", h)
            .apply { status?.let { put("status", it.toJson()) } }
    }

    companion object {
        fun from(o: JSONObject): Kid {
            val h = mutableMapOf<String, Long>()
            o.optJSONObject("hist")?.let { j -> j.keys().forEach { k -> h[k] = j.optLong(k) } }
            return Kid(
                o.getString("id"), o.optString("name"), o.optBoolean("boy", true), o.optString("model"),
                o.getString("secret"), o.optString("since", "1h"),
                o.optJSONObject("status")?.let { KidStatus.from(it) }, o.optLong("seen"), h
            )
        }
    }
}

data class Notice(val text: String, val at: Long)
data class LogItem(val kid: String, val text: String, val at: Long, val kind: String)
data class Pending(val kidId: String, val type: String, val arg: Int, val extra: String = "")

/** All app data lives in one private SharedPreferences file on this device. */
object Store {
    private lateinit var p: SharedPreferences
    private val lock = Any()

    fun init(ctx: Context) {
        if (!::p.isInitialized) p = ctx.getSharedPreferences("raqeeb", Context.MODE_PRIVATE)
    }

    fun today(): String = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    // ---------- role and profile ----------
    var role: String
        get() = p.getString("role", "") ?: ""
        set(v) = p.edit().putString("role", v).apply()

    var name: String
        get() = p.getString("name", "") ?: ""
        set(v) = p.edit().putString("name", v).apply()

    var boy: Boolean
        get() = p.getBoolean("boy", true)
        set(v) = p.edit().putBoolean("boy", v).apply()

    /** Own PIN: the child's login PIN on a child device, the parent PIN on a parent device. */
    fun setOwnPin(pin: String) {
        val salt = Crypto.randomHex(16)
        p.edit().putString("pinSalt", salt).putString("pinHash", Crypto.pinHash(salt, pin)).apply()
    }
    val ownPinSalt get() = p.getString("pinSalt", "") ?: ""
    val ownPinHash get() = p.getString("pinHash", "") ?: ""
    fun checkOwnPin(pin: String) = Crypto.verifyPin(ownPinSalt, ownPinHash, pin)

    fun resetAll() = p.edit().clear().apply()

    // ---------- PIN attempt limiting (shared by all PIN screens) ----------
    fun pinLockUntil(scope: String) = p.getLong("lockUntil_$scope", 0)
    fun pinFails(scope: String) = p.getInt("fails_$scope", 0)
    fun recordPinFail(scope: String) {
        val f = pinFails(scope) + 1
        val e = p.edit().putInt("fails_$scope", f)
        if (f % 3 == 0) {
            val mult = 1L shl ((f / 3) - 1).coerceAtMost(6)
            e.putLong("lockUntil_$scope", System.currentTimeMillis() + 30_000L * mult)
        }
        e.apply()
    }
    fun clearPinFails(scope: String) = p.edit().putInt("fails_$scope", 0).putLong("lockUntil_$scope", 0).apply()

    // ---------- child side ----------
    fun childState(): ChildState = synchronized(lock) {
        ChildState(
            p.getInt("c_limit", 120), p.getLong("c_used", 0), p.getLong("c_bonus", 0),
            p.getBoolean("c_paused", false), p.getBoolean("c_free", false), p.getString("c_day", "") ?: ""
        )
    }

    fun updateChild(f: (ChildState) -> ChildState): ChildState = synchronized(lock) {
        val n = f(Engine.rollover(childState(), today()))
        p.edit().putInt("c_limit", n.limitMin).putLong("c_used", n.usedSec).putLong("c_bonus", n.bonusSec)
            .putBoolean("c_paused", n.paused).putBoolean("c_free", n.freeToday).putString("c_day", n.dayKey)
            .commit()
        n
    }

    val paired get() = (p.getString("secret", "") ?: "").isNotEmpty()
    val secret get() = p.getString("secret", "") ?: ""
    val parentName get() = p.getString("parentName", "") ?: ""
    val parentPinSalt get() = p.getString("parentPinSalt", "") ?: ""
    val parentPinHash get() = p.getString("parentPinHash", "") ?: ""

    fun savePairing(secret: String, parentName: String, salt: String, hash: String, sinceSec: Long) {
        p.edit().putString("secret", secret).putString("parentName", parentName)
            .putString("parentPinSalt", salt).putString("parentPinHash", hash)
            .putString("cmdSince", sinceSec.toString()).putBoolean("statusDirty", true).apply()
    }
    fun updateParentPin(salt: String, hash: String) =
        p.edit().putString("parentPinSalt", salt).putString("parentPinHash", hash).apply()

    fun clearPairing() = p.edit().remove("secret").remove("parentName").remove("parentPinSalt")
        .remove("parentPinHash").remove("cmdSince").apply()

    /** Locking only ever applies on a child device that is linked to a parent. */
    fun childLocked(): Boolean = role == "child" && paired && Engine.shouldLock(Engine.rollover(childState(), today()))

    var cmdSince: String
        get() = p.getString("cmdSince", "all") ?: "all"
        set(v) = p.edit().putString("cmdSince", v).apply()

    var statusDirty: Boolean
        get() = p.getBoolean("statusDirty", false)
        set(v) = p.edit().putBoolean("statusDirty", v).apply()

    var pairCode: String
        get() = p.getString("pairCode", "") ?: ""
        set(v) = p.edit().putString("pairCode", v).apply()
    var pairCodeUntil: Long
        get() = p.getLong("pairUntil", 0)
        set(v) = p.edit().putLong("pairUntil", v).apply()

    var sosUntil: Long
        get() = p.getLong("sosUntil", 0)
        set(v) = p.edit().putLong("sosUntil", v).apply()

    var setupDone: Boolean
        get() = p.getBoolean("setupDone", false)
        set(v) = p.edit().putBoolean("setupDone", v).apply()

    var happyUntil: Long
        get() = p.getLong("happyUntil", 0)
        set(v) = p.edit().putLong("happyUntil", v).apply()

    fun notices(): List<Notice> = readArr("notices").map { Notice(it.optString("t"), it.optLong("at")) }
    fun addNotice(text: String) {
        val arr = JSONArray().put(JSONObject().put("t", text).put("at", System.currentTimeMillis()))
        readArr("notices").take(9).forEach { arr.put(it) }
        p.edit().putString("notices", arr.toString()).apply()
    }

    // ---------- parent side ----------
    fun kids(): List<Kid> = readArr("kids").mapNotNull { runCatching { Kid.from(it) }.getOrNull() }
    fun saveKids(list: List<Kid>) = synchronized(lock) {
        val a = JSONArray(); list.forEach { a.put(it.toJson()) }
        p.edit().putString("kids", a.toString()).commit()
    }
    fun updateKid(id: String, f: (Kid) -> Kid) = synchronized(lock) {
        saveKids(kids().map { if (it.id == id) f(it) else it })
    }

    fun log(): List<LogItem> = readArr("log").map { LogItem(it.optString("k"), it.optString("t"), it.optLong("at"), it.optString("kind")) }
    fun addLog(kid: String, text: String, kind: String) {
        val a = JSONArray().put(JSONObject().put("k", kid).put("t", text).put("at", System.currentTimeMillis()).put("kind", kind))
        readArr("log").take(29).forEach { a.put(it) }
        p.edit().putString("log", a.toString()).apply()
    }

    fun pending(): List<Pending> = readArr("pending").map { Pending(it.optString("kid"), it.optString("t"), it.optInt("a"), it.optString("x")) }
    fun setPending(list: List<Pending>) {
        val a = JSONArray(); list.forEach { a.put(JSONObject().put("kid", it.kidId).put("t", it.type).put("a", it.arg).put("x", it.extra)) }
        p.edit().putString("pending", a.toString()).apply()
    }

    private fun readArr(key: String): List<JSONObject> {
        val raw = p.getString(key, null) ?: return emptyList()
        return runCatching {
            val a = JSONArray(raw)
            (0 until a.length()).mapNotNull { a.optJSONObject(it) }
        }.getOrDefault(emptyList())
    }
}
