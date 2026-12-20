package com.rabeb.keepfresh.ui.fridge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rabeb.keepfresh.data.local.ExpiryType
import com.rabeb.keepfresh.data.local.Product
import com.rabeb.keepfresh.data.local.ProductStatus
import com.rabeb.keepfresh.util.DateUtils
import java.util.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel de l'écran "Mon frigo" (MVVM).
 * Expose un StateFlow<FridgeUiState> immuable et traite les actions utilisateur
 * (filtrage, recherche, ajustement de quantité, consommation/gaspillage).
 */
class FridgeViewModel : ViewModel() {

    // Source de vérité interne des produits actifs (remplacée par Room/Repository à l'étape suivante).
    private val _products = MutableStateFlow(seedProducts())

    // État exposé en lecture seule à FridgeScreen.
    private val _uiState = MutableStateFlow(FridgeUiState(isLoading = true))
    val uiState: StateFlow<FridgeUiState> = _uiState.asStateFlow()

    init {
        // Recalcule l'état initial dès la création du ViewModel.
        refreshUiState()
    }

    fun onFilterSelected(filter: FridgeFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
        refreshUiState()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        refreshUiState()
    }

    fun onAlertDaysChanged(days: Int) {
        val safeDays = days.coerceAtLeast(0)
        _uiState.update { it.copy(alertDaysBefore = safeDays) }
        refreshUiState()
    }

    fun updateQuantity(productId: Long, delta: Int) {
        _products.update { list ->
            list.mapNotNull { product ->
                if (product.id != productId) {
                    product
                } else {
                    val newQty = product.quantity + delta
                    if (newQty <= 0) null else product.copy(quantity = newQty)
                }
            }
        }
        refreshUiState()
    }

    fun markProductStatus(productId: Long, newStatus: ProductStatus) {
        _products.update { list ->
            list.map { product ->
                if (product.id == productId) product.copy(status = newStatus) else product
            }
        }
        refreshUiState()
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /**
     * Calcule les badges, compteurs et filtres hors du Main Thread (Dispatchers.Default).
     */
    private fun refreshUiState() {
        val currentState = _uiState.value
        val sourceProducts = _products.value
        val nowMillis = System.currentTimeMillis()
        val offsetMillis = TimeZone.getDefault().getOffset(nowMillis).toLong()

        viewModelScope.launch {
            val computed = withContext(Dispatchers.Default) {
                // On ne garde dans le frigo que les produits actifs.
                val activeProducts = sourceProducts.filter { it.status == ProductStatus.ACTIVE }

                // Transformation en éléments UI enrichis avec DateUtils.
                val allUiItems = activeProducts.map { product ->
                    val days = DateUtils.daysUntilExpiry(
                        expiryDateMillis = product.expiryDateMillis,
                        nowMillis = nowMillis,
                        timeZoneOffsetMillis = offsetMillis
                    )
                    val expiringSoon = DateUtils.isExpiringSoon(
                        expiryDateMillis = product.expiryDateMillis,
                        alertDaysBefore = currentState.alertDaysBefore,
                        nowMillis = nowMillis,
                        timeZoneOffsetMillis = offsetMillis
                    )
                    val expired = DateUtils.isExpired(
                        expiryDateMillis = product.expiryDateMillis,
                        nowMillis = nowMillis,
                        timeZoneOffsetMillis = offsetMillis
                    )
                    val badge = DateUtils.expiryBadgeLabel(
                        expiryDateMillis = product.expiryDateMillis,
                        nowMillis = nowMillis,
                        timeZoneOffsetMillis = offsetMillis
                    )

                    FridgeProductUiItem(
                        product = product,
                        daysRemaining = days,
                        badgeLabel = badge,
                        isExpiringSoon = expiringSoon,
                        isExpired = expired
                    )
                }.sortedBy { it.daysRemaining } // Les plus urgents en premier.

                val expiringCount = allUiItems.count { it.isExpiringSoon }
                val expiredCount = allUiItems.count { it.isExpired }

                // Application du filtre d'onglet.
                val byFilter = when (currentState.selectedFilter) {
                    FridgeFilter.ALL -> allUiItems
                    FridgeFilter.EXPIRING_SOON -> allUiItems.filter { it.isExpiringSoon }
                    FridgeFilter.EXPIRED -> allUiItems.filter { it.isExpired }
                }

                // Application de la recherche texte (nom ou code-barres).
                val query = currentState.searchQuery.trim()
                val finalItems = if (query.isEmpty()) {
                    byFilter
                } else {
                    byFilter.filter { item ->
                        item.product.name.contains(query, ignoreCase = true) ||
                                item.product.barcode?.contains(query, ignoreCase = true) == true
                    }
                }

                ComputedFridgeData(
                    items = finalItems,
                    expiringSoonCount = expiringCount,
                    expiredCount = expiredCount
                )
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    items = computed.items,
                    expiringSoonCount = computed.expiringSoonCount,
                    expiredCount = computed.expiredCount,
                    errorMessage = null
                )
            }
        }
    }

    private data class ComputedFridgeData(
        val items: List<FridgeProductUiItem>,
        val expiringSoonCount: Int,
        val expiredCount: Int
    )

    private fun seedProducts(): List<Product> {
        val day = 86_400_000L
        val now = System.currentTimeMillis()
        return listOf(
            Product(
                id = 1L,
                barcode = "3017620422003",
                name = "Lait demi-écrémé",
                quantity = 1,
                expiryDateMillis = now + day,
                expiryType = ExpiryType.DLC
            ),
            Product(
                id = 2L,
                barcode = null,
                name = "Yaourts nature",
                quantity = 4,
                expiryDateMillis = now + (3 * day),
                expiryType = ExpiryType.DLC
            ),
            Product(
                id = 3L,
                barcode = "5449000000996",
                name = "Fromage râpé",
                quantity = 1,
                expiryDateMillis = now - day,
                expiryType = ExpiryType.DLC
            )
        )
    }
}
