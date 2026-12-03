package com.fahad.wijha.ui.navigation

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fahad.wijha.ui.arrow.ArrowRoute
import com.fahad.wijha.ui.components.WijhaBottomBar
import com.fahad.wijha.ui.components.WijhaTab
import com.fahad.wijha.ui.locations.LocationDetailsRoute
import com.fahad.wijha.ui.locations.LocationsAction
import com.fahad.wijha.ui.locations.LocationsRoute
import com.fahad.wijha.ui.locations.form.EditLocationRoute
import com.fahad.wijha.ui.locations.form.ManualAddRoute
import com.fahad.wijha.ui.quickSave.QuickSaveRoute
import com.fahad.wijha.ui.settings.AboutScreen
import com.fahad.wijha.ui.settings.BatteryScreen
import com.fahad.wijha.ui.settings.LanguageScreen
import com.fahad.wijha.ui.settings.PermissionsScreen
import com.fahad.wijha.ui.settings.SettingsScreen
import com.fahad.wijha.ui.settings.ThemeScreen

const val LOCATION_ID_ARGUMENT = "locationId"
const val LOCATIONS_ACTION_ARGUMENT = "action"
const val LOCATION_SAVED_RESULT = "locationSaved"

private const val LOCATIONS_ACTION_NONE = "none"

object WijhaDestinations {
    const val ARROW = "arrow"
    const val LOCATIONS = "locations?$LOCATIONS_ACTION_ARGUMENT={$LOCATIONS_ACTION_ARGUMENT}"
    const val LOCATION_DETAILS = "location/{$LOCATION_ID_ARGUMENT}"
    const val SETTINGS = "settings"
    const val SETTINGS_LANGUAGE = "settings/language"
    const val SETTINGS_THEME = "settings/theme"
    const val SETTINGS_PERMISSIONS = "settings/permissions"
    const val SETTINGS_BATTERY = "settings/battery"
    const val SETTINGS_ABOUT = "settings/about"
    const val ADD_LOCATION = "add"
    const val QUICK_SAVE = "quicksave"
    const val EDIT_LOCATION = "edit/{$LOCATION_ID_ARGUMENT}"

    fun locationDetails(locationId: Long): String = "location/$locationId"

    fun editLocation(locationId: Long): String = "edit/$locationId"

    fun locations(action: LocationsAction = LocationsAction.NONE): String =
        "locations?$LOCATIONS_ACTION_ARGUMENT=${action.name.lowercase()}"
}

