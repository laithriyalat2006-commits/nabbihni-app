package com.nabbihni.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TeamsNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastText: String = ""

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.microsoft.teams") return

        val prefs = getSharedPreferences("nabbihni_prefs", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("assistant_enabled", false)
        val apiKey = prefs.getString("gemini_api_key", "").orEmpty()
        if (!enabled || apiKey.isBlank()) return

        val extras = sbn.notification.extras
        val sender = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: "Teams"
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()

        if (text.isBlank() || text == lastText) return
        lastText = text

        scope.launch {
            val decision = GeminiAnalyzer.analyze(apiKey, sender, text) ?: return@launch
            if (decision.important) {
                showAlertNotification(decision.title, decision.summary)
            }
        }
    }

    private fun showAlertNotification(title: String, body: String) {
        val channelId = "nabbihni_ai_alerts"
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "تنبيهات نبهني الذكية",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notif = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notif)
    }
}
