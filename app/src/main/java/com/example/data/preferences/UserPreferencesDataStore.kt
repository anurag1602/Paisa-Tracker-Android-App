package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "paisa_preferences")

class UserPreferencesDataStore(private val context: Context) {

    companion object {
        val KEY_USERNAME = stringPreferencesKey("username")
        val KEY_MONTHLY_BUDGET = doublePreferencesKey("monthly_budget")
        val KEY_ACCENT_COLOR = stringPreferencesKey("accent_color")
        val KEY_DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
        val KEY_DAILY_REMINDER_HOUR = intPreferencesKey("daily_reminder_hour")
        val KEY_DAILY_REMINDER_MIN = intPreferencesKey("daily_reminder_min")
        val KEY_BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val KEY_PASSCODE_PIN = stringPreferencesKey("passcode_pin")
        val KEY_CARRY_FORWARD_ENABLED = booleanPreferencesKey("carry_forward_enabled")
    }

    val usernameFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_USERNAME]
    }

    val monthlyBudgetFlow: Flow<Double> = context.dataStore.data.map { preferences ->
        preferences[KEY_MONTHLY_BUDGET] ?: 0.0
    }

    val accentColorFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_ACCENT_COLOR] ?: "Amber"
    }

    val dailyReminderEnabledFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_DAILY_REMINDER_ENABLED] ?: true
    }

    val dailyReminderHourFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_DAILY_REMINDER_HOUR] ?: 21
    }

    val dailyReminderMinFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_DAILY_REMINDER_MIN] ?: 0
    }

    val biometricEnabledFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_BIOMETRIC_ENABLED] ?: false
    }

    val passcodePinFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_PASSCODE_PIN]
    }

    val carryForwardEnabledFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_CARRY_FORWARD_ENABLED] ?: false
    }

    suspend fun saveUsername(username: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USERNAME] = username
        }
    }

    suspend fun saveMonthlyBudget(budget: Double) {
        context.dataStore.edit { preferences ->
            preferences[KEY_MONTHLY_BUDGET] = budget
        }
    }

    suspend fun saveAccentColor(color: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_ACCENT_COLOR] = color
        }
    }

    suspend fun saveDailyReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DAILY_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun saveDailyReminderTime(hour: Int, min: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DAILY_REMINDER_HOUR] = hour
            preferences[KEY_DAILY_REMINDER_MIN] = min
        }
    }

    suspend fun saveBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_BIOMETRIC_ENABLED] = enabled
        }
    }

    suspend fun savePasscodePin(pin: String?) {
        context.dataStore.edit { preferences ->
            if (pin != null) {
                preferences[KEY_PASSCODE_PIN] = pin
            } else {
                preferences.remove(KEY_PASSCODE_PIN)
            }
        }
    }

    suspend fun saveCarryForwardEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_CARRY_FORWARD_ENABLED] = enabled
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
