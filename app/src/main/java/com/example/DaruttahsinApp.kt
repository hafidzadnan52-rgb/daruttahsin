package com.example

import android.app.Application
import com.example.notifications.StudyReminderScheduler
import com.example.service.BackgroundServiceController
import com.example.service.DaruttahsinBackgroundService

class DaruttahsinApp : Application() {
    override fun onCreate() {
        super.onCreate()
        StudyReminderScheduler.ensureChannel(this)
        DaruttahsinBackgroundService.ensureChannel(this)
        BackgroundServiceController.refreshStatus(this)
    }
}
