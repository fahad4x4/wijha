package com.fahad.wijha.data.appinfo

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PackageManagerAppInfoReader @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppInfoReader {

    override fun appInfo(): AppInfo {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }
        return AppInfo(
            versionName = packageInfo.versionName ?: UNKNOWN_VERSION,
            versionCode = versionCode,
        )
    }

    private companion object {
        const val UNKNOWN_VERSION = "?"
    }
}
