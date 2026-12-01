package com.fahad.wijha.service

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Starts and stops the guidance service; the only place that knows the service intent. */
interface GuidanceServiceStarter {
    fun start()
    fun stop()
}

@Singleton
class GuidanceServiceController @Inject constructor(
    @ApplicationContext private val context: Context,
) : GuidanceServiceStarter {

    override fun start() {
        ContextCompat.startForegroundService(
            context,
            Intent(context, WijhaGuidanceService::class.java),
        )
    }

    override fun stop() {
        context.stopService(Intent(context, WijhaGuidanceService::class.java))
    }
}