@Composable
fun WijhaNavHost(
    modifier: Modifier = Modifier,
    isNightMode: Boolean = false,
    onToggleNightMode: () -> Unit = {},
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val selectedTab = when (currentRoute) {
        WijhaDestinations.ARROW -> WijhaTab.NAVIGATION
        WijhaDestinations.LOCATIONS -> WijhaTab.LOCATIONS
        WijhaDestinations.SETTINGS -> WijhaTab.SETTINGS
        else -> null
    }

    fun openTab(tab: WijhaTab) {
        val destination = when (tab) {
            WijhaTab.NAVIGATION -> WijhaDestinations.ARROW
            WijhaTab.LOCATIONS -> WijhaDestinations.LOCATIONS
            WijhaTab.SETTINGS -> WijhaDestinations.SETTINGS
        }
        navController.navigate(destination) {
            popUpTo(WijhaDestinations.ARROW) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
    NavHost(
        navController = navController,
        startDestination = WijhaDestinations.ARROW,
        modifier = Modifier.weight(1f),
    ) {
        composable(WijhaDestinations.ARROW) {
            ArrowRoute(
                onOpenSettings = { navController.navigate(WijhaDestinations.SETTINGS) },
                onOpenLocations = { navController.navigate(WijhaDestinations.locations()) },
                onQuickSave = { navController.navigate(WijhaDestinations.QUICK_SAVE) },
                onToggleNightMode = onToggleNightMode,
                isNightMode = isNightMode,
            )
        }
        composable(
            route = WijhaDestinations.LOCATIONS,
            arguments = listOf(
                navArgument(LOCATIONS_ACTION_ARGUMENT) {
                    type = NavType.StringType
                    defaultValue = LOCATIONS_ACTION_NONE
                },
            ),
        ) { entry ->
            val savedNotice by entry.savedStateHandle
                .getStateFlow(LOCATION_SAVED_RESULT, false)
                .collectAsStateWithLifecycle()
            LocationsRoute(
                onLocationClick = { locationId ->
                    navController.navigate(WijhaDestinations.locationDetails(locationId))
                },
                onAddClick = { navController.navigate(WijhaDestinations.ADD_LOCATION) },
                action = LocationsAction.fromRoute(
                    entry.arguments?.getString(LOCATIONS_ACTION_ARGUMENT),
                ),
                showSavedConfirmation = savedNotice,
                onSavedConfirmationShown = { entry.savedStateHandle[LOCATION_SAVED_RESULT] = false },
                isNightMode = isNightMode,
            )
        }
        composable(
            route = WijhaDestinations.LOCATION_DETAILS,
            arguments = listOf(navArgument(LOCATION_ID_ARGUMENT) { type = NavType.LongType }),
        ) { entry ->
            val locationId = entry.arguments?.getLong(LOCATION_ID_ARGUMENT) ?: 0L
            LocationDetailsRoute(
                onOpenArrow = { navController.popBackStack(WijhaDestinations.ARROW, inclusive = false) },
                onEdit = { navController.navigate(WijhaDestinations.editLocation(locationId)) },
                onBack = { navController.popBackStack() },
                isNightMode = isNightMode,
            )
        }
        composable(WijhaDestinations.QUICK_SAVE) {
            QuickSaveRoute(
                onOpenEdit = { locationId ->
                    navController.navigate(WijhaDestinations.editLocation(locationId))
                },
                onOpenExisting = { locationId ->
                    navController.navigate(WijhaDestinations.locationDetails(locationId))
                },
                onBack = { navController.popBackStack() },
                isNightMode = isNightMode,
            )
        }
        composable(WijhaDestinations.ADD_LOCATION) {
            ManualAddRoute(
                onDone = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(LOCATION_SAVED_RESULT, true)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = WijhaDestinations.EDIT_LOCATION,
            arguments = listOf(navArgument(LOCATION_ID_ARGUMENT) { type = NavType.LongType }),
        ) {
            EditLocationRoute(
                onBack = { navController.popBackStack() },
                onDeleted = { navController.popBackStack(WijhaDestinations.LOCATIONS, inclusive = false) },
            )
        }
        composable(WijhaDestinations.SETTINGS) {
            SettingsScreen(
                onOpenLanguage = { navController.navigate(WijhaDestinations.SETTINGS_LANGUAGE) },
                onOpenTheme = { navController.navigate(WijhaDestinations.SETTINGS_THEME) },
                onOpenLocations = {
                    navController.navigate(WijhaDestinations.locations())
                },
                onOpenPermissions = { navController.navigate(WijhaDestinations.SETTINGS_PERMISSIONS) },
                onOpenBattery = { navController.navigate(WijhaDestinations.SETTINGS_BATTERY) },
                onOpenAbout = { navController.navigate(WijhaDestinations.SETTINGS_ABOUT) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(WijhaDestinations.SETTINGS_LANGUAGE) {
            LanguageScreen(onBack = { navController.popBackStack() })
        }
        composable(WijhaDestinations.SETTINGS_THEME) {
            ThemeScreen(onBack = { navController.popBackStack() })
        }
        composable(WijhaDestinations.SETTINGS_ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
        composable(WijhaDestinations.SETTINGS_BATTERY) {
            val context = LocalContext.current
            BatteryScreen(
                onBack = { navController.popBackStack() },
                onOpenBatterySettings = {
                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                },
            )
        }
        composable(WijhaDestinations.SETTINGS_PERMISSIONS) {
            val context = LocalContext.current
            PermissionsScreen(
                onBack = { navController.popBackStack() },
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

        if (selectedTab != null) {
            WijhaBottomBar(
                selected = selectedTab,
                onSelect = { tab -> if (tab != selectedTab) openTab(tab) },
            )
        }
    }
}
