package com.goldenring.app.core

import android.util.Log

/**
 * Простейший трекер KPI «Время нахождения в приложении».
 * Засекает суммарное время активных сессий. В реальном проекте данные
 * отправлялись бы во внешнюю аналитику или собственный бэкенд.
 */
object SessionTracker {
    private var sessionStart: Long = 0L
    var totalForegroundMs: Long = 0L
        private set

    fun onAppForeground() {
        sessionStart = System.currentTimeMillis()
    }

    fun onAppBackground() {
        if (sessionStart > 0) {
            totalForegroundMs += System.currentTimeMillis() - sessionStart
            sessionStart = 0
            Log.d("KPI", "Суммарное время в приложении: ${totalForegroundMs / 1000} c")
        }
    }
}
