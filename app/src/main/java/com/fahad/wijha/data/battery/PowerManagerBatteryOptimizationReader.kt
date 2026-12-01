package com.fahad.wijha.data.battery

import android.content.Context
import android.os.PowerManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PowerManagerBatteryOptimizationReader @Inject constructor(
    @ApplicationContext private val context: Context,
) : BatteryOptimizationReader {

    override fun isExemptFromOptimization(): Boolean {
        val powerManager = context.getSystemService(PowerManager::class.java) ?: return false
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }
}
