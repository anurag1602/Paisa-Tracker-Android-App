package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.ImpulseItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ImpulseDao {
    @Query("SELECT * FROM impulse_items ORDER BY addedAt DESC")
    fun getAllItems(): Flow<List<ImpulseItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ImpulseItemEntity)

    @Delete
    suspend fun delete(item: ImpulseItemEntity)

    @Query("DELETE FROM impulse_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM impulse_items WHERE id = :id")
    suspend fun getById(id: String): ImpulseItemEntity?

    @Query("SELECT SUM(amount) FROM impulse_items WHERE skipped = 1")
    fun getTotalSaved(): Flow<Double?>
}
