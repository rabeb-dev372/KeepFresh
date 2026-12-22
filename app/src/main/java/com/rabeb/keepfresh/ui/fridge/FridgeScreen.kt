package com.rabeb.keepfresh.ui.fridge

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rabeb.keepfresh.data.local.Product
import com.rabeb.keepfresh.data.local.ProductStatus
import com.rabeb.keepfresh.ui.theme.Danger
import com.rabeb.keepfresh.ui.theme.DangerContainer
import com.rabeb.keepfresh.ui.theme.KeepFreshTheme
import com.rabeb.keepfresh.ui.theme.Success
import com.rabeb.keepfresh.ui.theme.SuccessContainer
import com.rabeb.keepfresh.ui.theme.Warning
import com.rabeb.keepfresh.ui.theme.WarningContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
    var searchOpen by remember { mutableStateOf(uiState.searchQuery.isNotEmpty()) }
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.FRENCH) }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onConsumeError()
        }
    }

    val aSurveiller = uiState.expiringSoonCount + uiState.expiredCount
    val resume = if (aSurveiller == 0) "Tout est frais" else "$aSurveiller à consommer vite"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Ajouter un produit", fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            // En-tête : titre, résumé, loupe
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Mon frigo",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        resume,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    searchOpen = !searchOpen
                    if (!searchOpen) onSearchQueryChanged("")
                }) {
                    Icon(
                        imageVector = if (searchOpen) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = if (searchOpen) "Fermer la recherche" else "Rechercher"
                    )
                }
            }

            if (searchOpen) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChanged,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text("Nom ou code-barres") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Une seule ligne de filtres, avec les compteurs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val chipColors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
                FilterChip(
                    selected = uiState.selectedFilter == FridgeFilter.ALL,
                    onClick = { onFilterSelected(FridgeFilter.ALL) },
                    label = { Text("Tous") },
                    colors = chipColors
                )
                FilterChip(
                    selected = uiState.selectedFilter == FridgeFilter.EXPIRING_SOON,
                    onClick = { onFilterSelected(FridgeFilter.EXPIRING_SOON) },
                    label = { Text("Bientôt · ${uiState.expiringSoonCount}") },
                    colors = chipColors
                )
                FilterChip(
                    selected = uiState.selectedFilter == FridgeFilter.EXPIRED,
                    onClick = { onFilterSelected(FridgeFilter.EXPIRED) },
                    label = { Text("Périmés · ${uiState.expiredCount}") },
                    colors = chipColors
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.items.isEmpty() -> {
                    val frigoVide = uiState.selectedFilter == FridgeFilter.ALL &&
                            uiState.searchQuery.isBlank()
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (frigoVide) "Ajoutez votre premier produit avec le bouton ci-dessous." else "Aucun produit dans cette vue",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (frigoVide) "Ajoutez votre premier produit avec le bouton vert."
                                else "Essayez un autre filtre.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.items, key = { it.product.id }) { item ->
                            ProductCard(
                                item = item,
                                dateFormat = dateFormat,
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
    dateFormat: SimpleDateFormat,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onConsume: () -> Unit,
    onRequestWaste: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val (badgeBg, badgeFg) = when {
        item.isExpired -> DangerContainer to Danger
        item.isExpiringSoon -> WarningContainer to Warning
        else -> SuccessContainer to Success
    }
    val prefixe = if (item.isExpired) "Expiré le " else "Expire le "
    val quantite = if (item.product.quantity > 1) " · ×${item.product.quantity}" else ""
    val dateTexte = prefixe + dateFormat.format(Date(item.product.expiryDateMillis)) + quantite

    val forme = RoundedCornerShape(16.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(forme)
            .clickable { expanded = !expanded },
        shape = forme,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.product.name.take(1).uppercase(),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.product.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = dateTexte,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = item.badgeLabel,
                    color = badgeFg,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Quantité",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    IconButton(onClick = onDecrement) { Text("−", fontSize = 24.sp) }
                    Text(
                        "${item.product.quantity}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onIncrement) { Text("+", fontSize = 24.sp) }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onConsume,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Consommé")
                    }
                    OutlinedButton(
                        onClick = onRequestWaste,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)
                    ) {
                        Text("Jeté")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FridgeScreenPreview() {
    val jour = 86_400_000L
    val maintenant = System.currentTimeMillis()
    KeepFreshTheme {
        FridgeScreen(
            uiState = FridgeUiState(
                expiringSoonCount = 2,
                expiredCount = 1,
                items = listOf(
                    FridgeProductUiItem(
                        product = Product(
                            id = 1L,
                            name = "Fromage râpé",
                            quantity = 1,
                            expiryDateMillis = maintenant - 3 * jour
                        ),
                        daysRemaining = -3L,
                        badgeLabel = "Périmé",
                        isExpiringSoon = false,
                        isExpired = true
                    ),
                    FridgeProductUiItem(
                        product = Product(
                            id = 2L,
                            name = "Lait demi-écrémé",
                            quantity = 1,
                            expiryDateMillis = maintenant + jour
                        ),
                        daysRemaining = 1L,
                        badgeLabel = "Demain",
                        isExpiringSoon = true,
                        isExpired = false
                    ),
                    FridgeProductUiItem(
                        product = Product(
                            id = 3L,
                            name = "Yaourts nature",
                            quantity = 4,
                            expiryDateMillis = maintenant + 3 * jour
                        ),
                        daysRemaining = 3L,
                        badgeLabel = "Dans 3 j",
                        isExpiringSoon = false,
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