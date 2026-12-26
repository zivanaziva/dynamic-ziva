package com.dynamicziva.app

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.content.Intent
import android.app.Notification
import android.os.Handler

class NotificationMonitorService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val n = sbn?.notification ?: return
        val extras = n.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val appName = try {
            packageManager.getApplicationLabel(
                packageManager.getApplicationInfo(sbn.packageName, 0)
            ).toString()
        } catch (_: Exception) { "Notifikasi" }

        val intent = Intent(this, PillOverlayService::class.java).apply {
            action = PillOverlayService.ACTION_SHOW
            putExtra(PillOverlayService.EXTRA_TITLE, title)
            putExtra(PillOverlayService.EXTRA_TEXT, text)
            putExtra(PillOverlayService.EXTRA_APP, appName)
        }
        try { startService(intent) } catch (_: Exception) { }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        Handler(mainLooper).postDelayed({
            val active = try { activeNotifications?.toList().orEmpty() } catch (_: Exception) { emptyList() }
            if (active.isEmpty()) {
                try {
                    startService(Intent(this, PillOverlayService::class.java).apply {
                        action = PillOverlayService.ACTION_HIDE
                    })
                } catch (_: Exception) { }
            } else {
                val latest = active.lastOrNull()?.notification
                val extras = latest?.extras
                try {
                    startService(Intent(this, PillOverlayService::class.java).apply {
                        action = PillOverlayService.ACTION_SHOW
                        putExtra(PillOverlayService.EXTRA_TITLE, extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty())
                        putExtra(PillOverlayService.EXTRA_TEXT, extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty())
                        putExtra(PillOverlayService.EXTRA_APP, "Notifikasi")
                    })
                } catch (_: Exception) { }
            }
        }, 250)
    }
}
