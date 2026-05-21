package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.di.AppContainer

class PaisaTrackerApp : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val dailyReminderChannel = NotificationChannel(
                "daily_reminder",
                "Daily Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily notification prompt to log transactions."
            }

            val impulseUnlockChannel = NotificationChannel(
                "impulse_unlock",
                "Impulse Vault Unlocks",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when an item is unlocked from the 24-hour cooldown vault."
            }

            val upiDetectedChannel = NotificationChannel(
                "upi_detected",
                "UPI Auto-Import",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when a UPI transactional text is automatically parsing."
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager?.run {
                createNotificationChannel(dailyReminderChannel)
                createNotificationChannel(impulseUnlockChannel)
                createNotificationChannel(upiDetectedChannel)
            }
        }
    }
}
