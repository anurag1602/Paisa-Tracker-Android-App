package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.PaisaDatabase
import com.example.data.preferences.UserPreferencesDataStore
import com.example.data.repository.ExpenseRepositoryImpl
import com.example.data.repository.ImpulseRepositoryImpl
import com.example.domain.repository.ExpenseRepository
import com.example.domain.repository.ImpulseRepository
import com.example.domain.usecase.GetBudgetSummaryUseCase
import com.example.domain.usecase.GetNoSpendStreakUseCase
import com.example.domain.usecase.GetOracleMessageUseCase

class AppContainer(private val context: Context) {

    val database: PaisaDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            PaisaDatabase::class.java,
            "paisa_tracker_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    val userPreferencesDataStore: UserPreferencesDataStore by lazy {
        UserPreferencesDataStore(context.applicationContext)
    }

    val expenseRepository: ExpenseRepository by lazy {
        ExpenseRepositoryImpl(database.expenseDao())
    }

    val impulseRepository: ImpulseRepository by lazy {
        ImpulseRepositoryImpl(database.impulseDao())
    }

    val getNoSpendStreakUseCase: GetNoSpendStreakUseCase by lazy {
        GetNoSpendStreakUseCase(expenseRepository)
    }

    val getBudgetSummaryUseCase: GetBudgetSummaryUseCase by lazy {
        GetBudgetSummaryUseCase(expenseRepository, userPreferencesDataStore)
    }

    val getOracleMessageUseCase: GetOracleMessageUseCase by lazy {
        GetOracleMessageUseCase()
    }
}
