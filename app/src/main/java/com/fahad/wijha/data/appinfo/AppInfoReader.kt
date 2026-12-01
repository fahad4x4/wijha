package com.fahad.wijha.data.appinfo

data class AppInfo(
    val versionName: String,
    val versionCode: Long,
)

interface AppInfoReader {
    fun appInfo(): AppInfo
}
