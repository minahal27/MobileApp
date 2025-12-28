package com.mymood

import android.app.Application
import com.mymood.reminder.ReminderScheduler

class MyMoodApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Ensure notification channel exists for reminders
        ReminderScheduler.ensureChannel(this)
    }
}
