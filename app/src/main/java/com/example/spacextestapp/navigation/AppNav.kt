package com.example.spacextestapp.navigation


import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spacextestapp.presentation.favsscreen.FavoritesScreen
import com.example.spacextestapp.presentation.detailsscreen.LaunchDetailsScreen
import com.example.spacextestapp.presentation.listscreen.LaunchListScreen


@Composable
fun AppNav() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Destinations.LIST) {
        composable(Destinations.LIST) {
            LaunchListScreen(
                onOpenDetails = { id -> nav.navigate("details/$id") },
                onOpenFavorites = { nav.navigate(Destinations.FAVORITES) },
            )
        }
        composable(
            route = Destinations.DETAILS,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            val id = it.arguments?.getString("id")!!
            LaunchDetailsScreen(
                id = id,
                onBack = { nav.popBackStack() },
            )
        }
        composable(Destinations.FAVORITES) {
            FavoritesScreen(
                onBack = { nav.popBackStack() },
                onOpenDetails = { id -> nav.navigate("details/$id") },
            )
        }
    }
}