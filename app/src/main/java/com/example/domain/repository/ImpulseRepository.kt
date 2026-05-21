package com.example.domain.repository

import com.example.domain.model.ImpulseItem
import kotlinx.coroutines.flow.Flow

interface ImpulseRepository {
    fun getAllItemsFlow(): Flow<List<ImpulseItem>>
    suspend fun insertItem(item: ImpulseItem)
    suspend fun deleteItem(item: ImpulseItem)
    suspend fun deleteItemById(id: String)
    suspend fun getItemById(id: String): ImpulseItem?
    fun getTotalSaved(): Flow<Double>
}
