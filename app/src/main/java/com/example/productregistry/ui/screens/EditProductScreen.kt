package com.example.productregistry.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.productregistry.App
import com.example.productregistry.data.ProductRepository
import kotlinx.coroutines.launch

class EditProductViewModel : ViewModel() {
    private val repo = ProductRepository.from(App.instance)
    suspend fun load(id: Long) = repo.getById(id)
    suspend fun save(id: Long, name: String, price: String, qty: String) =
        repo.updateIfValid(id, name, price, qty)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProductScreen(
    id: Long,
    onDone: () -> Unit,
    vm: EditProductViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loaded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(id) {
        val p = vm.load(id)
        if (p != null) {
            name = p.name
            price = p.price.toString()
            qty = p.quantity.toString()
            loaded = true
        } else {
            error = "A termék nem található."
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Termék szerkesztése ✏️") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null)
                Text("Módosítsd a termék adatait", style = MaterialTheme.typography.titleMedium)
            }

            if (!loaded && error == null) {
                Text("Betöltés...", style = MaterialTheme.typography.bodyMedium)
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Név") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Ár (Ft)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = qty,
                onValueChange = { qty = it },
                label = { Text("Mennyiség (db)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (error != null) {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = {
                    scope.launch {
                        error = null
                        val res = vm.save(id, name, price, qty)
                        res.onSuccess { onDone() }
                            .onFailure { error = it.message }
                    }
                }) {
                    Text("Mentés 💾")
                }
                OutlinedButton(onClick = onDone) {
                    Text("Mégse")
                }
            }
        }
    }
}
