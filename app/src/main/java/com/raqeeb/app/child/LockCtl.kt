package com.raqeeb.app.child

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.os.UserManager
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.core.content.ContextCompat

/** Everything that talks to Android's device-policy and permission system. */
object LockCtl {
    fun admin(ctx: Context) = ComponentName(ctx, AdminReceiver::class.java)
    private fun dpm(ctx: Context) = ctx.getSystemService(DevicePolicyManager::class.java)

    fun isOwner(ctx: Context) = runCatching { dpm(ctx).isDeviceOwnerApp(ctx.packageName) }.getOrDefault(false)
    fun isAdmin(ctx: Context) = runCatching { dpm(ctx).isAdminActive(admin(ctx)) }.getOrDefault(false)
    fun overlayOn(ctx: Context) = Settings.canDrawOverlays(ctx)
    fun batteryOk(ctx: Context) = ctx.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(ctx.packageName)
    fun notificationsOn(ctx: Context) = androidx.core.app.NotificationManagerCompat.from(ctx).areNotificationsEnabled()

    fun accessibilityOn(ctx: Context): Boolean {
        val v = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return v.split(':').any { it.startsWith(ctx.packageName + "/") }
    }

    /** True when the screen can actually be enforced (full lock, or the fallback pieces are all on). */
    fun guarded(ctx: Context) = isOwner(ctx) || (accessibilityOn(ctx) && overlayOn(ctx))

    fun dialers(ctx: Context): List<String> {
        val pm = ctx.packageManager
        val list = mutableListOf<String>()
        runCatching { ctx.getSystemService(TelecomManager::class.java).defaultDialerPackage }.getOrNull()?.let { list += it }
        listOf(
            "com.android.phone", "com.android.server.telecom", "com.android.dialer", "com.google.android.dialer",
            "com.samsung.android.dialer", "com.android.incallui", "com.android.emergency", "com.android.contacts"
        ).forEach { if (installed(pm, it)) list += it }
        return list.distinct()
    }

    fun allowedDuringRest(ctx: Context, pkg: String): Boolean {
        if (pkg == ctx.packageName || pkg == "com.android.systemui") return true
        if (pkg in dialers(ctx)) return true
        val ime = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: ""
        return ime.startsWith("$pkg/")
    }

    /** Device-owner only: allowlist our app and the phone app, keep the power menu, block uninstall and safe mode. */
    fun prepareOwner(ctx: Context) {
        if (!isOwner(ctx)) return
        runCatching {
            val d = dpm(ctx); val a = admin(ctx)
            d.setLockTaskPackages(a, (listOf(ctx.packageName) + dialers(ctx)).toTypedArray())
            if (Build.VERSION.SDK_INT >= 28) {
                d.setLockTaskFeatures(
                    a, DevicePolicyManager.LOCK_TASK_FEATURE_GLOBAL_ACTIONS or DevicePolicyManager.LOCK_TASK_FEATURE_SYSTEM_INFO
                )
            }
            d.setUninstallBlocked(a, ctx.packageName, true)
            d.addUserRestriction(a, UserManager.DISALLOW_SAFE_BOOT)
        }
    }

    /** Removes every protection so the phone is never stuck. Called only after the parent PIN or the parent's unlink. */
    fun release(ctx: Context) {
        runCatching {
            val d = dpm(ctx); val a = admin(ctx)
            if (isOwner(ctx)) {
                d.setUninstallBlocked(a, ctx.packageName, false)
                d.clearUserRestriction(a, UserManager.DISALLOW_SAFE_BOOT)
                d.setLockTaskPackages(a, arrayOf())
                @Suppress("DEPRECATION")
                d.clearDeviceOwnerApp(ctx.packageName)
            } else if (isAdmin(ctx)) {
                d.removeActiveAdmin(a)
            }
        }
    }

    fun adminIntent(ctx: Context) = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
        .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin(ctx))
        .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "حتى ما ينحذف رقيب بدون علم بابا وماما.")

    fun startGuard(ctx: Context) {
        ContextCompat.startForegroundService(ctx, Intent(ctx, GuardService::class.java))
    }

    private fun installed(pm: PackageManager, pkg: String) =
        runCatching { pm.getPackageInfo(pkg, 0); true }.getOrDefault(false)
}
