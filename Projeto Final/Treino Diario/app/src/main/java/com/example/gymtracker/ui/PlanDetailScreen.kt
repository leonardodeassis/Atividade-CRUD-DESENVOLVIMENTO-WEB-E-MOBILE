@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.gymtracker.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gymtracker.data.Exercise

@Composable
fun PlanDetailScreen(planId: Long, onBack: () -> Unit, onStart: () -> Unit) {
    val repo = rememberRepository()
    val vm: PlanDetailViewModel = viewModel(
        key = "plan_$planId",
        factory = viewModelFactory { initializer { PlanDetailViewModel(repo, planId) } }
    )
    val plan by vm.plan.collectAsStateWithLifecycle()
    val items by vm.items.collectAsStateWithLifecycle()
    val allExercises by vm.allExercises.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(plan?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (items.isEmpty()) {
                    item { Text("Adicione exercícios a esta ficha.") }
                }
                items(items, key = { it.planExerciseId }) { pe ->
                    Card(Modifier.fillMaxWidth()) {
                        ListItem(
                            headlineContent = { Text(pe.name) },
                            supportingContent = { Text("${pe.muscleGroup} • ${pe.targetSets} séries x ${pe.targetReps} reps") },
                            trailingContent = {
                                IconButton(onClick = { vm.remove(pe.planExerciseId) }) { Icon(Icons.Default.Close, "Remover") }
                            }
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showDialog = true }, modifier = Modifier.weight(1f)) { Text("Adicionar exercício") }
                Button(onClick = onStart, enabled = items.isNotEmpty(), modifier = Modifier.weight(1f)) { Text("Iniciar treino") }
            }
        }
    }

    if (showDialog) {
        AddToPlanDialog(
            exercises = allExercises,
            onDismiss = { showDialog = false },
            onConfirm = { id, sets, reps -> vm.add(id, sets, reps); showDialog = false }
        )
    }
}

@Composable
private fun AddToPlanDialog(exercises: List<Exercise>, onDismiss: () -> Unit, onConfirm: (Long, Int, Int) -> Unit) {
    var selected by remember { mutableStateOf<Long?>(null) }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("12") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar à ficha") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyColumn(Modifier.heightIn(max = 220.dp)) {
                    items(exercises, key = { it.id }) { ex ->
                        Row(
                            Modifier.fillMaxWidth().clickable { selected = ex.id },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selected == ex.id, onClick = { selected = ex.id })
                            Text("${ex.name} (${ex.muscleGroup})")
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(sets, { sets = it }, label = { Text("Séries") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(reps, { reps = it }, label = { Text("Reps") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val s = sets.toIntOrNull(); val r = reps.toIntOrNull(); val id = selected
                if (id != null && s != null && r != null && s > 0 && r > 0) onConfirm(id, s, r)
            }) { Text("Adicionar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
