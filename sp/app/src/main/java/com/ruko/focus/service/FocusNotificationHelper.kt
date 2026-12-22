package com.ruko.focus.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.ruko.focus.MainActivity
import com.ruko.focus.R

object FocusNotificationHelper {

    private const val CHANNEL_FOCUS = "ruko_focus_channel"
    private const val NOTIF_PASS_EXPIRY = 1001

    fun ensureChannels(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_FOCUS,
            "Ruko Focus Nudges",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Calm local reminders when a timed pass ends"
            setShowBadge(false)
        }
        nm.createNotificationChannel(channel)
    }

    fun showPassExpiredNudge(context: Context, appName: String) {
        if (!PermissionHelper.isNotificationsEnabled(context)) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_FOCUS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Time up bhai! ($appName)")
            .setContentText("Pass khatam. Chalo wapas kaam pe lag jaate hain.")
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        nm.notify(NOTIF_PASS_EXPIRY, notification)
    }
}
