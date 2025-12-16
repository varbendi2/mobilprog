package com.example.productregistry.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.productregistry.App
import com.example.productregistry.data.Product
import com.example.productregistry.data.ProductRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductListViewModel : ViewModel() {
    private val repo = ProductRepository.from(App.instance)

    val itemsFlow = repo.getAll()
        .map { list -> list.sortedBy { it.name.lowercase() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    suspend fun delete(id: Long) = repo.deleteById(id)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    onAddNew: () -> Unit,
    onEdit: (Long) -> Unit,
    vm: ProductListViewModel = viewModel()
) {
    val items by vm.itemsFlow.collectAsState()
    var toDelete by remember { mutableStateOf<Product?>(null) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Lista, 1 = Összegzés

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Bevásárlólista") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                LargeFloatingActionButton(onClick = onAddNew) {
                    Icon(Icons.Filled.Add, contentDescription = "Új tétel")
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "Lista") },
                    label = { Text("Lista") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.MoreVert, contentDescription = "Összegzés") },
                    label = { Text("Összegzés") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            when (selectedTab) {
                0 -> {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        AnimatedVisibility(
                            visible = items.isNotEmpty(),
                            enter = fadeIn(animationSpec = tween(400)) + expandVertically(),
                            exit = fadeOut(animationSpec = tween(300)) + shrinkVertically()
                        ) {
                            SummaryRow(items = items)
                        }

                        AnimatedVisibility(
                            visible = items.isEmpty(),
                            enter = fadeIn(animationSpec = tween(400)) + expandVertically(),
                            exit = fadeOut(animationSpec = tween(300)) + shrinkVertically()
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Még nincs egyetlen tétel sem a bevásárlólistán.\nKezdd a + gombbal! 🛒",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (items.isNotEmpty()) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(items, key = { it.id }) { p ->
                                    ProductCard(
                                        p = p,
                                        onClick = { onEdit(p.id) },
                                        onEdit = { onEdit(p.id) },
                                        onDelete = { toDelete = p }
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    StatsScreen(items = items)
                }
            }

            if (toDelete != null) {
                AlertDialog(
                    onDismissRequest = { toDelete = null },
                    title = { Text("Törlés megerősítése") },
                    text = {
                        Text("Biztosan törlöd a(z) \"${toDelete?.name}\" tételt?")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val id = toDelete?.id ?: return@TextButton
                                toDelete = null
                                scope.launch {
                                    try {
                                        vm.delete(id)
                                        snackbarHostState.showSnackbar("Törölve.")
                                    } catch (e: Exception) {
                                        snackbarHostState.showSnackbar("Hiba történt: \"${e.message}\"")
                                    }
                                }
                            }
                        ) {
                            Text("Igen")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { toDelete = null }) {
                            Text("Mégse")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(items: List<Product>) {
    if (items.isEmpty()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "Összes tétel",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "${items.size} db",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        val totalValue = items.sumOf { (it.price * it.quantity).toLong() }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "Várható költség",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "${totalValue} Ft",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun StatsScreen(items: List<Product>) {
    val totalItems = items.size
    val boughtItems = items.filter { it.quantity > 0 }
    val missingItems = items.filter { it.quantity == 0 }
    val totalCost = items.sumOf { (it.price * it.quantity).toLong() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Összegzés",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // Rövid összefoglaló
        AssistChip(
            onClick = {},
            label = { Text("Összes tétel: ${totalItems} db") }
        )

        AssistChip(
            onClick = {},
            label = { Text("Megvan: ${boughtItems.size} db") }
        )

        AssistChip(
            onClick = {},
            label = { Text("Hiányzik: ${missingItems.size} db") }
        )

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Várható teljes költség",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "${totalCost} Ft",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // ÖSSZES TÉTEL LISTÁZVA
        if (items.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Összes tétel:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                items.forEach { product ->
                    Text(
                        "• ${product.name} (${product.quantity} db, ${product.price} Ft/db)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // MEGVAN LISTA
        if (boughtItems.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    "Megvan:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                boughtItems.forEach { product ->
                    Text(
                        "• ${product.name} (${product.quantity} db)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // HIÁNYZIK LISTA
        if (missingItems.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    "Hiányzik:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error
                )
                missingItems.forEach { product ->
                    Text(
                        "• ${product.name}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductCard(
    p: Product,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // monogramos kör avatar
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                val initial = p.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onClick),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    p.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Ár: ${p.price} Ft • Mennyiség: ${p.quantity} db",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val total = (p.price * p.quantity).toLong()
                Text(
                    "Összérték: ${total} Ft",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )

                val (statusText, statusColor) = when {
                    p.quantity == 0 -> "Hiányzik ❌" to MaterialTheme.colorScheme.error
                    p.quantity in 1..5 -> "Kevés van ⚠️" to MaterialTheme.colorScheme.tertiary
                    else -> "Megvan ✅" to MaterialTheme.colorScheme.primary
                }

                AssistChip(
                    onClick = { },
                    label = { Text(statusText) },
                    colors = AssistChipDefaults.assistChipColors(
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        containerColor = statusColor.copy(alpha = 0.15f)
                    )
                )
            }

            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Menü")
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Módosítás ✏️") },
                        onClick = {
                            menuOpen = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Törlés 🗑️") },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
