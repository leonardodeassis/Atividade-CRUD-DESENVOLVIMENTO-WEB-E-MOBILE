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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

@Composable
fun ExercisesScreen() {
    val repo = rememberRepository()
    val vm: ExercisesViewModel = viewModel(factory = viewModelFactory { initializer { ExercisesViewModel(repo) } })
    val exercises by vm.exercises.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Exercícios") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) { Icon(Icons.Default.Add, "Adicionar") }
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(exercises, key = { it.id }) { ex ->
                Card(Modifier.fillMaxWidth()) {
                    ListItem(
                        headlineContent = { Text(ex.name) },
                        supportingContent = { Text(ex.muscleGroup) },
                        trailingContent = {
                            IconButton(onClick = { vm.delete(ex) }) { Icon(Icons.Default.Delete, "Excluir") }
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        AddExerciseDialog(
            onDismiss = { showDialog = false },
            onConfirm = { name, group -> vm.add(name, group); showDialog = false }
        )
    }
}
