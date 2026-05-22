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
import java.time.Instant
import java.time.ZoneId
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject
import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import com.example.domain.model.SpendingMood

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
            csvBuilder.append("ID,Date,Amount (INR),Title,Category,Mood,IsRecurring,SplitCount,CreatedAt,PaymentMode,IsCash\n")
            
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
                    .append("\"${exp.createdAt}\",")
                    .append("\"${if (exp.isCash) "CASH" else "BANK_UPI"}\",")
                    .append("${exp.isCash}\n")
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

    fun importExpensesFromJson(
        context: Context,
        uri: Uri,
        onSuccess: (importedCount: Int) -> Unit,
        onError: (errorMessage: String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val content = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.bufferedReader().use { it.readText() }
                }
                if (content.isNullOrBlank()) {
                    onError("File is empty or could not be read.")
                    return@launch
                }

                var importedBudget: Double? = null
                var importedUsername: String? = null

                val jsonArray = try {
                    val rootObj = JSONObject(content)

                    if (rootObj.has("salary")) {
                        importedBudget = rootObj.optDouble("salary").takeIf { !it.isNaN() && it > 0 }
                    } else if (rootObj.has("budget")) {
                        importedBudget = rootObj.optDouble("budget").takeIf { !it.isNaN() && it > 0 }
                    } else if (rootObj.has("monthlyBudget")) {
                        importedBudget = rootObj.optDouble("monthlyBudget").takeIf { !it.isNaN() && it > 0 }
                    }

                    if (rootObj.has("username")) {
                        importedUsername = rootObj.optString("username").takeIf { it.isNotEmpty() }
                    } else if (rootObj.has("name")) {
                        importedUsername = rootObj.optString("name").takeIf { it.isNotEmpty() }
                    }

                    val array = if (rootObj.has("expenses") && rootObj.get("expenses") is JSONArray) {
                        rootObj.getJSONArray("expenses")
                    } else {
                        var found: JSONArray? = null
                        val keys = rootObj.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            val value = rootObj.get(key)
                            if (value is JSONArray) {
                                found = value
                                break
                            }
                        }
                        found ?: throw Exception("No JSON array found in object.")
                    }
                    array
                } catch (e: Exception) {
                    try {
                        JSONArray(content)
                    } catch (ex: Exception) {
                        onError("Invalid JSON format. Couldn't parse expenses array.")
                        return@launch
                    }
                }

                // Apply imported budget and username if present
                importedBudget?.let {
                    preferences.saveMonthlyBudget(it)
                }
                importedUsername?.let {
                    preferences.saveUsername(it)
                }

                // Erase previous current data to import as fresh new data
                expenseRepository.deleteAllExpenses()

                var importedCount = 0

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.optJSONObject(i) ?: continue

                    // 1. Title / Description
                    val title = obj.optString("title").takeIf { it.isNotEmpty() }
                        ?: obj.optString("description").takeIf { it.isNotEmpty() }
                        ?: obj.optString("name").takeIf { it.isNotEmpty() }
                        ?: obj.optString("item").takeIf { it.isNotEmpty() }
                        ?: "Imported Expense"

                    // 2. Amount (double)
                    val amount = obj.optDouble("amount")
                        .takeIf { !it.isNaN() }
                        ?: obj.optDouble("price")
                        .takeIf { !it.isNaN() }
                        ?: obj.optString("amount").toDoubleOrNull()
                        ?: obj.optString("price").toDoubleOrNull()
                        ?: 0.0

                    if (amount <= 0.0) continue // Skip zero or invalid entries

                    // 3. Date
                    val dateStr = obj.optString("date").takeIf { it.isNotEmpty() }
                        ?: obj.optString("time").takeIf { it.isNotEmpty() }
                        ?: obj.optString("datetime").takeIf { it.isNotEmpty() }
                        ?: LocalDate.now().toString()

                    val parsedDate = try {
                        if (dateStr.contains("T")) {
                            LocalDate.parse(dateStr.substring(0, 10))
                        } else {
                            LocalDate.parse(dateStr)
                        }
                    } catch (e: Exception) {
                        val ms = dateStr.toLongOrNull()
                        if (ms != null) {
                            Instant.ofEpochMilli(ms)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                        } else {
                            LocalDate.now()
                        }
                    }

                    // 4. Category
                    val categoryStr = obj.optString("category").lowercase().trim()
                    val parsedCategory = when {
                        categoryStr.startsWith("food") || categoryStr.contains("dining") || categoryStr.contains("restaurant") || categoryStr.contains("cafe") || categoryStr.contains("eat") -> ExpenseCategory.FOOD
                        categoryStr.startsWith("travel") || categoryStr.contains("transport") || categoryStr.contains("car") || categoryStr.contains("cab") || categoryStr.contains("auto") || categoryStr.contains("taxi") || categoryStr.contains("metro") || categoryStr.contains("fuel") -> ExpenseCategory.TRAVEL
                        categoryStr.startsWith("bill") || categoryStr.startsWith("utilit") || categoryStr.contains("subscription") || categoryStr.contains("recharge") || categoryStr.contains("rent") || categoryStr.contains("wifi") -> ExpenseCategory.BILLS
                        categoryStr.startsWith("shop") || categoryStr.contains("clothe") || categoryStr.contains("fashion") -> ExpenseCategory.SHOPPING
                        categoryStr.startsWith("entertain") || categoryStr.contains("movie") || categoryStr.contains("show") || categoryStr.contains("game") || categoryStr.contains("netflix") || categoryStr.contains("ott") -> ExpenseCategory.ENTERTAINMENT
                        categoryStr.startsWith("health") || categoryStr.contains("medic") || categoryStr.contains("doctor") || categoryStr.contains("pharmacy") || categoryStr.contains("hospital") -> ExpenseCategory.HEALTH
                        categoryStr.startsWith("grocer") || categoryStr.contains("supermarket") || categoryStr.contains("vegetable") || categoryStr.contains("milk") -> ExpenseCategory.GROCERIES
                        else -> {
                            try {
                                ExpenseCategory.valueOf(categoryStr.uppercase())
                            } catch (e: Exception) {
                                ExpenseCategory.OTHER
                            }
                        }
                    }

                    // 5. Mood
                    val moodStr = obj.optString("mood").uppercase().trim()
                    val parsedMood = try {
                        SpendingMood.valueOf(moodStr)
                    } catch (e: Exception) {
                        null
                    }

                    // 6. UUID / ID
                    val finalId = obj.optString("id").takeIf { it.isNotEmpty() }
                        ?: UUID.randomUUID().toString()

                    // 7. Created At
                    val createdAtStr = obj.optString("createdAt").takeIf { it.isNotEmpty() }
                        ?: obj.optString("created_at").takeIf { it.isNotEmpty() }
                        ?: ""
                    val parsedCreatedAt = try {
                        if (createdAtStr.isNotEmpty()) {
                            Instant.parse(createdAtStr)
                        } else {
                            Instant.ofEpochMilli(parsedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli())
                        }
                    } catch (e: Exception) {
                        val ms = createdAtStr.toLongOrNull()
                        if (ms != null) {
                            Instant.ofEpochMilli(ms)
                        } else {
                            Instant.now()
                        }
                    }

                    // Additional flags
                    val billable = if (obj.has("billable")) obj.optBoolean("billable") else true
                    val isRecurring = obj.optBoolean("isRecurring", false)
                    val splitCount = obj.optInt("splitCount", 1)
                    val upiRef = obj.optString("upiRef").takeIf { it.isNotEmpty() }
                    
                    val isCash = obj.optBoolean("isCash", false) || 
                                 obj.optBoolean("is_cash", false) || 
                                 obj.optString("paymentMode", "").equals("CASH", ignoreCase = true) || 
                                 obj.optString("payment_mode", "").equals("CASH", ignoreCase = true)

                    val expense = Expense(
                        id = finalId,
                        date = parsedDate,
                        amount = amount,
                        title = title,
                        category = parsedCategory,
                        billable = billable,
                        mood = parsedMood,
                        receiptPath = null,
                        isRecurring = isRecurring,
                        recurringDayOfMonth = if (isRecurring) parsedDate.dayOfMonth else null,
                        splitCount = splitCount,
                        upiRef = upiRef,
                        createdAt = parsedCreatedAt,
                        isCash = isCash
                    )

                    expenseRepository.insertExpense(expense)
                    importedCount++
                }

                onSuccess(importedCount)
            } catch (e: Exception) {
                e.printStackTrace()
                onError(e.localizedMessage ?: "Unknown import error.")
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
