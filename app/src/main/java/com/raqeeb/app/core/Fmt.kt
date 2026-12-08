package com.raqeeb.app.core

object Fmt {
    /** "ساعة", "ساعتين", "45 دقيقة", "ساعة و 20 دقيقة" */
    fun mins(m: Int): String {
        if (m <= 0) return "صفر"
        val h = m / 60; val r = m % 60
        val hs = when (h) { 0 -> ""; 1 -> "ساعة"; 2 -> "ساعتين"; in 3..10 -> "$h ساعات"; else -> "$h ساعة" }
        return when {
            h == 0 -> "$r دقيقة"
            r == 0 -> hs
            else -> "$hs و $r دقيقة"
        }
    }

    /** Compact: "1 س 24 د" */
    fun short(sec: Long): String {
        val m = (sec / 60).toInt(); val h = m / 60; val r = m % 60
        return when { h == 0 -> "$r د"; r == 0 -> "$h س"; else -> "$h س $r د" }
    }

    fun clock(sec: Long): String {
        val h = sec / 3600; val m = (sec % 3600) / 60; val s = sec % 60
        return if (h > 0) "%d:%02d".format(h, m) else "%d:%02d".format(m, s)
    }

    fun ago(ms: Long): String {
        val d = (System.currentTimeMillis() - ms) / 1000
        return when {
            ms <= 0 -> "ما وصل بعد"
            d < 60 -> "هسه"
            d < 3600 -> "قبل ${d / 60} دقيقة"
            d < 86400 -> "قبل ${d / 3600} ساعة"
            else -> "قبل ${d / 86400} يوم"
        }
    }

    fun time(ms: Long): String {
        val c = java.util.Calendar.getInstance().apply { timeInMillis = ms }
        var h = c.get(java.util.Calendar.HOUR_OF_DAY); val pm = h >= 12; h = if (h % 12 == 0) 12 else h % 12
        return "%d:%02d %s".format(h, c.get(java.util.Calendar.MINUTE), if (pm) "م" else "ص")
    }
}
