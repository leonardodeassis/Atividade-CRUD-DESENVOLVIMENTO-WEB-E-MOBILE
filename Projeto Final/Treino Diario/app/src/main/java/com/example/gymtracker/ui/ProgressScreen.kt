@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.gymtracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gymtracker.data.ProgressPoint

@Composable
fun ProgressScreen(onOpenSession: (Long) -> Unit) {
    val repo = rememberRepository()
    val vm: ProgressViewModel = viewModel(factory = viewModelFactory { initializer { ProgressViewModel(repo) } })
    val exercises by vm.exercises.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val points by vm.points.collectAsStateWithLifecycle()
    val selectedId by vm.selectedId.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Evolução") }) }) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Carga máxima por treino", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(exercises, key = { it.id }) { ex ->
                        FilterChip(selected = ex.id == selectedId, onClick = { vm.select(ex.id) }, label = { Text(ex.name) })
                    }
                }
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    if (selectedId == null) {
                        Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                            Text("Selecione um exercício")
                        }
                    } else {
                        LineChart(points, Modifier.fillMaxWidth().height(220.dp))
                    }
                }
            }
            item { Text("Histórico de treinos", style = MaterialTheme.typography.titleMedium) }
            if (history.isEmpty()) {
                item { Text("Nenhum treino registrado ainda.") }
            }
            items(history, key = { it.sessionId }) { h ->
                Card(onClick = { onOpenSession(h.sessionId) }, modifier = Modifier.fillMaxWidth()) {
                    ListItem(
                        headlineContent = { Text(h.planName) },
                        supportingContent = {
                            Text("${formatDate(h.date)} • ${h.totalSets} ${if (h.totalSets == 1) "série" else "séries"}")
                        },
                        trailingContent = { Text("%.0f kg".format(h.volume)) }
                    )
                }
            }
        }
    }
}

/** Gráfico de linha desenhado direto no Canvas (sem biblioteca externa). */
@Composable
fun LineChart(points: List<ProgressPoint>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val axisColor = MaterialTheme.colorScheme.outline

    if (points.size < 2) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text("Registre ao menos 2 treinos com este exercício.")
        }
        return
    }

    val max = points.maxOf { it.maxWeight }
    val min = points.minOf { it.maxWeight }
    val range = if (max - min > 0) max - min else 1.0

    Column(modifier.padding(12.dp)) {
        Canvas(Modifier.weight(1f).fillMaxWidth()) {
            val pad = 12.dp.toPx()
            val w = size.width - 2 * pad
            val h = size.height - 2 * pad
            val offsets = points.mapIndexed { i, p ->
                val ratio = ((p.maxWeight - min) / range).toFloat()
                Offset(pad + w * i / (points.size - 1), pad + h * (1f - ratio))
            }
            drawLine(axisColor, Offset(pad, pad), Offset(pad, pad + h), strokeWidth = 2f)
            drawLine(axisColor, Offset(pad, pad + h), Offset(pad + w, pad + h), strokeWidth = 2f)

            val path = Path().apply {
                moveTo(offsets.first().x, offsets.first().y)
                offsets.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(path, lineColor, style = Stroke(width = 3.dp.toPx()))
            offsets.forEach { drawCircle(lineColor, 5.dp.toPx(), it) }
        }
        Text(
            "Mín: $min kg • Máx: $max kg • Último: ${points.last().maxWeight} kg",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
