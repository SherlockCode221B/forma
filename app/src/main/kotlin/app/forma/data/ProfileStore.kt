package app.forma.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.forma.domain.export.RestoredBackup
import app.forma.domain.export.planStartEpochDay
import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.DayLog
import app.forma.domain.model.Equipment
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.MealEntry
import app.forma.domain.model.NoiseTolerance
import app.forma.domain.model.SessionExercise
import app.forma.domain.model.SessionLog
import app.forma.domain.model.UserProfile
import app.forma.domain.model.WeightEntry
import app.forma.domain.model.WeightTrend
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "forma_profile",
)

class ProfileStore(private val context: Context) {

    private val preferences: Flow<Preferences> = context.profileDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }

    val profile: Flow<UserProfile?> = preferences.map { values ->
        if (values[Keys.Onboarded] != true) {
            null
        } else {
            val storedStart = values[Keys.CreatedAt] ?: 0L
            UserProfile(
                name = values[Keys.Name].orEmpty(),
                goal = values[Keys.Goal].toEnum(Goal.STRENGTH),
                experience = values[Keys.Experience].toEnum(Experience.NEW),
                daysPerWeek = values[Keys.DaysPerWeek] ?: 3,
                minutesPerSession = values[Keys.MinutesPerSession] ?: 25,
                // Installs from before the start date was stored begin their
                // block on the day of their first kept session.
                createdAtEpochDay = if (storedStart > 0L) {
                    storedStart
                } else {
                    historyOf(values).minOfOrNull { it.epochDay } ?: 0L
                },
                equipment = values[Keys.Equipment].toEquipmentSet(),
                noise = values[Keys.Noise].toEnum(NoiseTolerance.SOME),
            )
        }
    }

    val lastSession: Flow<SessionLog?> = preferences.map { values ->
        historyOf(values).firstOrNull()
    }

    val sessions: Flow<List<SessionLog>> = preferences.map { values ->
        historyOf(values)
    }

    val dayLogs: Flow<List<DayLog>> = preferences.map { values ->
        dayLogsOf(values)
    }

    val weightHistory: Flow<List<WeightEntry>> = preferences.map { values ->
        WeightLogCodec.decode(values[Keys.Weights])
    }

    val bodyStats: Flow<BodyStats?> = preferences.map { values ->
        val sex = values[Keys.Sex]
        val height = values[Keys.HeightCm]
        val weight = values[Keys.WeightKg]
        val age = values[Keys.Age]
        if (sex == null || height == null || weight == null || age == null) {
            null
        } else {
            BodyStats(
                heightCm = height,
                weightKg = weight,
                age = age,
                sex = sex.toEnum(BiologicalSex.FEMALE),
            )
        }
    }

    suspend fun save(profile: UserProfile) {
        context.profileDataStore.edit { preferences ->
            preferences[Keys.Onboarded] = true
            preferences[Keys.Name] = profile.name
            preferences[Keys.Goal] = profile.goal.name
            preferences[Keys.Experience] = profile.experience.name
            preferences[Keys.DaysPerWeek] = profile.daysPerWeek
            preferences[Keys.MinutesPerSession] = profile.minutesPerSession
            preferences[Keys.CreatedAt] = profile.createdAtEpochDay
            preferences[Keys.Equipment] = profile.equipment.joinToString(",") { it.name }
            preferences[Keys.Noise] = profile.noise.name
        }
    }

    suspend fun saveBodyStats(stats: BodyStats) {
        context.profileDataStore.edit { preferences ->
            preferences[Keys.HeightCm] = stats.heightCm
            preferences[Keys.WeightKg] = stats.weightKg
            preferences[Keys.Age] = stats.age
            preferences[Keys.Sex] = stats.sex.name
            // A changed weight is a new check-in; re-saving the same number
            // (for example after editing height) does not add a flat point.
            val weights = WeightLogCodec.decode(preferences[Keys.Weights])
            if (weights.lastOrNull()?.weightKg != stats.weightKg) {
                val updated = WeightTrend.record(
                    weights,
                    WeightEntry(
                        epochDay = LocalDate.now().toEpochDay(),
                        weightKg = stats.weightKg,
                    ),
                )
                preferences[Keys.Weights] = WeightLogCodec.encode(updated)
            }
        }
    }

    suspend fun recordSession(
        workoutId: String,
        epochDay: Long,
        loggedSets: Int,
        workoutTitle: String = "",
        exercises: List<SessionExercise> = emptyList(),
        durationSec: Int = 0,
    ) {
        context.profileDataStore.edit { preferences ->
            val history = historyOf(preferences).toMutableList()
            history.add(
                0,
                SessionLog(
                    workoutId = workoutId,
                    epochDay = epochDay,
                    loggedSets = loggedSets,
                    workoutTitle = workoutTitle,
                    exercises = exercises,
                    durationSec = durationSec.coerceIn(0, SessionLog.MaxDurationSec),
                ),
            )
            preferences[Keys.LastWorkoutId] = workoutId
            preferences[Keys.LastSessionDay] = epochDay
            preferences[Keys.LastSessionSets] = loggedSets
            preferences[Keys.Sessions] = SessionLogCodec.encode(
                history.take(SessionLogCodec.MaxEntries),
            )
        }
    }

    suspend fun addMeal(epochDay: Long, meal: MealEntry) {
        context.profileDataStore.edit { preferences ->
            val days = dayLogsOf(preferences).toMutableList()
            val index = days.indexOfFirst { it.epochDay == epochDay }
            val existing = if (index >= 0) days.removeAt(index) else DayLog(epochDay)
            val updated = existing.copy(
                meals = (existing.meals + meal).takeLast(DayLog.MaxMeals),
            )
            days.add(updated)
            writeDayLogs(preferences, days)
        }
    }

    suspend fun updateMeal(epochDay: Long, meal: MealEntry) {
        context.profileDataStore.edit { preferences ->
            val days = dayLogsOf(preferences).toMutableList()
            val index = days.indexOfFirst { it.epochDay == epochDay }
            val existing = if (index >= 0) days.removeAt(index) else DayLog(epochDay)
            days.add(existing.withMeal(meal))
            writeDayLogs(preferences, days)
        }
    }

    suspend fun removeMeal(epochDay: Long, mealId: Long) {
        context.profileDataStore.edit { preferences ->
            val days = dayLogsOf(preferences).toMutableList()
            val index = days.indexOfFirst { it.epochDay == epochDay }
            if (index < 0) return@edit
            val updated = days[index].withoutMeal(mealId)
            if (updated.meals.isEmpty() && updated.waterMl == 0) {
                days.removeAt(index)
            } else {
                days[index] = updated
            }
            writeDayLogs(preferences, days)
        }
    }

    suspend fun addWater(epochDay: Long, deltaMl: Int) {
        context.profileDataStore.edit { preferences ->
            val days = dayLogsOf(preferences).toMutableList()
            val index = days.indexOfFirst { it.epochDay == epochDay }
            val existing = if (index >= 0) days.removeAt(index) else DayLog(epochDay)
            val water = (existing.waterMl + deltaMl)
                .coerceIn(0, DayLog.MaxWaterMl)
            if (water == 0 && existing.meals.isEmpty()) {
                writeDayLogs(preferences, days)
                return@edit
            }
            days.add(existing.copy(waterMl = water))
            writeDayLogs(preferences, days)
        }
    }

    suspend fun clear() {
        context.profileDataStore.edit { it.clear() }
    }

    /** Replaces everything on device with a parsed backup file. */
    suspend fun restore(backup: RestoredBackup) {
        context.profileDataStore.edit { preferences ->
            preferences.clear()
            preferences[Keys.Onboarded] = true
            preferences[Keys.Name] = backup.profile.name
            preferences[Keys.Goal] = backup.profile.goal.name
            preferences[Keys.Experience] = backup.profile.experience.name
            preferences[Keys.DaysPerWeek] = backup.profile.daysPerWeek
            preferences[Keys.MinutesPerSession] = backup.profile.minutesPerSession
            preferences[Keys.CreatedAt] = backup.planStartEpochDay(LocalDate.now())
            preferences[Keys.Equipment] = backup.profile.equipment.joinToString(",") { it.name }
            preferences[Keys.Noise] = backup.profile.noise.name

            backup.body?.let { stats ->
                preferences[Keys.HeightCm] = stats.heightCm
                preferences[Keys.WeightKg] = stats.weightKg
                preferences[Keys.Age] = stats.age
                preferences[Keys.Sex] = stats.sex.name
            }

            val restoredWeights = when {
                backup.weightHistory.isNotEmpty() ->
                    WeightTrend.normalize(backup.weightHistory)
                backup.body != null -> listOf(
                    WeightEntry(
                        epochDay = LocalDate.now().toEpochDay(),
                        weightKg = backup.body.weightKg,
                    ),
                )
                else -> emptyList()
            }
            if (restoredWeights.isNotEmpty()) {
                preferences[Keys.Weights] = WeightLogCodec.encode(restoredWeights)
            }

            if (backup.days.isNotEmpty()) {
                writeDayLogs(
                    preferences,
                    backup.days
                        .filter { it.meals.isNotEmpty() || it.waterMl > 0 }
                        .sortedByDescending { it.epochDay },
                )
            }

            val history = backup.sessions
                .sortedByDescending { it.epochDay }
                .take(SessionLogCodec.MaxEntries)
            if (history.isNotEmpty()) {
                val newest = history.first()
                preferences[Keys.Sessions] = SessionLogCodec.encode(history)
                preferences[Keys.LastWorkoutId] = newest.workoutId
                preferences[Keys.LastSessionDay] = newest.epochDay
                preferences[Keys.LastSessionSets] = newest.loggedSets
            }
        }
    }

    /**
     * Before the log existed, only the last session was stored. Seed history
     * with it so an existing install does not start empty. A session with no
     * logged sets never counted as a kept day, so it is left out here.
     */
    private fun historyOf(preferences: Preferences): List<SessionLog> {
        val stored = preferences[Keys.Sessions]?.let(SessionLogCodec::decode)
            ?: legacyHistoryOf(preferences)
        return stored.filter { it.loggedSets > 0 }
    }

    private fun legacyHistoryOf(preferences: Preferences): List<SessionLog> {
        val workoutId = preferences[Keys.LastWorkoutId] ?: return emptyList()
        val epochDay = preferences[Keys.LastSessionDay] ?: return emptyList()
        return listOf(
            SessionLog(
                workoutId = workoutId,
                epochDay = epochDay,
                loggedSets = preferences[Keys.LastSessionSets] ?: 0,
            ),
        )
    }

    private fun dayLogsOf(preferences: Preferences): List<DayLog> =
        TrackingCodec.decode(preferences[Keys.DayLogs])
            .sortedByDescending { it.epochDay }

    private fun writeDayLogs(preferences: MutablePreferences, days: List<DayLog>) {
        val ordered = days
            .filter { it.meals.isNotEmpty() || it.waterMl > 0 }
            .sortedByDescending { it.epochDay }
            .take(TrackingCodec.MaxDays)
        if (ordered.isEmpty()) {
            preferences[Keys.DayLogs] = ""
        } else {
            preferences[Keys.DayLogs] = TrackingCodec.encode(ordered)
        }
    }

    private fun String?.toEquipmentSet(): Set<Equipment> =
        this.orEmpty()
            .split(',')
            .mapNotNull { value ->
                runCatching { Equipment.valueOf(value.trim()) }.getOrNull()
            }
            .toSet()

    private inline fun <reified T : Enum<T>> String?.toEnum(fallback: T): T =
        this?.let { value -> runCatching { enumValueOf<T>(value) }.getOrNull() } ?: fallback

    private object Keys {
        val Onboarded = booleanPreferencesKey("onboarded")
        val Name = stringPreferencesKey("name")
        val Goal = stringPreferencesKey("goal")
        val Experience = stringPreferencesKey("experience")
        val DaysPerWeek = intPreferencesKey("days_per_week")
        val MinutesPerSession = intPreferencesKey("minutes_per_session")
        val CreatedAt = longPreferencesKey("created_at")
        val Equipment = stringPreferencesKey("equipment")
        val Noise = stringPreferencesKey("noise")
        val LastWorkoutId = stringPreferencesKey("last_workout_id")
        val LastSessionDay = longPreferencesKey("last_session_day")
        val LastSessionSets = intPreferencesKey("last_session_sets")
        val Sessions = stringPreferencesKey("sessions")
        val DayLogs = stringPreferencesKey("day_logs")
        val HeightCm = intPreferencesKey("height_cm")
        val WeightKg = intPreferencesKey("weight_kg")
        val Age = intPreferencesKey("age")
        val Sex = stringPreferencesKey("sex")
        val Weights = stringPreferencesKey("weights")
    }
}
