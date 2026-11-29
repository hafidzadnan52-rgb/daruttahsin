package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.DaruttahsinRepository
import com.example.notifications.StudyReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        val pendingResult = goAsync()
        val appCtx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Re-schedule study alarms after device reboot.
                val bundle = runCatching { DaruttahsinRepository(appCtx).getCurrentBundle() }.getOrNull()
                if (bundle != null && bundle.studyReminders.isNotEmpty()) {
                    StudyReminderScheduler.scheduleReminders(appCtx, bundle.studyReminders)
                }

                // Auto-start background processing service if enabled by user.
                if (BackgroundServicePreferences.isServiceEnabled(appCtx) &&
                    BackgroundServicePreferences.isAutoStartEnabled(appCtx)
                ) {
                    BackgroundServiceController.schedulePeriodicWorker(appCtx, replace = false)
                    BackgroundServiceController.enqueueImmediateWorker(appCtx)
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                        BackgroundServiceController.startIfEnabled(appCtx)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
