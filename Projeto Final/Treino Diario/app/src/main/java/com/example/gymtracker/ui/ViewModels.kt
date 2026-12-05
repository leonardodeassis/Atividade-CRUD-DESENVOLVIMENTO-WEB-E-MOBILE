package com.example.gymtracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

private fun <T> Flow<T>.asState(scope: kotlinx.coroutines.CoroutineScope, initial: T) =
    stateIn(scope, SharingStarted.WhileSubscribed(5000), initial)

class ExercisesViewModel(private val repo: GymRepository) : ViewModel() {
    val exercises = repo.exercises.asState(viewModelScope, emptyList())

    fun add(name: String, group: String) {
        viewModelScope.launch { repo.addExercise(Exercise(name = name.trim(), muscleGroup = group)) }
    }
    fun delete(e: Exercise) = viewModelScope.launch { repo.deleteExercise(e) }
}

class PlansViewModel(private val repo: GymRepository) : ViewModel() {
    val plans = repo.plans.asState(viewModelScope, emptyList())

    fun add(name: String) = viewModelScope.launch { repo.addPlan(name.trim()) }
    fun delete(p: WorkoutPlan) = viewModelScope.launch { repo.deletePlan(p) }
}

class PlanDetailViewModel(private val repo: GymRepository, private val planId: Long) : ViewModel() {
    val plan = repo.plan(planId).asState(viewModelScope, null)
    val items = repo.planExercises(planId).asState(viewModelScope, emptyList())
    val allExercises = repo.exercises.asState(viewModelScope, emptyList())

    fun add(exerciseId: Long, sets: Int, reps: Int) {
        viewModelScope.launch { repo.addToPlan(PlanExercise(planId = planId, exerciseId = exerciseId, targetSets = sets, targetReps = reps)) }
    }
    fun remove(planExerciseId: Long) = viewModelScope.launch { repo.removeFromPlan(planExerciseId) }
}

class SessionViewModel(private val repo: GymRepository, planId: Long) : ViewModel() {
    private val sessionId = MutableStateFlow<Long?>(null)

    val exercises = repo.planExercises(planId).asState(viewModelScope, emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val sets = sessionId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repo.setsOfSession(id) }
        .asState(viewModelScope, emptyList())

    init {
        // Cria o treino assim que a tela abre
        viewModelScope.launch { sessionId.value = repo.startSession(planId) }
    }

    fun addSet(exerciseId: Long, weight: Double, reps: Int) {
        val id = sessionId.value ?: return
        viewModelScope.launch {
            val number = sets.value.count { it.exerciseId == exerciseId } + 1
            repo.addSet(SetLog(sessionId = id, exerciseId = exerciseId, setNumber = number, weight = weight, reps = reps))
        }
    }
    fun removeSet(set: SetLog) = viewModelScope.launch { repo.removeSet(set) }
}

class ProgressViewModel(repo: GymRepository) : ViewModel() {
    val exercises = repo.exercises.asState(viewModelScope, emptyList())
    val history = repo.history.asState(viewModelScope, emptyList())

    private val _selectedId = MutableStateFlow<Long?>(null)
    val selectedId = _selectedId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val points = _selectedId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repo.progress(id) }
        .asState(viewModelScope, emptyList())

    fun select(id: Long) { _selectedId.value = id }
}

class SessionDetailViewModel(repo: GymRepository, sessionId: Long) : ViewModel() {
    val summary = repo.sessionSummary(sessionId).asState(viewModelScope, null)
    val sets = repo.setDetails(sessionId).asState(viewModelScope, emptyList())
}
