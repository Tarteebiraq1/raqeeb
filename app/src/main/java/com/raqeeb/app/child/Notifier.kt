package com.raqeeb.app.child

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.raqeeb.app.R
import com.raqeeb.app.RaqeebApp
import com.raqeeb.app.ui.MainActivity

object Notifier {
    private var nextId = 100

    fun openApp(ctx: Context): PendingIntent = PendingIntent.getActivity(
        ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    fun guard(ctx: Context, text: String) = NotificationCompat.Builder(ctx, RaqeebApp.CH_GUARD)
        .setSmallIcon(R.drawable.ic_stat)
        .setContentTitle("رقيب وياك")
        .setContentText(text)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setSilent(true)
        .setContentIntent(openApp(ctx))
        .build()

    fun alert(ctx: Context, text: String) {
        val n = NotificationCompat.Builder(ctx, RaqeebApp.CH_ALERTS)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle("رقيب")
            .setContentText(text)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openApp(ctx))
            .build()
        runCatching { NotificationManagerCompat.from(ctx).notify(nextId++, n) }
    }
}
