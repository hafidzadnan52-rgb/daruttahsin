package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class DaruttahsinBackgroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var loopJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel(this)
        BackgroundServiceController.setServiceRunning(this, true)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            BackgroundServicePreferences.setServiceEnabled(this, false)
            BackgroundServiceController.stopServiceAndWorkers(this)
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        if (!BackgroundServicePreferences.isServiceEnabled(this)) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val initialNotification = buildNotification(
            summary = BackgroundServicePreferences.getLastSummary(this),
            lastTime = BackgroundServicePreferences.getLastProcessedAt(this)
        )
        startForegroundCompat(initialNotification)
        BackgroundServiceController.setServiceRunning(this, true)

        if (intent?.action == ACTION_REFRESH_CONFIG || loopJob == null || loopJob?.isActive != true) {
            restartProcessingLoop()
        }
        return START_STICKY
    }

    private fun restartProcessingLoop() {
        loopJob?.cancel()
        loopJob = serviceScope.launch {
            while (isActive && BackgroundServicePreferences.isServiceEnabled(applicationContext)) {
                val summary = runCatching {
                    BackgroundServiceController.runDataProcessingCycle(applicationContext)
                }.getOrElse {
                    "Pemrosesan lokal aktif (menunggu koneksi)"
                }
                val lastAt = BackgroundServicePreferences.getLastProcessedAt(applicationContext)
                updateNotification(summary, lastAt)
                val sleepMs = BackgroundServiceController.effectiveDelayMillis(applicationContext)
                delay(sleepMs)
            }
        }
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        // Android 15+ dataSync 6-hour background window reached: gracefully hand off to WorkManager and stop foreground.
        BackgroundServiceController.schedulePeriodicWorker(applicationContext, replace = false)
        BackgroundServiceController.setServiceRunning(applicationContext, false)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        loopJob?.cancel()
        serviceScope.cancel()
        BackgroundServiceController.setServiceRunning(this, false)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startForegroundCompat(notification: Notification) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
    }

    private fun updateNotification(summary: String, lastTime: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(summary, lastTime))
    }

    private fun buildNotification(summary: String, lastTime: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, DaruttahsinBackgroundService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPi = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val mode = BackgroundServicePreferences.getPowerMode(this)
        val statusLine = if (lastTime != "-") {
            "Terakhir: $lastTime · $summary"
        } else {
            summary
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Daruttahsin Aktif (${mode.label})")
            .setContentText(statusLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(statusLine))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(openPi)
            .addAction(0, "Matikan Layanan", stopPi)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "daruttahsin_bg_service"
        const val NOTIFICATION_ID = 3001
        const val ACTION_STOP = "com.example.action.STOP_BG_SERVICE"
        const val ACTION_REFRESH_CONFIG = "com.example.action.REFRESH_BG_CONFIG"

        fun ensureChannel(context: Context) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Layanan Latar Belakang Daruttahsin",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Menampilkan status pemrosesan dan sinkronisasi data Daruttahsin secara berkelanjutan"
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }
}
