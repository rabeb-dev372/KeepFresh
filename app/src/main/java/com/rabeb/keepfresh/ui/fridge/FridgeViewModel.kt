package com.rabeb.keepfresh.ui.fridge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rabeb.keepfresh.data.local.ExpiryType
import com.rabeb.keepfresh.data.local.Product
import com.rabeb.keepfresh.data.local.ProductStatus
import com.rabeb.keepfresh.data.repository.FridgeRepository
import com.rabeb.keepfresh.util.DateUtils
import java.util.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FridgeViewModel(
    private val repository: FridgeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FridgeUiState(isLoading = true))
    val uiState: StateFlow<FridgeUiState> = _uiState.asStateFlow()

    private var latestProducts: List<Product> = emptyList()

    init {
        viewModelScope.launch {
            repository.seedIfEmpty(seedProducts())
            repository.observeProducts().collectLatest { products ->
                latestProducts = products
                refreshUiState()
            }
        }
    }

    fun addProduct(
        name: String,
        quantity: Int,
        expiryDateMillis: Long,
        expiryType: ExpiryType = ExpiryType.DLC,
        barcode: String? = null
    ): Boolean {
        val cleanedName = name.trim()
        if (cleanedName.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Veuillez saisir un nom de produit.") }
            return false
        }
        val safeQuantity = quantity.coerceAtLeast(1)
        val cleanedBarcode = barcode?.trim()?.takeIf { it.isNotEmpty() }

        val newProduct = Product(
            barcode = cleanedBarcode,
            name = cleanedName,
            quantity = safeQuantity,
            expiryDateMillis = expiryDateMillis,
            expiryType = expiryType,
            status = ProductStatus.ACTIVE
        )

        viewModelScope.launch {
            repository.addProduct(newProduct)
        }
        return true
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
        val current = latestProducts.firstOrNull { it.id == productId } ?: return
        val newQty = current.quantity + delta
        viewModelScope.launch {
            if (newQty <= 0) {
                repository.updateStatus(productId, ProductStatus.CONSUMED)
            } else {
                repository.updateQuantity(productId, newQty)
            }
        }
    }

    fun markProductStatus(productId: Long, newStatus: ProductStatus) {
        viewModelScope.launch {
            repository.updateStatus(productId, newStatus)
        }
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun refreshUiState() {
        val currentState = _uiState.value
        val sourceProducts = latestProducts
        val nowMillis = System.currentTimeMillis()
        val offsetMillis = TimeZone.getDefault().getOffset(nowMillis).toLong()

        viewModelScope.launch {
            val computed = withContext(Dispatchers.Default) {
                val activeProducts = sourceProducts.filter { it.status == ProductStatus.ACTIVE }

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
                }.sortedBy { it.daysRemaining }

                val expiringCount = allUiItems.count { it.isExpiringSoon }
                val expiredCount = allUiItems.count { it.isExpired }

                val byFilter = when (currentState.selectedFilter) {
                    FridgeFilter.ALL -> allUiItems
                    FridgeFilter.EXPIRING_SOON -> allUiItems.filter { it.isExpiringSoon }
                    FridgeFilter.EXPIRED -> allUiItems.filter { it.isExpired }
                }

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
                barcode = "3017620422003",
                name = "Lait demi-écrémé",
                quantity = 1,
                expiryDateMillis = now + day,
                expiryType = ExpiryType.DLC
            ),
            Product(
                barcode = null,
                name = "Yaourts nature",
                quantity = 4,
                expiryDateMillis = now + (3 * day),
                expiryType = ExpiryType.DLC
            ),
            Product(
                barcode = "5449000000996",
                name = "Fromage râpé",
                quantity = 1,
                expiryDateMillis = now - day,
                expiryType = ExpiryType.DLC
            )
        )
    }

    companion object {
        fun factory(repository: FridgeRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FridgeViewModel(repository) as T
                }
            }
    }
}
