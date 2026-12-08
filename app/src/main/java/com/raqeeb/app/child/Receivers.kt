package com.raqeeb.app.child

import android.app.admin.DeviceAdminReceiver
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.raqeeb.app.core.Store

class AdminReceiver : DeviceAdminReceiver() {
    override fun onDisableRequested(context: Context, intent: Intent): CharSequence =
        "إذا لغيت هذا، حماية رقيب راح توقف. خلي بابا أو ماما يقررون."
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Store.init(context)
        if (Store.role == "child" && Store.paired) {
            runCatching { LockCtl.startGuard(context) }
        }
    }
}
