package com.fahad.wijha.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fahad.wijha.ui.arrow.ArrowRoute

object WijhaDestinations {
    const val ARROW = "arrow"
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
            ArrowRoute()
        }
    }
}
