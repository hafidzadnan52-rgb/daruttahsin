package com.example.service

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.PowerManager
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.DaruttahsinRepository
import com.example.model.getAttendanceRecapAllTime
import com.example.model.getStudentTargetEvaluation
import com.example.notifications.StudyReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

enum class PowerMode(val id: String, val label: String, val intervalMinutes: Long) {
    POWER_SAVER("saver", "Hemat Daya (30 menit)", 30L),
    BALANCED("balanced", "Seimbang (15 menit)", 15L),
    RESPONSIVE("responsive", "Responsif (5 menit)", 5L);

    companion object {
        fun fromId(id: String?): PowerMode = entries.find { it.id == id } ?: BALANCED
    }
}

data class BackgroundServiceStatus(
    val serviceEnabled: Boolean = true,
    val isRunning: Boolean = false,
    val autoStartOnBoot: Boolean = true,
    val powerMode: PowerMode = PowerMode.BALANCED,
    val lastProcessedAt: String = "-",
    val processedCycles: Int = 0,
    val lastSummary: String = "Menunggu siklus pemrosesan...",
    val isBatteryOptimizationIgnored: Boolean = false,
    val isDevicePowerSaveMode: Boolean = false
)

object BackgroundServicePreferences {
    private const val PREF_NAME = "daruttahsin_bg_prefs"
    private const val KEY_SERVICE_ENABLED = "service_enabled"
    private const val KEY_AUTO_START_BOOT = "auto_start_boot"
    private const val KEY_POWER_MODE = "power_mode"
    private const val KEY_LAST_PROCESSED = "last_processed_at"
    private const val KEY_CYCLES = "processed_cycles"
    private const val KEY_LAST_SUMMARY = "last_summary"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun isServiceEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SERVICE_ENABLED, true)

    fun setServiceEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SERVICE_ENABLED, enabled).apply()
    }

    fun isAutoStartEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTO_START_BOOT, true)

    fun setAutoStartEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_START_BOOT, enabled).apply()
    }

    fun getPowerMode(context: Context): PowerMode =
        PowerMode.fromId(prefs(context).getString(KEY_POWER_MODE, PowerMode.BALANCED.id))

    fun setPowerMode(context: Context, mode: PowerMode) {
        prefs(context).edit().putString(KEY_POWER_MODE, mode.id).apply()
    }

    fun getLastProcessedAt(context: Context): String =
        prefs(context).getString(KEY_LAST_PROCESSED, "-") ?: "-"

    fun getProcessedCycles(context: Context): Int =
        prefs(context).getInt(KEY_CYCLES, 0)

    fun getLastSummary(context: Context): String =
        prefs(context).getString(KEY_LAST_SUMMARY, "Siap memproses data di latar belakang")
            ?: "Siap memproses data di latar belakang"

    fun saveCycleResult(context: Context, timeStr: String, summary: String): Int {
        val nextCount = getProcessedCycles(context) + 1
        prefs(context).edit()
            .putString(KEY_LAST_PROCESSED, timeStr)
            .putInt(KEY_CYCLES, nextCount)
            .putString(KEY_LAST_SUMMARY, summary)
            .apply()
        return nextCount
    }
}

object BackgroundServiceController {
    private const val PERIODIC_WORK_NAME = "daruttahsin_bg_sync_work"
    private const val IMMEDIATE_WORK_NAME = "daruttahsin_bg_immediate_work"

    @Volatile
    private var serviceRunningFlag: Boolean = false

    private val _statusFlow = MutableStateFlow(BackgroundServiceStatus())
    val statusFlow: StateFlow<BackgroundServiceStatus> = _statusFlow.asStateFlow()

    fun setServiceRunning(context: Context, running: Boolean) {
        serviceRunningFlag = running
        refreshStatus(context)
    }

    fun refreshStatus(context: Context) {
        val appCtx = context.applicationContext
        val pm = appCtx.getSystemService(Context.POWER_SERVICE) as PowerManager
        _statusFlow.value = BackgroundServiceStatus(
            serviceEnabled = BackgroundServicePreferences.isServiceEnabled(appCtx),
            isRunning = serviceRunningFlag,
            autoStartOnBoot = BackgroundServicePreferences.isAutoStartEnabled(appCtx),
            powerMode = BackgroundServicePreferences.getPowerMode(appCtx),
            lastProcessedAt = BackgroundServicePreferences.getLastProcessedAt(appCtx),
            processedCycles = BackgroundServicePreferences.getProcessedCycles(appCtx),
            lastSummary = BackgroundServicePreferences.getLastSummary(appCtx),
            isBatteryOptimizationIgnored = pm.isIgnoringBatteryOptimizations(appCtx.packageName),
            isDevicePowerSaveMode = pm.isPowerSaveMode
        )
    }

