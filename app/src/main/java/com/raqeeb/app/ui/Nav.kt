package com.raqeeb.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.raqeeb.app.core.Store

object Nav {
    var route by mutableStateOf("splash")
    private val stack = ArrayDeque<String>()
    var arg by mutableStateOf("")
    /** Bumped whenever stored data changes, so screens re-read it. */
    var version by mutableIntStateOf(0)

    fun start() {
        stack.clear()
        route = when (Store.role) {
            "child" -> if (!Store.setupDone) "childSetup" else "childLogin"
            "parent" -> "parentLogin"
            else -> "splash"
        }
    }

    fun go(r: String, a: String = arg) { stack.addLast(route); arg = a; route = r }
    fun replace(r: String) { route = r }
    fun root(r: String) { stack.clear(); route = r }
    fun back(): Boolean { val p = stack.removeLastOrNull() ?: return false; route = p; return true }
    fun bump() { version++ }
}
