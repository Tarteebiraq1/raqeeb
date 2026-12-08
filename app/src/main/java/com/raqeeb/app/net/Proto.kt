package com.raqeeb.app.net

import com.raqeeb.app.core.Crypto
import org.json.JSONObject
import kotlin.math.abs

object Proto {
    private const val MAX_SKEW_MS = 20 * 60 * 1000L

    fun cmdTopic(secret: String) = "rqbc" + Crypto.sha256Hex("$secret:c").take(28)
    fun statTopic(secret: String) = "rqbs" + Crypto.sha256Hex("$secret:s").take(28)
    fun pairTopic(code: String) = "rqbp" + Crypto.sha256Hex("raqeeb-pair:" + code.uppercase()).take(28)

    fun signed(secret: String, type: String, arg: Int = 0, data: JSONObject? = null): String {
        val ts = System.currentTimeMillis()
        val n = Crypto.randomHex(6)
        val d = data?.toString() ?: ""
        val sig = Crypto.hmacHex(secret, "$type|$arg|$ts|$n|$d")
        return JSONObject().put("t", type).put("a", arg).put("ts", ts).put("n", n).put("d", d).put("s", sig).toString()
    }

    data class In(val type: String, val arg: Int, val data: JSONObject?, val ts: Long)

    /** Returns the message only if the signature matches and it is recent. */
    fun verify(secret: String, raw: String): In? = runCatching {
        val o = JSONObject(raw)
        val t = o.getString("t"); val a = o.optInt("a"); val ts = o.getLong("ts")
        val n = o.getString("n"); val d = o.optString("d"); val s = o.getString("s")
        if (abs(System.currentTimeMillis() - ts) > MAX_SKEW_MS) return@runCatching null
        if (!Crypto.eq(Crypto.hmacHex(secret, "$t|$a|$ts|$n|$d"), s)) return@runCatching null
        In(t, a, if (d.isEmpty()) null else JSONObject(d), ts)
    }.getOrNull()

    // Pairing: the parent sends the shared secret to a topic only the 6-character code points to.
    fun pairOffer(parentName: String, secret: String, pinSalt: String, pinHash: String): String =
        JSONObject().put("t", "pair").put("pn", parentName).put("k", secret).put("ps", pinSalt)
            .put("ph", pinHash).put("ts", System.currentTimeMillis()).toString()

    fun pairAck(secret: String, childName: String, boy: Boolean, model: String): String {
        val ts = System.currentTimeMillis()
        return JSONObject().put("t", "ack").put("cn", childName).put("boy", boy).put("m", model).put("ts", ts)
            .put("s", Crypto.hmacHex(secret, "ack|$ts|$childName")).toString()
    }
}
