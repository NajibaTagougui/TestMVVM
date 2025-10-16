package com.example.testmvvm.ui

// ui/PersistenceComparisonScreen.kt

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.testmvvm.viewmodel.PersistenceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersistenceComparisonScreen() {
    val viewModel: PersistenceViewModel = viewModel()

    // === DONNÉES QUI PERSISTENT (ViewModel) ===
    val persistentCounter by viewModel.persistentCounter.collectAsState()
    val persistentMessage by viewModel.persistentMessage.collectAsState()
    val persistentItems by viewModel.persistentItems.collectAsState()

    // === DONNÉES QUI NE PERSISTENT PAS (État local) ===
    var localCounter by remember { mutableStateOf(0) }
    var localMessage by remember { mutableStateOf("") }
    var localItems by remember { mutableStateOf(emptyList<String>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // === EN-TÊTE ===
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🧪 Test Persistance Rotation",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Tournez l'écran pour voir la différence!",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        // === COMPARAISON CÔTE À CÔTE ===
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // === COLONNE GAUCHE : PERSISTANT (ViewModel) ===
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                PersistentSection(
                    counter = persistentCounter,
                    message = persistentMessage,
                    items = persistentItems,
                    onIncrementCounter = { viewModel.incrementPersistentCounter() },
                    onUpdateMessage = { viewModel.updatePersistentMessage(it) },
                    onAddItem = { viewModel.addPersistentItem() },
                    onClearData = { viewModel.clearPersistentData() }
                )
            }

            // === COLONNE DROITE : NON PERSISTANT (État local) ===
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            ) {
                NonPersistentSection(
                    counter = localCounter,
                    message = localMessage,
                    items = localItems,
                    onIncrementCounter = { localCounter++ },
                    onUpdateMessage = { localMessage = it },
                    onAddItem = {
                        val newItem = "Item local ${localItems.size + 1}"
                        localItems = localItems + newItem
                    },
                    onClearData = {
                        localCounter = 0
                        localMessage = ""
                        localItems = emptyList()
                    }
                )
            }
        }

        // === INSTRUCTIONS DETAILLÉES ===
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Instructions de Test",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                InstructionStep(
                    step = "1",
                    text = "Remplissez les deux colonnes avec des données"
                )
                InstructionStep(
                    step = "2",
                    text = "Tournez l'écran (Ctrl+F11 sur émulateur)"
                )
                InstructionStep(
                    step = "3",
                    text = "Observez : Gauche → données intactes, Droite → données perdues!"
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Indicateur visuel
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Attention",
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "La colonne de droite sera réinitialisée après rotation",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun PersistentSection(
    counter: Int,
    message: String,
    items: List<String>,
    onIncrementCounter: () -> Unit,
    onUpdateMessage: (String) -> Unit,
    onAddItem: () -> Unit,
    onClearData: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            SectionHeader(
                title = "✅ ViewModel",
                subtitle = "Survit à la rotation",
                color = MaterialTheme.colorScheme.primary
            )

            CounterSection(
                value = counter,
                onIncrement = onIncrementCounter,
                label = "Compteur persistant"
            )

            MessageSection(
                value = message,
                onValueChange = onUpdateMessage,
                label = "Message persistant"
            )

            ItemsSection(
                items = items,
                onAddItem = onAddItem,
                label = "Éléments persistants"
            )

            ClearButton(
                onClick = onClearData,
                label = "Effacer données persistantes"
            )
        }
    }
}

@Composable
fun NonPersistentSection(
    counter: Int,
    message: String,
    items: List<String>,
    onIncrementCounter: () -> Unit,
    onUpdateMessage: (String) -> Unit,
    onAddItem: () -> Unit,
    onClearData: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            SectionHeader(
                title = "❌ État Local",
                subtitle = "Perdu à la rotation",
                color = MaterialTheme.colorScheme.error
            )

            CounterSection(
                value = counter,
                onIncrement = onIncrementCounter,
                label = "Compteur local"
            )

            MessageSection(
                value = message,
                onValueChange = onUpdateMessage,
                label = "Message local"
            )

            ItemsSection(
                items = items,
                onAddItem = onAddItem,
                label = "Éléments locaux"
            )

            ClearButton(
                onClick = onClearData,
                label = "Effacer données locales"
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String,
    color: Color
) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = color
        )
    }
}

@Composable
fun CounterSection(
    value: Int,
    onIncrement: () -> Unit,
    label: String
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = "$label: $value",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Button(
            onClick = onIncrement,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+1")
        }
    }
}

@Composable
fun MessageSection(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text("Tapez quelque chose...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}

@Composable
fun ItemsSection(
    items: List<String>,
    onAddItem: () -> Unit,
    label: String
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = "$label (${items.size})",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Button(
            onClick = onAddItem,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ajouter Élément")
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (items.isEmpty()) {
            Text(
                text = "Aucun élément",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier.heightIn(max = 120.dp)
            ) {
                items(items) { item ->
                    Text(
                        text = "• $item",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ClearButton(
    onClick: () -> Unit,
    label: String
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Text(label)
    }
}

@Composable
fun InstructionStep(step: String, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Text(
            text = "$step.",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(24.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PersistenceComparisonScreenPreview() {
    MaterialTheme {
        PersistenceComparisonScreen()
    }
}