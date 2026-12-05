package com.example.gymtracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY muscleGroup, name")
    fun observeAll(): Flow<List<Exercise>>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int

    @Insert
    suspend fun insert(exercise: Exercise): Long

    @Insert
    suspend fun insertAll(exercises: List<Exercise>)

    @Delete
    suspend fun delete(exercise: Exercise)
}

@Dao
interface PlanDao {
    @Query("SELECT * FROM workout_plans ORDER BY name")
    fun observePlans(): Flow<List<WorkoutPlan>>

    @Query("SELECT * FROM workout_plans WHERE id = :id")
    fun observePlan(id: Long): Flow<WorkoutPlan?>

    @Insert
    suspend fun insertPlan(plan: WorkoutPlan): Long

    @Delete
    suspend fun deletePlan(plan: WorkoutPlan)

    @Insert
    suspend fun insertPlanExercise(planExercise: PlanExercise)

    @Query("DELETE FROM plan_exercises WHERE id = :id")
    suspend fun deletePlanExercise(id: Long)

    @Query(
        """SELECT pe.id AS planExerciseId, e.id AS exerciseId, e.name AS name,
                  e.muscleGroup AS muscleGroup, pe.targetSets AS targetSets, pe.targetReps AS targetReps
           FROM plan_exercises pe INNER JOIN exercises e ON e.id = pe.exerciseId
           WHERE pe.planId = :planId ORDER BY pe.id"""
    )
    fun observePlanExercises(planId: Long): Flow<List<PlanExerciseDetail>>
}

@Dao
interface SessionDao {
    @Insert
    suspend fun insertSession(session: WorkoutSession): Long

    @Insert
    suspend fun insertSet(set: SetLog)

    @Delete
    suspend fun deleteSet(set: SetLog)

    @Query("SELECT * FROM set_logs WHERE sessionId = :sessionId ORDER BY id")
    fun observeSets(sessionId: Long): Flow<List<SetLog>>

    /** Histórico: só aparecem treinos que tiveram ao menos uma série (INNER JOIN). */
    @Query(
        """SELECT s.id AS sessionId, p.name AS planName, s.date AS date,
                  COUNT(l.id) AS totalSets, COALESCE(SUM(l.weight * l.reps), 0) AS volume
           FROM sessions s
           INNER JOIN workout_plans p ON p.id = s.planId
           INNER JOIN set_logs l ON l.sessionId = s.id
           GROUP BY s.id ORDER BY s.date DESC"""
    )
    fun observeHistory(): Flow<List<SessionSummary>>

    @Query(
        """SELECT s.id AS sessionId, p.name AS planName, s.date AS date,
                  COUNT(l.id) AS totalSets, COALESCE(SUM(l.weight * l.reps), 0) AS volume
           FROM sessions s
           INNER JOIN workout_plans p ON p.id = s.planId
           INNER JOIN set_logs l ON l.sessionId = s.id
           WHERE s.id = :sessionId GROUP BY s.id"""
    )
    fun observeSummary(sessionId: Long): Flow<SessionSummary?>

    @Query(
        """SELECT l.id AS setId, l.exerciseId AS exerciseId, e.name AS exerciseName,
                  l.setNumber AS setNumber, l.weight AS weight, l.reps AS reps
           FROM set_logs l INNER JOIN exercises e ON e.id = l.exerciseId
           WHERE l.sessionId = :sessionId ORDER BY l.id"""
    )
    fun observeSetDetails(sessionId: Long): Flow<List<SetDetail>>

    /** Maior carga usada em cada treino para um exercício (base do gráfico de evolução). */
    @Query(
        """SELECT s.date AS date, MAX(l.weight) AS maxWeight
           FROM set_logs l INNER JOIN sessions s ON s.id = l.sessionId
           WHERE l.exerciseId = :exerciseId GROUP BY s.id ORDER BY s.date"""
    )
    fun observeProgress(exerciseId: Long): Flow<List<ProgressPoint>>
}
