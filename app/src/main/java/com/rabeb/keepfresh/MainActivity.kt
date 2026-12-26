package com.rabeb.keepfresh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.rabeb.keepfresh.data.local.KeepFreshDatabase
import com.rabeb.keepfresh.data.repository.FridgeRepository
import com.rabeb.keepfresh.ui.AppNavigation
import com.rabeb.keepfresh.ui.fridge.FridgeScreen
import com.rabeb.keepfresh.ui.fridge.FridgeViewModel
import com.rabeb.keepfresh.ui.theme.KeepFreshTheme

class MainActivity : ComponentActivity() {

    private val fridgeViewModel: FridgeViewModel by viewModels {
        val database = KeepFreshDatabase.getInstance(applicationContext)
        val repository = FridgeRepository(database.productDao())
        FridgeViewModel.factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KeepFreshTheme {
                val uiState by fridgeViewModel.uiState.collectAsState()

                AppNavigation(
                    fridge = { onAddClick ->
                        FridgeScreen(
                            uiState = uiState,
                            onFilterSelected = fridgeViewModel::onFilterSelected,
                            onSearchQueryChanged = fridgeViewModel::onSearchQueryChanged,
                            onQuantityDelta = fridgeViewModel::updateQuantity,
                            onMarkStatus = fridgeViewModel::markProductStatus,
                            onConsumeError = fridgeViewModel::consumeError,
                            onAddClick = onAddClick
                        )
                    }
                )
            }
        }
    }
}
