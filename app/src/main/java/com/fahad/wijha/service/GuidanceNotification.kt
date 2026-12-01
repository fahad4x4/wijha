package com.fahad.wijha.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.fahad.wijha.MainActivity
import com.fahad.wijha.R
import com.fahad.wijha.core.geo.TurnInstruction
import com.fahad.wijha.core.guidance.GuidanceSnapshot

private const val CHANNEL_ID = "wijha_guidance"
private const val ARRIVAL_CHANNEL_ID = "wijha_arrival"
const val GUIDANCE_NOTIFICATION_ID = 1001
const val ARRIVAL_NOTIFICATION_ID = 1002

private val ARRIVAL_VIBRATION = longArrayOf(0, 300, 200, 300)

/** Builds the ongoing guidance notification and its channel. */
class GuidanceNotification(private val context: Context) {

    private val manager = context.getSystemService(NotificationManager::class.java)

    fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notification_channel_description)
            setShowBadge(false)
        }
        manager?.createNotificationChannel(channel)

        val arrivalChannel = NotificationChannel(
            ARRIVAL_CHANNEL_ID,
            context.getString(R.string.notification_arrival_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_arrival_channel_description)
            setSound(null, null)
            enableVibration(true)
            vibrationPattern = ARRIVAL_VIBRATION
            setShowBadge(true)
        }
        manager?.createNotificationChannel(arrivalChannel)
    }

    /** Second notification, posted once per arrival: vibration only, no sound. */
    fun buildArrival(targetName: String): Notification {
        val openApp = PendingIntent.getActivity(
            context,
            1,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(context, ARRIVAL_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_arrival_title))
            .setContentText(context.getString(R.string.notification_arrival_body, targetName))
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(true)
            .setContentIntent(openApp)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVibrate(ARRIVAL_VIBRATION)
            .build()
    }

    fun build(snapshot: GuidanceSnapshot): Notification {
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val targetName = snapshot.target?.name.orEmpty()
        val title = if (targetName.isEmpty()) {
            context.getString(R.string.app_name)
        } else {
            context.getString(R.string.notification_title, targetName)
        }
        val body = when {
            snapshot.arrived -> context.getString(R.string.notification_arrived)
            snapshot.isAccuracyWeak -> context.getString(R.string.arrow_accuracy_weak)
            snapshot.distanceMeters != null -> context.getString(
                R.string.notification_body,
                distanceText(snapshot.distanceMeters),
                instructionText(snapshot.instruction),
            )
            else -> context.getString(R.string.arrow_waiting_for_fix)
        }

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setContentIntent(openApp)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
            .build()
    }

    private fun distanceText(distanceMeters: Double): String =
        if (distanceMeters < METERS_PER_KILOMETER) {
            context.getString(R.string.arrow_distance_meters, distanceMeters.toInt().toString())
        } else {
            context.getString(
                R.string.arrow_distance_kilometers,
                String.format("%.1f", distanceMeters / METERS_PER_KILOMETER),
            )
        }

    private fun instructionText(instruction: TurnInstruction?): String = when (instruction) {
        TurnInstruction.STRAIGHT_AHEAD -> context.getString(R.string.instruction_straight_ahead)
        TurnInstruction.TURN_LEFT -> context.getString(R.string.instruction_turn_left)
        TurnInstruction.TURN_RIGHT -> context.getString(R.string.instruction_turn_right)
        TurnInstruction.TURN_AROUND -> context.getString(R.string.instruction_turn_around)
        null -> context.getString(R.string.instruction_straight_ahead)
    }

    private companion object {
        const val METERS_PER_KILOMETER = 1000.0
    }
}
