package com.example.presentation.screen.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.UserPreferencesDataStore
import com.example.domain.repository.ExpenseRepository
import com.example.domain.repository.ImpulseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate

data class SettingsUiState(
    val username: String = "",
    val monthlyBudget: Double = 0.0,
    val selectedAccent: String = "Amber",
    val dailyReminderEnabled: Boolean = true,
    val reminderHour: Int = 21,
    val reminderMinute: Int = 0,
    val biometricEnabled: Boolean = false,
    val passcodePin: String? = null,
    val carryForwardEnabled: Boolean = false,
    val exportFileUri: Uri? = null,
    val dataCleared: Boolean = false
)

class SettingsViewModel(
    private val preferences: UserPreferencesDataStore,
    private val expenseRepository: ExpenseRepository,
    private val impulseRepository: ImpulseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            combine(
                preferences.usernameFlow.map { it ?: "Operator" },
                preferences.monthlyBudgetFlow,
                preferences.accentColorFlow,
                preferences.dailyReminderEnabledFlow,
                preferences.dailyReminderHourFlow,
                preferences.dailyReminderMinFlow,
                preferences.biometricEnabledFlow,
                preferences.passcodePinFlow,
                preferences.carryForwardEnabledFlow
            ) { values ->
                SettingsUiState(
                    username = values[0] as String,
                    monthlyBudget = values[1] as Double,
                    selectedAccent = values[2] as String,
                    dailyReminderEnabled = values[3] as Boolean,
                    reminderHour = values[4] as Int,
                    reminderMinute = values[5] as Int,
                    biometricEnabled = values[6] as Boolean,
                    passcodePin = values[7] as? String,
                    carryForwardEnabled = values[8] as Boolean
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun updateUsername(name: String) {
        viewModelScope.launch {
            preferences.saveUsername(name)
        }
    }

    fun updateBudget(budget: Double) {
        viewModelScope.launch {
            preferences.saveMonthlyBudget(budget)
        }
    }

    fun updateAccent(accent: String) {
        viewModelScope.launch {
            preferences.saveAccentColor(accent)
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.saveDailyReminderEnabled(enabled)
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferences.saveDailyReminderTime(hour, minute)
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.saveBiometricEnabled(enabled)
        }
    }

    fun setPasscodePin(pin: String?) {
        viewModelScope.launch {
            preferences.savePasscodePin(pin)
        }
    }

    fun setCarryForwardEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.saveCarryForwardEnabled(enabled)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            preferences.clearAll()
            // In typical cases, database is cleared on DB instance or via use cases. We wipe both databases:
            expenseRepository.getAllExpensesFlow().first().forEach {
                expenseRepository.deleteExpense(it)
            }
            impulseRepository.getAllItemsFlow().first().forEach {
                impulseRepository.deleteItem(it)
            }
            _uiState.update { it.copy(dataCleared = true) }
        }
    }

    fun exportToCsv(context: Context) {
        viewModelScope.launch {
            val expenses = expenseRepository.getAllExpensesFlow().first()
            val csvBuilder = StringBuilder()
            
            // Header
            csvBuilder.append("ID,Date,Amount (INR),Title,Category,Mood,IsRecurring,SplitCount,CreatedAt\n")
            
            // Rows
            expenses.forEach { exp ->
                csvBuilder.append("\"${exp.id}\",")
                    .append("\"${exp.date}\",")
                    .append("${exp.amount},")
                    .append("\"${exp.title.replace("\"", "\"\"")}\",")
                    .append("\"${exp.category.name}\",")
                    .append("\"${exp.mood?.name ?: ""}\",")
                    .append("${exp.isRecurring},")
                    .append("${exp.splitCount},")
                    .append("\"${exp.createdAt}\"\n")
            }

            try {
                val cacheDir = context.cacheDir
                val exportFile = File(cacheDir, "paisa_tracker_export.csv")
                exportFile.writeText(csvBuilder.toString())

                val uri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    exportFile
                )

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Paisa Tracker Transactions Export")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                
                val chooser = Intent.createChooser(intent, "Share Transactions CSV via").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    class Factory(
        private val preferences: UserPreferencesDataStore,
        private val expenseRepository: ExpenseRepository,
        private val impulseRepository: ImpulseRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(preferences, expenseRepository, impulseRepository) as T
        }
    }
}
