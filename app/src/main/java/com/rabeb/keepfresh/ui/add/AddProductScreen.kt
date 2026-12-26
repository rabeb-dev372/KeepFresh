package com.rabeb.keepfresh.ui.add

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rabeb.keepfresh.ui.theme.KeepFreshTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.rabeb.keepfresh.data.local.ExpiryType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    onSave: (name: String, quantity: Int, expiryDateMillis: Long, expiryType: ExpiryType) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf(1) }
    var expiryMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var triedToSave by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("d MMMM yyyy", Locale.FRENCH) }

    var selectedExpiryType by rememberSaveable { mutableStateOf(ExpiryType.DLC) }

    val nameError = triedToSave && name.isBlank()
    val dateError = triedToSave && expiryMillis == null

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = {
                        triedToSave = true
                        val selectedDate = expiryMillis
                        if (name.isNotBlank() && selectedDate != null) {
                            onSave(name.trim(), quantity, selectedDate,selectedExpiryType)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Enregistrer dans mon frigo", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // En-tête
            Row(
                modifier = Modifier.padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Ajouter un produit",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // Nom
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nom du produit") },
                singleLine = true,
                isError = nameError,
                supportingText = { if (nameError) Text("Entrez le nom du produit") }
            )

            // Date de péremption
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Date de péremption",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (dateError) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = expiryMillis?.let { dateFormat.format(Date(it)) }
                                ?: "Choisir une date",
                            fontSize = 16.sp
                        )
                    }
                }
                if (dateError) {
                    Text(
                        "Choisissez la date de péremption",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                // Raccourcis
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Demain" to 1, "3 jours" to 3, "1 semaine" to 7, "1 mois" to 30)
                        .forEach { (label, jours) ->
                            AssistChip(
                                onClick = { expiryMillis = localMidnightPlusDays(jours) },
                                label = { Text(label) }
                            )
                        }
                }
            }

            // Quantité
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Quantité",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(
                    onClick = { if (quantity > 1) quantity -= 1 },
                    enabled = quantity > 1
                ) { Text("−", fontSize = 24.sp) }
                Text(
                    "$quantity",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { quantity += 1 }) { Text("+", fontSize = 24.sp) }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = expiryMillis?.let { it + TimeZone.getDefault().getOffset(it) }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        expiryMillis = utcMidnightToLocalMidnight(it)
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Annuler") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

// Le calendrier renvoie minuit UTC : on le convertit en minuit local,
// pour que la date affichée soit la bonne quel que soit le fuseau.
private fun utcMidnightToLocalMidnight(utcMillis: Long): Long =
    utcMillis - TimeZone.getDefault().getOffset(utcMillis)

private fun localMidnightPlusDays(days: Int): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    cal.add(Calendar.DAY_OF_YEAR, days)
    return cal.timeInMillis
}

@Preview(showBackground = true)
@Composable
private fun AddProductScreenPreview() {
    KeepFreshTheme {
        AddProductScreen(
            onSave = { _, _, _, _ -> },
            onBack = {}
        )
    }
}

