package com.fahad.wijha.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.core.app.NotificationCompat
import com.fahad.wijha.MainActivity
import com.fahad.wijha.R
import com.fahad.wijha.core.geo.TurnInstruction
import com.fahad.wijha.core.guidance.GuidanceSnapshot
import com.fahad.wijha.core.settings.LanguageSetting
import java.util.Locale

private const val CHANNEL_ID = "wijha_guidance"
private const val ARRIVAL_CHANNEL_ID = "wijha_arrival"
private const val ARABIC_LANGUAGE_CODE = "ar"
private const val ENGLISH_LANGUAGE_CODE = "en"
const val GUIDANCE_NOTIFICATION_ID = 1001
const val ARRIVAL_NOTIFICATION_ID = 1002

private val ARRIVAL_VIBRATION = longArrayOf(0, 300, 200, 300)

/**
 * Removes every notification Wijha can leave behind. Called on stop from any entry point, so a
 * notification can never outlive the guidance it describes, even if no service is running.
 */
fun cancelGuidanceNotifications(context: Context) {
    val manager = context.getSystemService(NotificationManager::class.java) ?: return
    manager.cancel(GUIDANCE_NOTIFICATION_ID)
    manager.cancel(ARRIVAL_NOTIFICATION_ID)
}

/** Builds the ongoing guidance notification and its channel. */
class GuidanceNotification(private val context: Context) {

    private val manager = context.getSystemService(NotificationManager::class.java)

    private var language: LanguageSetting? = null

    /**
     * The notification follows the language chosen in the app, not the phone's language: an app set
     * to Arabic must not push English notifications, which is what happened before.
     */
    private var strings: Context = context

    fun applyLanguage(setting: LanguageSetting) {
        if (setting == language) return
        language = setting
        strings = localizedContext(setting)
    }

    private fun localizedContext(setting: LanguageSetting): Context {
        val locale = when (setting) {
            LanguageSetting.ARABIC -> Locale(ARABIC_LANGUAGE_CODE)
            LanguageSetting.ENGLISH -> Locale(ENGLISH_LANGUAGE_CODE)
            LanguageSetting.SYSTEM -> return context
        }
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        return context.createConfigurationContext(configuration)
    }

    fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            strings.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = strings.getString(R.string.notification_channel_description)
            setShowBadge(false)
            setSound(null, null)
        }
        manager?.createNotificationChannel(channel)

        val arrivalChannel = NotificationChannel(
            ARRIVAL_CHANNEL_ID,
            strings.getString(R.string.notification_arrival_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = strings.getString(R.string.notification_arrival_channel_description)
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

        return NotificationCompat.Builder(strings, ARRIVAL_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(strings.getString(R.string.notification_arrival_title))
            .setContentText(strings.getString(R.string.notification_arrival_body, targetName))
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

        val stopGuidance = PendingIntent.getBroadcast(
            context,
            2,
            Intent(context, GuidanceStopReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val targetName = snapshot.target?.name.orEmpty()
        val title = if (targetName.isEmpty()) {
            strings.getString(R.string.app_name)
        } else {
            strings.getString(R.string.notification_title, targetName)
        }
        val body = when {
            snapshot.arrived -> strings.getString(R.string.notification_arrived)
            snapshot.isAccuracyWeak -> strings.getString(R.string.arrow_accuracy_weak)
            snapshot.distanceMeters != null -> strings.getString(
                R.string.notification_body,
                distanceText(snapshot.distanceMeters),
                instructionText(snapshot.instruction),
            )
            else -> strings.getString(R.string.arrow_waiting_for_fix)
        }

        return NotificationCompat.Builder(strings, CHANNEL_ID)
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
            .addAction(
                R.drawable.ic_stop_guidance,
                strings.getString(R.string.notification_stop_action),
                stopGuidance,
            )
            .build()
    }

    private fun distanceText(distanceMeters: Double): String =
        if (distanceMeters < METERS_PER_KILOMETER) {
            strings.getString(R.string.arrow_distance_meters, distanceMeters.toInt().toString())
        } else {
            strings.getString(
                R.string.arrow_distance_kilometers,
                String.format("%.1f", distanceMeters / METERS_PER_KILOMETER),
            )
        }

    private fun instructionText(instruction: TurnInstruction?): String = when (instruction) {
        TurnInstruction.STRAIGHT_AHEAD -> strings.getString(R.string.instruction_straight_ahead)
        TurnInstruction.TURN_LEFT -> strings.getString(R.string.instruction_turn_left)
        TurnInstruction.TURN_RIGHT -> strings.getString(R.string.instruction_turn_right)
        TurnInstruction.TURN_AROUND -> strings.getString(R.string.instruction_turn_around)
        null -> strings.getString(R.string.instruction_straight_ahead)
    }

    private companion object {
        const val METERS_PER_KILOMETER = 1000.0
    }
}
