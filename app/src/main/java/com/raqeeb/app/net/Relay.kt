package com.raqeeb.app.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Tiny message relay over ntfy.sh (free, no account). Topics are long random
 * names derived from a shared secret, and every message is signed (see Proto).
 */
object Relay {
    private const val BASE = "https://ntfy.sh"

    data class Msg(val id: String, val time: Long, val body: String)

    suspend fun publish(topic: String, body: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val c = URL("$BASE/$topic").openConnection() as HttpURLConnection
            c.requestMethod = "POST"
            c.doOutput = true
            c.connectTimeout = 10_000
            c.readTimeout = 10_000
            c.setRequestProperty("Content-Type", "text/plain; charset=utf-8")
            c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val ok = c.responseCode in 200..299
            c.disconnect()
            ok
        }.getOrDefault(false)
    }

    /** Returns null when the network failed, so callers can retry later. */
    suspend fun poll(topic: String, since: String): List<Msg>? = withContext(Dispatchers.IO) {
        runCatching {
            val c = URL("$BASE/$topic/json?poll=1&since=$since").openConnection() as HttpURLConnection
            c.connectTimeout = 10_000
            c.readTimeout = 15_000
            if (c.responseCode !in 200..299) { c.disconnect(); return@runCatching null }
            val text = c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            c.disconnect()
            text.lineSequence().filter { it.isNotBlank() }.mapNotNull { line ->
                val o = runCatching { JSONObject(line) }.getOrNull() ?: return@mapNotNull null
                if (o.optString("event") != "message") null
                else Msg(o.optString("id"), o.optLong("time"), o.optString("message"))
            }.toList()
        }.getOrNull()
    }
}
