package com.ngxyzaudax.radiacode.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.wear.ongoing.OngoingActivity
import androidx.wear.ongoing.Status
import com.ngxyzaudax.radiacode.R
import com.ngxyzaudax.radiacode.RadiaCodeApp
import com.ngxyzaudax.radiacode.data.LiveReading
import com.ngxyzaudax.radiacode.presentation.MainActivity

internal object MonitoringNotification {
    private const val VISIBLE_CHANNEL_ID = "radiacode_monitor"
    private const val HIDDEN_CHANNEL_ID = "radiacode_monitor_hidden"
    const val NOTIFICATION_ID = 1
    private data class PostedNotificationState(val text: String, val showPersistentNotification: Boolean)

    private var lastPostedState: PostedNotificationState? = null

    fun createChannel(context: Context): Unit {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(VISIBLE_CHANNEL_ID, "RadiaCode", NotificationManager.IMPORTANCE_LOW),
        )
        manager.createNotificationChannel(
            NotificationChannel(HIDDEN_CHANNEL_ID, "RadiaCode (hidden)", NotificationManager.IMPORTANCE_NONE),
        )
    }

    fun build(
        context: Context,
        reading: LiveReading,
        showPersistentNotification: Boolean,
    ): Notification {
        val launchIntent = PendingIntent.getActivity(
            context,
            0,
            android.content.Intent(context, MainActivity::class.java).apply {
                action = android.content.Intent.ACTION_MAIN
                addCategory(android.content.Intent.CATEGORY_LAUNCHER)
                flags = android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val text = if (showPersistentNotification) {
            statusText(context, reading)
        } else {
            context.getString(R.string.monitoring_active)
        }
        lastPostedState = PostedNotificationState(text, showPersistentNotification)
        val channelId = if (showPersistentNotification) VISIBLE_CHANNEL_ID else HIDDEN_CHANNEL_ID
        val builder = NotificationCompat.Builder(context, channelId)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_stat_radiacode)
            .setContentIntent(launchIntent)
            .setOngoing(true)
        if (showPersistentNotification) {
            OngoingActivity.Builder(context, NOTIFICATION_ID, builder)
                .setStaticIcon(R.drawable.ic_stat_radiacode)
                .setTouchIntent(launchIntent)
                .setStatus(Status.Builder().addPart("dose", Status.TextPart(text)).build())
                .build()
                .apply(context)
        }
        return builder.build()
    }

    fun update(
        context: Context,
        reading: LiveReading,
        showPersistentNotification: Boolean,
    ): Unit {
        val text = if (showPersistentNotification) {
            statusText(context, reading)
        } else {
            context.getString(R.string.monitoring_active)
        }
        if (PostedNotificationState(text, showPersistentNotification) == lastPostedState) return
        context.getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID, build(context, reading, showPersistentNotification))
    }

    private fun statusText(context: Context, reading: LiveReading): String =
        if (reading.connected) {
            "${String.format("%.2f", reading.doseRate)} ${reading.doseLabel}"
        } else {
            context.getString(R.string.not_connected)
        }
}