    fun startIfEnabled(context: Context): Boolean {
        val appCtx = context.applicationContext
        if (!BackgroundServicePreferences.isServiceEnabled(appCtx)) {
            refreshStatus(appCtx)
            return false
        }
        schedulePeriodicWorker(appCtx)
        val started = runCatching {
            val intent = Intent(appCtx, DaruttahsinBackgroundService::class.java)
            ContextCompat.startForegroundService(appCtx, intent)
            true
        }.getOrElse {
            // On Android 15+ background restrictions (e.g. after boot), fall back gracefully to WorkManager.
            enqueueImmediateWorker(appCtx)
            false
        }
        refreshStatus(appCtx)
        return started
    }

    fun setServiceEnabled(context: Context, enabled: Boolean) {
        val appCtx = context.applicationContext
        BackgroundServicePreferences.setServiceEnabled(appCtx, enabled)
        if (enabled) {
            startIfEnabled(appCtx)
        } else {
            stopServiceAndWorkers(appCtx)
        }
    }

    fun stopServiceAndWorkers(context: Context) {
        val appCtx = context.applicationContext
        serviceRunningFlag = false
        runCatching {
            appCtx.stopService(Intent(appCtx, DaruttahsinBackgroundService::class.java))
        }
        runCatching {
            WorkManager.getInstance(appCtx).cancelUniqueWork(PERIODIC_WORK_NAME)
            WorkManager.getInstance(appCtx).cancelUniqueWork(IMMEDIATE_WORK_NAME)
        }
        val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(DaruttahsinBackgroundService.NOTIFICATION_ID)
        refreshStatus(appCtx)
    }

    fun setAutoStartOnBoot(context: Context, enabled: Boolean) {
        BackgroundServicePreferences.setAutoStartEnabled(context, enabled)
        refreshStatus(context)
    }

    fun setPowerMode(context: Context, mode: PowerMode) {
        val appCtx = context.applicationContext
        BackgroundServicePreferences.setPowerMode(appCtx, mode)
        if (BackgroundServicePreferences.isServiceEnabled(appCtx)) {
            schedulePeriodicWorker(appCtx, replace = true)
            runCatching {
                val intent = Intent(appCtx, DaruttahsinBackgroundService::class.java).apply {
                    action = DaruttahsinBackgroundService.ACTION_REFRESH_CONFIG
                }
                ContextCompat.startForegroundService(appCtx, intent)
            }
        }
        refreshStatus(appCtx)
    }

    fun schedulePeriodicWorker(context: Context, replace: Boolean = false) {
        val appCtx = context.applicationContext
        val mode = BackgroundServicePreferences.getPowerMode(appCtx)
        val intervalMinutes = maxOf(15L, mode.intervalMinutes)
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()
        val request = PeriodicWorkRequestBuilder<BackgroundSyncWorker>(
            intervalMinutes,
            TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(appCtx).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            if (replace) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun enqueueImmediateWorker(context: Context) {
        val appCtx = context.applicationContext
        val request = OneTimeWorkRequestBuilder<BackgroundSyncWorker>().build()
        WorkManager.getInstance(appCtx).enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun effectiveDelayMillis(context: Context): Long {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val baseMin = BackgroundServicePreferences.getPowerMode(context).intervalMinutes
        val multiplier = if (pm.isPowerSaveMode) 2L else 1L
        return TimeUnit.MINUTES.toMillis(baseMin * multiplier)
    }

    suspend fun runDataProcessingCycle(context: Context): String = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        val repo = DaruttahsinRepository(appCtx)
        val hasNetwork = isNetworkAvailable(appCtx)
        val pm = appCtx.getSystemService(Context.POWER_SERVICE) as PowerManager
        val syncedRemote = if (hasNetwork) {
            runCatching { repo.initializeAndSync() }.getOrDefault(false)
        } else {
            false
        }

        val bundle = repo.getCurrentBundle()
        val students = bundle.students.values.toList()

        // Background computation off the UI thread: evaluate target achievements, attendance recap, and reminder schedule.
        var targetMetCount = 0
        var totalHadir = 0
        students.forEach { stu ->
            val ev = getStudentTargetEvaluation(stu, bundle.sessions)
            if (ev?.weekly?.met == true) targetMetCount++
            val att = getAttendanceRecapAllTime(stu, bundle.sessions)
            totalHadir += att.hadir
        }

        if (bundle.studyReminders.isNotEmpty()) {
            StudyReminderScheduler.scheduleReminders(appCtx, bundle.studyReminders)
        }

        val timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        val syncState = when {
            syncedRemote -> "Tersinkron Cloud"
            hasNetwork -> "Mode Lokal"
            else -> "Offline Hemat Daya"
        }
        val powerNote = if (pm.isPowerSaveMode) " · Mode Hemat Baterai" else ""
        val summary = "${students.size} santri · ${bundle.sessions.size} sesi · $targetMetCount target pekan ($syncState$powerNote)"

        BackgroundServicePreferences.saveCycleResult(appCtx, timeStr, summary)
        refreshStatus(appCtx)
        summary
    }
}
