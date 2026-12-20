package com.rabeb.keepfresh.ui.fridge

import com.rabeb.keepfresh.data.local.Product

/**
 * Filtres disponibles dans la barre supérieure / onglets de l'écran "Mon frigo".
 */
enum class FridgeFilter {
    ALL,          // Tous les produits actifs
    EXPIRING_SOON, // Produits dans la fenêtre d'alerte (ex. J-3)
    EXPIRED       // Produits dont la date est dépassée
}

/**
 * Modèle d'un élément prêt à être affiché dans la LazyColumn.
 * Évite de recalculer les badges de date directement dans les Composables.
 */
data class FridgeProductUiItem(
    val product: Product,
    val daysRemaining: Long,
    val badgeLabel: String,
    val isExpiringSoon: Boolean,
    val isExpired: Boolean
)

/**
 * État immuable observé par FridgeScreen via StateFlow.
 */
data class FridgeUiState(
    val isLoading: Boolean = false,
    val selectedFilter: FridgeFilter = FridgeFilter.ALL,
    val searchQuery: String = "",
    val alertDaysBefore: Int = 3,
    val items: List<FridgeProductUiItem> = emptyList(),
    val expiringSoonCount: Int = 0,
    val expiredCount: Int = 0,
    val errorMessage: String? = null
)
