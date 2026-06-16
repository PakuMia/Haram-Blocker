package com.pakumia.haramblocker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class HaramBlockerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val vpnChannel = NotificationChannel(
                "haram_blocker_vpn",
                "হারাম ব্লকার VPN",
                NotificationManager.IMPORTANCE_LOW
            )
            vpnChannel.description = "হারাম কন্টেন্ট ব্লক করার জন্য VPN নোটিফিকেশন"

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(vpnChannel)
        }
    }
}
