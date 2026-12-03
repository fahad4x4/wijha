package com.fahad.wijha.service

import android.Manifest
import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.fahad.wijha.core.guidance.ArrivalNotifier
import com.fahad.wijha.core.guidance.GuidanceSnapshot
import com.fahad.wijha.core.guidance.GuidanceTracker
import com.fahad.wijha.core.model.PositionFix
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.data.repository.GuidanceStopper
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.settings.SettingsRepository
import com.fahad.wijha.data.source.CompassSource
import com.fahad.wijha.data.source.LocationSource
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Keeps guidance alive while the phone is locked: it runs the same [GuidanceTracker] the arrow
 * screen uses and keeps an ongoing notification up to date. All the arithmetic lives in core.
 *
 * The destination itself is the signal for staying alive: as soon as it is cleared — by the arrow
 * screen, by the notification action, or by deleting the target — the service removes its
 * notifications and stops, whether or not a position or compass reading has arrived.
 */
@AndroidEntryPoint
class WijhaGuidanceService : Service() {

    @Inject
    lateinit var locationRepository: LocationRepository

    @Inject
    lateinit var locationSource: LocationSource

    @Inject
    lateinit var compassSource: CompassSource

    @Inject
    lateinit var guidanceStopper: GuidanceStopper

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val tracker = GuidanceTracker()
    private val arrivalNotifier = ArrivalNotifier()
    private lateinit var guidanceNotification: GuidanceNotification
    private var targetWatch: Job? = null
    private var updates: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        guidanceNotification = GuidanceNotification(this)
        guidanceNotification.ensureChannel()
        followLanguage()
    }

    /** The notification speaks the language chosen in the app, even when the phone differs. */
    private fun followLanguage() {
        scope.launch {
            settingsRepository.settings.collect { settings ->
                guidanceNotification.applyLanguage(settings.language)
                guidanceNotification.ensureChannel()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_GUIDANCE) {
            guidanceStopper.stop()
            finishGuidance()
            return START_NOT_STICKY
        }

        if (!hasLocationPermission()) {
            stopSelf()
            return START_NOT_STICKY
        }

        // Foreground first: the system requires it right after startForegroundService.
        startInForeground(guidanceNotification.build(emptySnapshot()))

        if (locationRepository.selectedTarget.value == null) {
            finishGuidance()
            return START_NOT_STICKY
        }

        watchTarget()
        observeGuidance()
        return START_NOT_STICKY
    }

    /**
     * Ends guidance from the service side. The screen clears the target and expects the
     * notification to disappear with it, so this must not depend on sensor traffic.
     */
    private fun watchTarget() {
        if (targetWatch != null) return
        targetWatch = scope.launch {
            locationRepository.selectedTarget.collect { target ->
                if (target == null) finishGuidance()
            }
        }
    }

    private fun startInForeground(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                GUIDANCE_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION,
            )
        } else {
            ServiceCompat.startForeground(
                this,
                GUIDANCE_NOTIFICATION_ID,
                notification,
                0,
            )
        }
    }

    private fun observeGuidance() {
        if (updates != null) return
        updates = scope.launch {
            combine(
                locationRepository.selectedTarget,
                locationSource.positionUpdates(),
                compassSource.headingUpdates(),
            ) { target, fix, headingDegrees -> Reading(target, fix, headingDegrees) }
                .collect { reading ->
                    val snapshot = tracker.update(
                        target = reading.target,
                        fix = reading.fix,
                        compassHeadingDegrees = reading.headingDegrees,
                    )
                    if (snapshot.target == null) return@collect
                    notify(snapshot)
                    if (arrivalNotifier.shouldNotify(snapshot.target?.id, snapshot.arrived)) {
                        notifyArrival(snapshot.target!!)
                    }
                }
        }
    }

    /** Takes the notifications down and stops the service; safe to call more than once. */
    private fun finishGuidance() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        cancelGuidanceNotifications(this)
        stopSelf()
    }

    private fun notifyArrival(target: SavedLocation) {
        val manager = getSystemService(android.app.NotificationManager::class.java) ?: return
        manager.notify(ARRIVAL_NOTIFICATION_ID, guidanceNotification.buildArrival(target.name))
    }

    private fun notify(snapshot: GuidanceSnapshot) {
        val manager = getSystemService(android.app.NotificationManager::class.java) ?: return
        manager.notify(GUIDANCE_NOTIFICATION_ID, guidanceNotification.build(snapshot))
    }

    private fun emptySnapshot() = GuidanceSnapshot(
        target = locationRepository.selectedTarget.value,
        hasPosition = false,
        distanceMeters = null,
        arrowAngleDegrees = 0.0,
        instruction = null,
        arrived = false,
        accuracyMeters = 0.0,
        isAccuracyWeak = false,
        remainingFraction = 1f,
        remainingPercent = 100,
    )

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    override fun onDestroy() {
        targetWatch?.cancel()
        updates?.cancel()
        scope.cancel()
        cancelGuidanceNotifications(this)
        super.onDestroy()
    }

    private data class Reading(
        val target: SavedLocation?,
        val fix: PositionFix,
        val headingDegrees: Double,
    )

    companion object {
        /** Sent by the notification action: ends guidance without touching the sensors. */
        const val ACTION_STOP_GUIDANCE = "com.fahad.wijha.action.STOP_GUIDANCE"
    }
}
