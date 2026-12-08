package com.raqeeb.app

import com.raqeeb.app.core.ChildState
import com.raqeeb.app.core.Crypto
import com.raqeeb.app.core.Engine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineTest {
    private val day = ChildState(limitMin = 60, dayKey = "20261208")

    @Test fun countsOnlyWhileScreenOn() {
        assertEquals(10, Engine.tick(day, 10, true).usedSec)
        assertEquals(0, Engine.tick(day, 10, false).usedSec)
    }

    @Test fun locksWhenTimeRunsOut() {
        val s = day.copy(usedSec = 3600)
        assertTrue(Engine.shouldLock(s))
        assertEquals(3600, Engine.tick(s, 30, true).usedSec) // stops counting while locked
    }

    @Test fun addTimeUnlocks() {
        val s = Engine.apply(day.copy(usedSec = 3600), "add", 15)
        assertEquals(900, Engine.remainingSec(s))
        assertFalse(Engine.shouldLock(s))
    }

    @Test fun subtractNeverGoesNegative() {
        val s = Engine.apply(day.copy(usedSec = 3000), "add", -30)
        assertEquals(0, Engine.remainingSec(s))
        assertEquals(600, Engine.remainingSec(Engine.apply(s, "add", 10)))
    }

    @Test fun setRemainingToday() {
        val s = Engine.apply(day.copy(usedSec = 1200), "remain", 45)
        assertEquals(45 * 60L, Engine.remainingSec(s))
    }

    @Test fun pauseAndResume() {
        val p = Engine.apply(day, "pause", 0)
        assertTrue(Engine.shouldLock(p))
        assertFalse(Engine.shouldLock(Engine.apply(p, "resume", 0)))
    }

    @Test fun unlockForRestOfDayThenNewDayResets() {
        val u = Engine.apply(day.copy(usedSec = 9999), "unlock", 0)
        assertFalse(Engine.shouldLock(u))
        val next = Engine.rollover(u, "20261209")
        assertEquals(0, next.usedSec)
        assertFalse(next.freeToday)
        assertEquals(60, next.limitMin)
    }

    @Test fun pinIsHashedAndVerified() {
        val salt = Crypto.randomHex(16)
        val h = Crypto.pinHash(salt, "2580")
        assertNotEquals("2580", h)
        assertTrue(Crypto.verifyPin(salt, h, "2580"))
        assertFalse(Crypto.verifyPin(salt, h, "2581"))
    }

    @Test fun pairCodeShape() {
        val c = Crypto.pairCode()
        assertEquals(6, c.length)
        assertTrue(c.all { it.isLetterOrDigit() })
    }
}
