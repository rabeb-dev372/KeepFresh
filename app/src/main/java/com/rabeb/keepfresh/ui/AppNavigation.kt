package com.rabeb.keepfresh.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rabeb.keepfresh.ui.add.AddProductScreen

object Routes {
    const val FRIDGE = "fridge"
    const val ADD = "add"
}

@Composable
fun AppNavigation(
    fridge: @Composable (onAddClick: () -> Unit) -> Unit
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.FRIDGE) {
        composable(Routes.FRIDGE) {
            fridge { navController.navigate(Routes.ADD) }
        }
        composable(Routes.ADD) {
            AddProductScreen(
                onSave = { _, _, _ ->
                    // TODO : enregistrer le produit (étape suivante)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}