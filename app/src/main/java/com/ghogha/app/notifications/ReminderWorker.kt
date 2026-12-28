package com.ghogha.app.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.ghogha.app.data.SarcasmEngine
import com.ghogha.app.data.StorageManager
import java.time.LocalTime

class ReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {

    override fun doWork(): Result {
        val storage = StorageManager(applicationContext)
        val state = storage.loadState()
        val np = state.notificationPrefs
        if (!np.enabled) return Result.success()

        val currentHour = LocalTime.now().hour
        val inActiveWindow = if (np.wakeHour <= np.sleepHour) {
            currentHour in np.wakeHour..np.sleepHour
        } else {
            currentHour >= np.wakeHour || currentHour <= np.sleepHour
        }
        if (!inActiveWindow) return Result.success()

        val dayIdx = storage.getCurrentCycleDay(state)
        val todayLog = state.monthLogs[dayIdx]
        val todayMins = todayLog?.minutes ?: 0
        val todayViol = todayLog?.violations ?: 0

        if (todayMins == 0 && !np.tauntOnZeroStudy) return Result.success()

        val (title, body) = SarcasmEngine.notificationMessage(
            strictness = state.strictness,
            todayMinutes = todayMins,
            goalMinutes = state.dailyGoalMinutes,
            violations = todayViol,
            userName = state.userName
        )
        NotificationHelper.showNotification(applicationContext, title, body, id = 2001)
        return Result.success()
    }
}
