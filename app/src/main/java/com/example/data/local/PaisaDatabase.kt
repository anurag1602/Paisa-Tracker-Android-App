package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.data.local.dao.ExpenseDao
import com.example.data.local.dao.ImpulseDao
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.ImpulseItemEntity

@Database(
    entities = [ExpenseEntity::class, ImpulseItemEntity::class],
    version = 2,
    exportSchema = false
)
abstract class PaisaDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun impulseDao(): ImpulseDao
}
