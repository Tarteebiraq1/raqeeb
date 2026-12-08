package com.raqeeb.app.core

import kotlin.math.max

/** The child's time budget for one day. Pure data, easy to test. */
data class ChildState(
    val limitMin: Int = 120,
    val usedSec: Long = 0,
    val bonusSec: Long = 0,
    val paused: Boolean = false,
    val freeToday: Boolean = false,
    val dayKey: String = ""
)

object Engine {
    fun remainingSec(s: ChildState): Long = max(0L, s.limitMin * 60L + s.bonusSec - s.usedSec)

    fun shouldLock(s: ChildState): Boolean = s.paused || (!s.freeToday && remainingSec(s) <= 0L)

    fun rollover(s: ChildState, today: String): ChildState =
        if (s.dayKey == today) s else s.copy(usedSec = 0, bonusSec = 0, freeToday = false, dayKey = today)

    /** Keeps the remaining time from going below zero, so adding time always helps. */
    fun clamp(s: ChildState): ChildState {
        val r = s.limitMin * 60L + s.bonusSec - s.usedSec
        return if (r < 0) s.copy(bonusSec = s.usedSec - s.limitMin * 60L) else s
    }

    fun apply(s: ChildState, cmd: String, arg: Int): ChildState = clamp(
        when (cmd) {
            "limit" -> s.copy(limitMin = arg.coerceIn(0, 24 * 60))
            "remain" -> s.copy(bonusSec = arg * 60L - (s.limitMin * 60L - s.usedSec), freeToday = false)
            "add" -> s.copy(bonusSec = s.bonusSec + arg * 60L, freeToday = if (arg < 0) false else s.freeToday)
            "pause" -> s.copy(paused = true)
            "resume" -> s.copy(paused = false)
            "unlock" -> s.copy(paused = false, freeToday = true)
            else -> s
        }
    )

    fun tick(s: ChildState, seconds: Long, interactive: Boolean): ChildState =
        if (interactive && !shouldLock(s) && seconds > 0) s.copy(usedSec = s.usedSec + seconds) else s
}
