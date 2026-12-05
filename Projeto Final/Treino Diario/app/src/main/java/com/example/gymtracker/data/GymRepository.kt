package com.example.gymtracker.data

import kotlinx.coroutines.flow.Flow

/** Única fonte de dados usada pelos ViewModels (padrão Repository). */
class GymRepository(db: AppDatabase) {
    private val exerciseDao = db.exerciseDao()
    private val planDao = db.planDao()
    private val sessionDao = db.sessionDao()

    // Exercícios
    val exercises: Flow<List<Exercise>> = exerciseDao.observeAll()
    suspend fun addExercise(e: Exercise) = exerciseDao.insert(e)
    suspend fun deleteExercise(e: Exercise) = exerciseDao.delete(e)

    // Fichas
    val plans: Flow<List<WorkoutPlan>> = planDao.observePlans()
    fun plan(id: Long) = planDao.observePlan(id)
    suspend fun addPlan(name: String) = planDao.insertPlan(WorkoutPlan(name = name))
    suspend fun deletePlan(p: WorkoutPlan) = planDao.deletePlan(p)
    fun planExercises(planId: Long) = planDao.observePlanExercises(planId)
    suspend fun addToPlan(pe: PlanExercise) = planDao.insertPlanExercise(pe)
    suspend fun removeFromPlan(id: Long) = planDao.deletePlanExercise(id)

    // Treinos
    suspend fun startSession(planId: Long) =
        sessionDao.insertSession(WorkoutSession(planId = planId, date = System.currentTimeMillis()))
    fun setsOfSession(sessionId: Long) = sessionDao.observeSets(sessionId)
    suspend fun addSet(set: SetLog) = sessionDao.insertSet(set)
    suspend fun removeSet(set: SetLog) = sessionDao.deleteSet(set)
    val history = sessionDao.observeHistory()
    fun sessionSummary(sessionId: Long) = sessionDao.observeSummary(sessionId)
    fun setDetails(sessionId: Long) = sessionDao.observeSetDetails(sessionId)
    fun progress(exerciseId: Long) = sessionDao.observeProgress(exerciseId)

    /** Popula o banco com exercícios comuns na primeira execução. */
    suspend fun seedIfEmpty() {
        if (exerciseDao.count() > 0) return
        exerciseDao.insertAll(
            listOf(
                Exercise(name = "Supino reto", muscleGroup = "Peito"),
                Exercise(name = "Crucifixo", muscleGroup = "Peito"),
                Exercise(name = "Puxada frontal", muscleGroup = "Costas"),
                Exercise(name = "Remada curvada", muscleGroup = "Costas"),
                Exercise(name = "Agachamento livre", muscleGroup = "Pernas"),
                Exercise(name = "Leg press", muscleGroup = "Pernas"),
                Exercise(name = "Desenvolvimento", muscleGroup = "Ombros"),
                Exercise(name = "Rosca direta", muscleGroup = "Bíceps"),
                Exercise(name = "Tríceps corda", muscleGroup = "Tríceps"),
                Exercise(name = "Abdominal", muscleGroup = "Abdômen")
            )
        )
    }
}
