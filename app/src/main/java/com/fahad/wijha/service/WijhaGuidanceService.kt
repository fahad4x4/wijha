package com.fahad.wijha.service

import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.fahad.wijha.core.guidance.ArrivalNotifier
import com.fahad.wijha.core.guidance.GuidanceTracker
import com.fahad.wijha.data.repository.LocationRepository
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
import android.Manifest
import android.content.pm.ServiceInfo
import android.os.Build

/**
 * Keeps guidance alive while the phone is locked: it runs the same [GuidanceTracker] the arrow
 * screen uses and keeps an ongoing notification up to date. All the arithmetic lives in core.
 */
@AndroidEntryPoint
class WijhaGuidanceService : Service() {

    @Inject
    lateinit var locationRepository: LocationRepository

    @Inject
    lateinit var locationSource: LocationSource

    @Inject
    lateinit var compassSource: CompassSource

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val tracker = GuidanceTracker()
    private val arrivalNotifier = ArrivalNotifier()
    private lateinit var guidanceNotification: GuidanceNotification
    private var updates: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        guidanceNotification = GuidanceNotification(this)
        guidanceNotification.ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!hasLocationPermission()) {
            stopSelf()
            return START_NOT_STICKY
        }

        startInForeground(guidanceNotification.build(emptySnapshot()))
        observeGuidance()
        return START_STICKY
    }

    private fun startInForeground(notification: android.app.Notification) {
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
                    if (snapshot.target == null) {
                        stopSelf()
                        return@collect
                    }
                    notify(snapshot)
                    if (arrivalNotifier.shouldNotify(snapshot.target?.id, snapshot.arrived)) {
                        notifyArrival(snapshot.target!!)
                    }
                }
        }
    }

    private fun notifyArrival(target: com.fahad.wijha.core.model.SavedLocation) {
        val manager = getSystemService(android.app.NotificationManager::class.java) ?: return
        manager.notify(ARRIVAL_NOTIFICATION_ID, guidanceNotification.buildArrival(target.name))
    }

    private fun notify(snapshot: com.fahad.wijha.core.guidance.GuidanceSnapshot) {
        val manager = getSystemService(android.app.NotificationManager::class.java) ?: return
        manager.notify(GUIDANCE_NOTIFICATION_ID, guidanceNotification.build(snapshot))
    }

    private fun emptySnapshot() = com.fahad.wijha.core.guidance.GuidanceSnapshot(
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
        getSystemService(android.app.NotificationManager::class.java)
            ?.cancel(ARRIVAL_NOTIFICATION_ID)
        updates?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    private data class Reading(
        val target: com.fahad.wijha.core.model.SavedLocation?,
        val fix: com.fahad.wijha.core.model.PositionFix,
        val headingDegrees: Double,
    )
}
