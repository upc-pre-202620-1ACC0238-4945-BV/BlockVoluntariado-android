package com.example.blockvoluntariado.core.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.blockvoluntariado.R
import com.example.blockvoluntariado.feature.notifications.domain.model.AppNotification

object LocalNotificationSoundHelper {
    private const val CHANNEL_ID = "bv_alerts_channel"
    private const val PREFS_NAME = "bv_seen_notifications"
    private const val KEY_SEEN_IDS = "seen_ids"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val soundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.notification_sound}")
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Alertas BlockVoluntariado",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notificaciones de postulaciones, actividades, certificados y calificaciones"
            setSound(soundUri, attrs)
            enableVibration(true)
        }
        nm.createNotificationChannel(channel)
    }

    fun playNotificationTone(context: Context) {
        runCatching {
            val mp = MediaPlayer.create(context.applicationContext, R.raw.notification_sound)
            mp?.setOnCompletionListener { player -> player.release() }
            mp?.start()
        }
    }

    @Synchronized
    fun notifyNewUnread(context: Context, userId: Long, notifications: List<AppNotification>) {
        if (userId <= 0L || notifications.isEmpty()) return
        ensureChannel(context)

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val prefKey = "${KEY_SEEN_IDS}_$userId"
        val seen = prefs.getStringSet(prefKey, emptySet())?.toMutableSet() ?: mutableSetOf()
        val unread = notifications.filter { !it.isRead }
        val fresh = unread.filter { !seen.contains(it.id.toString()) }
        if (fresh.isEmpty()) return

        fresh.forEach { seen.add(it.id.toString()) }
        prefs.edit().putStringSet(prefKey, seen).apply()

        val hasPostPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        if (hasPostPermission) {
            val soundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.notification_sound}")
            val manager = NotificationManagerCompat.from(context)
            fresh.take(3).forEach { notif ->
                val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(notif.title)
                    .setContentText(notif.message)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(notif.message))
                    .setSound(soundUri)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                runCatching {
                    manager.notify(notif.id.toInt(), builder.build())
                }
            }
        }
        playNotificationTone(context)
    }
}
