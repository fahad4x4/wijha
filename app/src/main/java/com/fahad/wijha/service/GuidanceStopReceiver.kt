package com.fahad.wijha.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.fahad.wijha.data.repository.GuidanceStopper
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * The stop action inside the ongoing notification. Guidance ends here exactly as it does from the
 * arrow screen: the destination is cleared, the stored id is forgotten, the notification goes away
 * and the foreground service is stopped.
 */
@AndroidEntryPoint
class GuidanceStopReceiver : BroadcastReceiver() {

    @Inject
    lateinit var guidanceStopper: GuidanceStopper

    override fun onReceive(context: Context, intent: Intent) {
        guidanceStopper.stop()
        context.stopService(Intent(context, WijhaGuidanceService::class.java))
        cancelGuidanceNotifications(context)
    }
}
