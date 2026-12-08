package com.raqeeb.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.raqeeb.app.core.Store

class RaqeebApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Store.init(this)
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CH_GUARD, "حماية رقيب", NotificationManager.IMPORTANCE_LOW).apply {
                description = "إشعار ثابت يبيّن أن رقيب شغّال"
                setShowBadge(false)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_ALERTS, "تنبيهات الوقت", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "لما يتغير الوقت أو يقرب يخلص"
            }
        )
    }

    companion object {
        const val CH_GUARD = "guard"
        const val CH_ALERTS = "alerts"
    }
}
