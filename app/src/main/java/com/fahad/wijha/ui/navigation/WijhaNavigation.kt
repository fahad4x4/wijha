package com.fahad.wijha.ui.navigation

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fahad.wijha.ui.arrow.ArrowRoute
import com.fahad.wijha.ui.locations.LocationDetailsRoute
import com.fahad.wijha.ui.locations.LocationsRoute
import com.fahad.wijha.ui.settings.AboutScreen
import com.fahad.wijha.ui.settings.BatteryScreen
import com.fahad.wijha.ui.settings.LanguageScreen
import com.fahad.wijha.ui.settings.PermissionsScreen
import com.fahad.wijha.ui.settings.SettingsScreen
import com.fahad.wijha.ui.settings.ThemeScreen

const val LOCATION_ID_ARGUMENT = "locationId"

object WijhaDestinations {
    const val ARROW = "arrow"
    const val LOCATIONS = "locations"
    const val LOCATION_DETAILS = "location/{$LOCATION_ID_ARGUMENT}"
    const val SETTINGS = "settings"
    const val SETTINGS_LANGUAGE = "settings/language"
    const val SETTINGS_THEME = "settings/theme"
    const val SETTINGS_PERMISSIONS = "settings/permissions"
    const val SETTINGS_BATTERY = "settings/battery"
    const val SETTINGS_ABOUT = "settings/about"

    fun locationDetails(locationId: Long): String = "location/$locationId"
}

@Composable
fun WijhaNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = WijhaDestinations.ARROW,
        modifier = modifier,
    ) {
        composable(WijhaDestinations.ARROW) {
            ArrowRoute(
                onOpenLocations = { navController.navigate(WijhaDestinations.LOCATIONS) },
                onOpenSettings = { navController.navigate(WijhaDestinations.SETTINGS) },
                onOpenImportExport = { navController.navigate(WijhaDestinations.LOCATIONS) },
            )
        }
        composable(WijhaDestinations.LOCATIONS) {
            LocationsRoute(
                onLocationClick = { locationId ->
                    navController.navigate(WijhaDestinations.locationDetails(locationId))
                },
            )
        }
        composable(
            route = WijhaDestinations.LOCATION_DETAILS,
            arguments = listOf(navArgument(LOCATION_ID_ARGUMENT) { type = NavType.LongType }),
        ) {
            LocationDetailsRoute(
                onOpenArrow = { navController.popBackStack(WijhaDestinations.ARROW, inclusive = false) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(WijhaDestinations.SETTINGS) {
            SettingsScreen(
                onOpenLanguage = { navController.navigate(WijhaDestinations.SETTINGS_LANGUAGE) },
                onOpenTheme = { navController.navigate(WijhaDestinations.SETTINGS_THEME) },
                onOpenImportExport = { navController.navigate(WijhaDestinations.LOCATIONS) },
                onOpenPermissions = { navController.navigate(WijhaDestinations.SETTINGS_PERMISSIONS) },
                onOpenBattery = { navController.navigate(WijhaDestinations.SETTINGS_BATTERY) },
                onOpenAbout = { navController.navigate(WijhaDestinations.SETTINGS_ABOUT) },
            )
        }
        composable(WijhaDestinations.SETTINGS_LANGUAGE) {
            LanguageScreen()
        }
        composable(WijhaDestinations.SETTINGS_THEME) {
            ThemeScreen()
        }
        composable(WijhaDestinations.SETTINGS_ABOUT) {
            AboutScreen()
        }
        composable(WijhaDestinations.SETTINGS_BATTERY) {
            val context = LocalContext.current
            BatteryScreen(
                onOpenBatterySettings = {
                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                },
            )
        }
        composable(WijhaDestinations.SETTINGS_PERMISSIONS) {
            val context = LocalContext.current
            PermissionsScreen(
                onOpenAppSettings = {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        ),
                    )
                },
            )
        }
    }
}
