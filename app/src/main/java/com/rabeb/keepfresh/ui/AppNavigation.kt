package com.rabeb.keepfresh.ui
import com.rabeb.keepfresh.ui.fridge.FridgeViewModel
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rabeb.keepfresh.ui.add.AddProductScreen
import androidx.lifecycle.viewmodel.compose.viewModel

object Routes {
    const val FRIDGE = "fridge"
    const val ADD = "add"
}

@Composable
fun AppNavigation(
    fridgeViewModel: FridgeViewModel = viewModel(),
    fridge: @Composable (onAddClick: () -> Unit) -> Unit
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.FRIDGE) {
        composable(Routes.FRIDGE) {
            fridge { navController.navigate(Routes.ADD) }
        }
        composable(Routes.ADD) {
            AddProductScreen(
                onSave = { name, quantity, expiryDateMillis, expiryType ->
                    val added = fridgeViewModel.addProduct(
                        name = name,
                        quantity = quantity,
                        expiryDateMillis = expiryDateMillis,
                        expiryType = expiryType
                    )
                    if (added) {
                        navController.popBackStack()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}