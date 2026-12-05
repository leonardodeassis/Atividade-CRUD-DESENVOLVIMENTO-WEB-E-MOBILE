@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.gymtracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import com.example.gymtracker.data.PlanExerciseDetail
import com.example.gymtracker.data.SetLog
import kotlinx.coroutines.delay

@Composable
fun SessionScreen(planId: Long, onFinish: () -> Unit) {
    val repo = rememberRepository()
    val vm: SessionViewModel = viewModel(
        key = "session_$planId",
        factory = viewModelFactory { initializer { SessionViewModel(repo, planId) } }
    )
    val exercises by vm.exercises.collectAsStateWithLifecycle()
    val sets by vm.sets.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Treino em andamento") },
                actions = { TextButton(onClick = onFinish) { Text("Finalizar") } }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { RestTimer() }
            items(exercises, key = { it.planExerciseId }) { ex ->
                ExerciseLogCard(
                    ex = ex,
                    sets = sets.filter { it.exerciseId == ex.exerciseId },
                    onAdd = { w, r -> vm.addSet(ex.exerciseId, w, r) },
                    onRemove = vm::removeSet
                )
            }
        }
    }
}

/** Cronômetro de descanso: reinicia a contagem sempre que 'tick' muda. */
@Composable
private fun RestTimer() {
    var tick by remember { mutableIntStateOf(0) }
    var duration by remember { mutableIntStateOf(60) }
    var remaining by remember { mutableIntStateOf(0) }

    LaunchedEffect(tick) {
        if (tick > 0) {
            remaining = duration
            while (remaining > 0) {
                delay(1000)
                remaining--
            }
        }
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Descanso", style = MaterialTheme.typography.titleMedium)
            Text(
                if (remaining > 0) "%02d:%02d".format(remaining / 60, remaining % 60) else "Pronto!",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 60, 90).forEach { s ->
                    FilledTonalButton(onClick = { duration = s; tick++ }) { Text("${s}s") }
                }
            }
        }
    }
}

@Composable
private fun ExerciseLogCard(
    ex: PlanExerciseDetail,
    sets: List<SetLog>,
    onAdd: (Double, Int) -> Unit,
    onRemove: (SetLog) -> Unit
) {
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf(ex.targetReps.toString()) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(ex.name, style = MaterialTheme.typography.titleMedium)
            Text(
                "Meta: ${ex.targetSets} x ${ex.targetReps} • feitas: ${sets.size}/${ex.targetSets}",
                style = MaterialTheme.typography.bodySmall
            )
            sets.forEach { s ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Série ${s.setNumber}: ${s.weight} kg x ${s.reps}", Modifier.weight(1f))
                    IconButton(onClick = { onRemove(s) }) { Icon(Icons.Default.Close, "Remover série") }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    weight, { weight = it }, label = { Text("Carga (kg)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    reps, { reps = it }, label = { Text("Reps") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = {
                    val w = weight.replace(',', '.').toDoubleOrNull()
                    val r = reps.toIntOrNull()
                    if (w != null && r != null && r > 0) onAdd(w, r)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Registrar série") }
        }
    }
}
