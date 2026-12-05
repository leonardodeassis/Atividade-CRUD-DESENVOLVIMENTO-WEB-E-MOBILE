@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.gymtracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

/** Detalhes de um treino do histórico: exercícios feitos, séries e carga de cada série. */
@Composable
fun SessionDetailScreen(sessionId: Long, onBack: () -> Unit) {
    val repo = rememberRepository()
    val vm: SessionDetailViewModel = viewModel(
        key = "detail_$sessionId",
        factory = viewModelFactory { initializer { SessionDetailViewModel(repo, sessionId) } }
    )
    val summary by vm.summary.collectAsStateWithLifecycle()
    val sets by vm.sets.collectAsStateWithLifecycle()

    // Agrupa as séries por exercício mantendo a ordem em que foram feitas
    val grouped = sets.groupBy { it.exerciseId }.values.toList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(summary?.planName ?: "Treino") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            summary?.let { s ->
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(formatDate(s.date), style = MaterialTheme.typography.titleMedium)
                            Text("${grouped.size} ${if (grouped.size == 1) "exercício" else "exercícios"} • " +
                                "${s.totalSets} ${if (s.totalSets == 1) "série" else "séries"}")
                            Text("Volume total: %.0f kg".format(s.volume), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            items(grouped, key = { it.first().exerciseId }) { exerciseSets ->
                val volume = exerciseSets.sumOf { it.weight * it.reps }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(exerciseSets.first().exerciseName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${exerciseSets.size} ${if (exerciseSets.size == 1) "série" else "séries"} • volume %.0f kg".format(volume),
                            style = MaterialTheme.typography.bodySmall
                        )
                        HorizontalDivider()
                        exerciseSets.forEach { set ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Série ${set.setNumber}")
                                Text("${set.weight} kg x ${set.reps} reps")
                            }
                        }
                    }
                }
            }
        }
    }
}
