package app.forma.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.forma.data.ProfileStore
import app.forma.domain.export.RestoredBackup
import app.forma.domain.model.BodyStats
import app.forma.domain.model.DayLog
import app.forma.domain.model.MealEntry
import app.forma.domain.model.SessionLog
import app.forma.domain.model.UserProfile
import app.forma.domain.model.WeightEntry
import app.forma.domain.model.Workout
import app.forma.domain.model.snapshotExercises
import app.forma.domain.plan.PlanProgress
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileState {
    data object Loading : ProfileState
    data object Empty : ProfileState
    data class Ready(val profile: UserProfile) : ProfileState
}

class FormaViewModel(
    private val profileStore: ProfileStore,
) : ViewModel() {

    val profileState: StateFlow<ProfileState> = profileStore.profile
        .map { profile ->
            if (profile == null) ProfileState.Empty else ProfileState.Ready(profile)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileState.Loading,
        )

    val lastSession: StateFlow<SessionLog?> = profileStore.lastSession
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    val bodyStats: StateFlow<BodyStats?> = profileStore.bodyStats
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    val sessions: StateFlow<List<SessionLog>> = profileStore.sessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val dayLogs: StateFlow<List<DayLog>> = profileStore.dayLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val weightHistory: StateFlow<List<WeightEntry>> = profileStore.weightHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    /**
     * The last encoded backup, held until the document picker returns. It stays
     * here rather than in the saved-instance state because a long log can be
     * far too large for a Bundle.
     */
    var pendingExport by mutableStateOf("")
        private set

    fun prepareExport(json: String) {
        pendingExport = json
    }

    fun clearPendingExport() {
        pendingExport = ""
    }

    fun completeInterview(profile: UserProfile, body: BodyStats) {
        viewModelScope.launch {
            val today = LocalDate.now()
            val previousStart =
                (profileState.value as? ProfileState.Ready)?.profile?.createdAtEpochDay ?: 0L
            val start = PlanProgress.startForEditedPlan(
                previousStart = previousStart,
                submittedStart = profile.createdAtEpochDay,
                today = today,
            )
            profileStore.save(profile.copy(createdAtEpochDay = start))
            profileStore.saveBodyStats(body)
        }
    }

    fun recordSession(
        workout: Workout,
        loggedSets: Int,
        epochDay: Long = LocalDate.now().toEpochDay(),
        durationSec: Int = 0,
    ) {
        // A finished session with no sets is not a kept day; never let one in.
        if (loggedSets <= 0) return
        viewModelScope.launch {
            profileStore.recordSession(
                workoutId = workout.id,
                epochDay = epochDay,
                loggedSets = loggedSets,
                workoutTitle = workout.title,
                exercises = workout.snapshotExercises(),
                durationSec = durationSec,
            )
        }
    }

    fun saveBodyStats(stats: BodyStats) {
        viewModelScope.launch {
            profileStore.saveBodyStats(stats)
        }
    }

    fun addMeal(epochDay: Long, meal: MealEntry) {
        viewModelScope.launch {
            profileStore.addMeal(epochDay, meal)
        }
    }

    fun updateMeal(epochDay: Long, meal: MealEntry) {
        viewModelScope.launch {
            profileStore.updateMeal(epochDay, meal)
        }
    }

    fun removeMeal(epochDay: Long, mealId: Long) {
        viewModelScope.launch {
            profileStore.removeMeal(epochDay, mealId)
        }
    }

    fun addWater(epochDay: Long, deltaMl: Int) {
        viewModelScope.launch {
            profileStore.addWater(epochDay, deltaMl)
        }
    }

    /** Starts another four-week block from today, keeping history and body stats. */
    fun renewPlan(profile: UserProfile) {
        viewModelScope.launch {
            profileStore.save(profile.copy(createdAtEpochDay = LocalDate.now().toEpochDay()))
        }
    }

    fun eraseEverything() {
        viewModelScope.launch {
            profileStore.clear()
        }
    }

    /**
     * Applies a backup the user has already seen and confirmed. The callback
     * runs on the main thread once the replacement has been written.
     */
    fun restoreBackup(backup: RestoredBackup, onRestored: () -> Unit) {
        viewModelScope.launch {
            profileStore.restore(backup)
            onRestored()
        }
    }
}
