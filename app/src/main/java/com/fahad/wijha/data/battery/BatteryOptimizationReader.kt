package com.fahad.wijha.data.battery

interface BatteryOptimizationReader {
    /** True when the system is already letting the app run without battery restrictions. */
    fun isExemptFromOptimization(): Boolean
}
