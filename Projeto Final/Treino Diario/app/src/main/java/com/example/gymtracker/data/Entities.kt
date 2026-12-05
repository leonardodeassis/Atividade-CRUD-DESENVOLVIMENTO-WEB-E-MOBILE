package com.example.gymtracker.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

val MUSCLE_GROUPS = listOf("Peito", "Costas", "Pernas", "Ombros", "Bíceps", "Tríceps", "Abdômen", "Cardio")

@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val muscleGroup: String
)

@Entity(tableName = "workout_plans")
data class WorkoutPlan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

/** Relaciona uma ficha de treino a um exercício (N:N) com meta de séries/repetições. */
@Entity(
    tableName = "plan_exercises",
    foreignKeys = [
        ForeignKey(WorkoutPlan::class, ["id"], ["planId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(Exercise::class, ["id"], ["exerciseId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("planId"), Index("exerciseId")]
)
data class PlanExercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val exerciseId: Long,
    val targetSets: Int,
    val targetReps: Int
)

/** Um treino realizado em determinada data. */
@Entity(
    tableName = "sessions",
    foreignKeys = [ForeignKey(WorkoutPlan::class, ["id"], ["planId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("planId")]
)
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val date: Long
)

/** Cada série registrada (carga x repetições) dentro de um treino. */
@Entity(
    tableName = "set_logs",
    foreignKeys = [
        ForeignKey(WorkoutSession::class, ["id"], ["sessionId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(Exercise::class, ["id"], ["exerciseId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
data class SetLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Long,
    val setNumber: Int,
    val weight: Double,
    val reps: Int
)

// ---- Resultados de queries (não são tabelas) ----
data class PlanExerciseDetail(
    val planExerciseId: Long,
    val exerciseId: Long,
    val name: String,
    val muscleGroup: String,
    val targetSets: Int,
    val targetReps: Int
)

data class ProgressPoint(val date: Long, val maxWeight: Double)

data class SessionSummary(
    val sessionId: Long,
    val planName: String,
    val date: Long,
    val totalSets: Int,
    val volume: Double
)

/** Uma série registrada, já com o nome do exercício (usado na tela de detalhes do treino). */
data class SetDetail(
    val setId: Long,
    val exerciseId: Long,
    val exerciseName: String,
    val setNumber: Int,
    val weight: Double,
    val reps: Int
)
