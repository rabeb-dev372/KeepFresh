package com.rabeb.keepfresh.ui.fridge

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rabeb.keepfresh.data.local.Product
import com.rabeb.keepfresh.data.local.ProductStatus
import com.rabeb.keepfresh.ui.theme.KeepFreshTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridgeScreen(
    uiState: FridgeUiState,
    onFilterSelected: (FridgeFilter) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onQuantityDelta: (Long, Int) -> Unit,
    onMarkStatus: (Long, ProductStatus) -> Unit,
    onConsumeError: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var pendingWasteProduct by remember { mutableStateOf<Product?>(null) }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onConsumeError()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Mon frigo") }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Ajouter un produit")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Résumé rapide des alertes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { onFilterSelected(FridgeFilter.EXPIRING_SOON) },
                    label = { Text("Bientôt : ${uiState.expiringSoonCount}") }
                )
                AssistChip(
                    onClick = { onFilterSelected(FridgeFilter.EXPIRED) },
                    label = { Text("Périmés : ${uiState.expiredCount}") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Barre de recherche
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Rechercher un produit ou code-barres") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Filtres d'onglets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedFilter == FridgeFilter.ALL,
                    onClick = { onFilterSelected(FridgeFilter.ALL) },
                    label = { Text("Tous") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == FridgeFilter.EXPIRING_SOON,
                    onClick = { onFilterSelected(FridgeFilter.EXPIRING_SOON) },
                    label = { Text("Bientôt") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == FridgeFilter.EXPIRED,
                    onClick = { onFilterSelected(FridgeFilter.EXPIRED) },
                    label = { Text("Périmés") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.items.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Aucun produit dans cette vue.")
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.items, key = { it.product.id }) { item ->
                            ProductCard(
                                item = item,
                                onDecrement = { onQuantityDelta(item.product.id, -1) },
                                onIncrement = { onQuantityDelta(item.product.id, 1) },
                                onConsume = {
                                    onMarkStatus(item.product.id, ProductStatus.CONSUMED)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("${item.product.name} marqué consommé")
                                    }
                                },
                                onRequestWaste = { pendingWasteProduct = item.product }
                            )
                        }
                    }
                }
            }
        }
    }

    val productToWaste = pendingWasteProduct
    if (productToWaste != null) {
        AlertDialog(
            onDismissRequest = { pendingWasteProduct = null },
            title = { Text("Marquer comme jeté ?") },
            text = { Text("Confirmer le gaspillage de \"${productToWaste.name}\" ?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onMarkStatus(productToWaste.id, ProductStatus.WASTED)
                        pendingWasteProduct = null
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("${productToWaste.name} ajouté aux pertes")
                        }
                    }
                ) {
                    Text("Confirmer")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingWasteProduct = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun ProductCard(
    item: FridgeProductUiItem,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onConsume: () -> Unit,
    onRequestWaste: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = item.badgeLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDecrement) { Text("-") }
                    Text("Qté : ${item.product.quantity}", fontSize = MaterialTheme.typography.bodyMedium.fontSize)
                    TextButton(onClick = onIncrement) { Text("+") }
                }

                Row {
                    IconButton(onClick = onConsume) {
                        Icon(Icons.Default.Check, contentDescription = "Consommé")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onRequestWaste) {
                        Icon(Icons.Default.Delete, contentDescription = "Jeté")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FridgeScreenPreview() {
    KeepFreshTheme {
        FridgeScreen(
            uiState = FridgeUiState(
                expiringSoonCount = 2,
                expiredCount = 1,
                items = listOf(
                    FridgeProductUiItem(
                        product = Product(
                            id = 1L,
                            name = "Lait demi-écrémé",
                            quantity = 1,
                            expiryDateMillis = 0L
                        ),
                        daysRemaining = 1L,
                        badgeLabel = "Demain",
                        isExpiringSoon = true,
                        isExpired = false
                    )
                )
            ),
            onFilterSelected = {},
            onSearchQueryChanged = {},
            onQuantityDelta = { _, _ -> },
            onMarkStatus = { _, _ -> },
            onConsumeError = {},
            onAddClick = {}
        )
    }
}
