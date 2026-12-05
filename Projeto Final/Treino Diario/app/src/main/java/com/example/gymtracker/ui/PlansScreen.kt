@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.gymtracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

@Composable
fun PlansScreen(onOpenPlan: (Long) -> Unit) {
    val repo = rememberRepository()
    val vm: PlansViewModel = viewModel(factory = viewModelFactory { initializer { PlansViewModel(repo) } })
    val plans by vm.plans.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Minhas fichas") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) { Icon(Icons.Default.Add, "Nova ficha") }
        }
    ) { padding ->
        if (plans.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nenhuma ficha ainda.\nToque em + para criar (ex.: Treino A - Peito).")
            }
        } else {
            LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(plans, key = { it.id }) { plan ->
                    Card(onClick = { onOpenPlan(plan.id) }, modifier = Modifier.fillMaxWidth()) {
                        ListItem(
                            headlineContent = { Text(plan.name, style = MaterialTheme.typography.titleMedium) },
                            trailingContent = {
                                IconButton(onClick = { vm.delete(plan) }) { Icon(Icons.Default.Delete, "Excluir") }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        NameDialog(
            title = "Nova ficha",
            label = "Nome (ex.: Treino A)",
            onDismiss = { showDialog = false },
            onConfirm = { vm.add(it); showDialog = false }
        )
    }
}
