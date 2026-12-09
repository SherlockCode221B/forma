package app.forma.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.UserProfile
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "forma_profile",
)

class ProfileStore(private val context: Context) {

    val profile: Flow<UserProfile?> = context.profileDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences ->
            if (preferences[Keys.Onboarded] != true) {
                null
            } else {
                UserProfile(
                    name = preferences[Keys.Name].orEmpty(),
                    goal = preferences[Keys.Goal].toEnum(Goal.STRENGTH),
                    experience = preferences[Keys.Experience].toEnum(Experience.NEW),
                    daysPerWeek = preferences[Keys.DaysPerWeek] ?: 3,
                    minutesPerSession = preferences[Keys.MinutesPerSession] ?: 25,
                    createdAtEpochDay = preferences[Keys.CreatedAt] ?: 0L,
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
        }
    }

    suspend fun clear() {
        context.profileDataStore.edit { it.clear() }
    }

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
    }
}
