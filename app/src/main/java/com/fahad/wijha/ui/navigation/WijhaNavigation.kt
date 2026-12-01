package com.fahad.wijha.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fahad.wijha.ui.arrow.ArrowRoute
import com.fahad.wijha.ui.locations.LocationsRoute

object WijhaDestinations {
    const val ARROW = "arrow"
    const val LOCATIONS = "locations"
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
            )
        }
        composable(WijhaDestinations.LOCATIONS) {
            LocationsRoute()
        }
    }
}
