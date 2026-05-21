package com.example.presentation.screen.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import com.example.domain.model.ImpulseItem
import com.example.domain.repository.ExpenseRepository
import com.example.domain.repository.ImpulseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class VaultUiState(
    val activeItems: List<ImpulseItem> = emptyList(),
    val totalSaved: Double = 0.0,
    val showSavedOverlay: Boolean = false,
    val lastOverlayAmount: Double = 0.0,
    val loading: Boolean = true
)

class VaultViewModel(
    private val impulseRepository: ImpulseRepository,
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VaultUiState())
    val uiState: StateFlow<VaultUiState> = _uiState.asStateFlow()

    init {
        observeVaultData()
    }

    private fun observeVaultData() {
        viewModelScope.launch {
            combine(
                impulseRepository.getAllItemsFlow(),
                impulseRepository.getTotalSaved()
            ) { items, savedAmount ->
                _uiState.update {
                    it.copy(
                        // Exclude items that are already skipped or purchased
                        activeItems = items.filter { item -> !item.purchased && !item.skipped },
                        totalSaved = savedAmount,
                        loading = false
                    )
                }
            }.collect()
        }
    }

    fun lockItem(title: String, amount: Double, fastForwardTest: Boolean = false) {
        viewModelScope.launch {
            val added = Instant.now()
            // 24 hours normally, or 10 seconds for "Fast bypass test" mode
            val locksDurationSeconds = if (fastForwardTest) 10L else (24L * 60 * 60)
            val unlocks = added.plusSeconds(locksDurationSeconds)

            val item = ImpulseItem(
                id = UUID.randomUUID().toString(),
                title = title,
                amount = amount,
                addedAt = added,
                unlocksAt = unlocks,
                purchased = false,
                skipped = false
            )
            impulseRepository.insertItem(item)
        }
    }

    fun skipItem(item: ImpulseItem) {
        viewModelScope.launch {
            val updated = item.copy(skipped = true)
            impulseRepository.insertItem(updated)
            
            // Show money saved celebratory animation feedback
            _uiState.update {
                it.copy(
                    showSavedOverlay = true,
                    lastOverlayAmount = item.amount
                )
            }
        }
    }

    fun dismissSavedOverlay() {
        _uiState.update { it.copy(showSavedOverlay = false) }
    }

    fun purchaseItem(item: ImpulseItem) {
        viewModelScope.launch {
            // 1. Mark as purchased in Vault
            val updated = item.copy(purchased = true)
            impulseRepository.insertItem(updated)

            // 2. Automatically convert to an actual Expense under SHOPPING or OTHER
            val expense = Expense(
                id = UUID.randomUUID().toString(),
                date = LocalDate.now(),
                amount = item.amount,
                title = "Vault Release: ${item.title}",
                category = ExpenseCategory.SHOPPING,
                billable = true,
                createdAt = Instant.now()
            )
            expenseRepository.insertExpense(expense)
        }
    }

    class Factory(
        private val impulseRepository: ImpulseRepository,
        private val expenseRepository: ExpenseRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VaultViewModel(impulseRepository, expenseRepository) as T
        }
    }
}
