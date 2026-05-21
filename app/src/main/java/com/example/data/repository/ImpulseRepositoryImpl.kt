package com.example.data.repository

import com.example.data.local.dao.ImpulseDao
import com.example.data.local.entity.ImpulseItemEntity
import com.example.domain.model.ImpulseItem
import com.example.domain.repository.ImpulseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant

class ImpulseRepositoryImpl(private val impulseDao: ImpulseDao) : ImpulseRepository {

    override fun getAllItemsFlow(): Flow<List<ImpulseItem>> {
        return impulseDao.getAllItems().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertItem(item: ImpulseItem) {
        impulseDao.insert(item.toEntity())
    }

    override suspend fun deleteItem(item: ImpulseItem) {
        impulseDao.delete(item.toEntity())
    }

    override suspend fun deleteItemById(id: String) {
        impulseDao.deleteById(id)
    }

    override suspend fun getItemById(id: String): ImpulseItem? {
        return impulseDao.getById(id)?.toDomain()
    }

    override fun getTotalSaved(): Flow<Double> {
        return impulseDao.getTotalSaved().map { it ?: 0.0 }
    }

    private fun ImpulseItemEntity.toDomain(): ImpulseItem {
        return ImpulseItem(
            id = id,
            title = title,
            amount = amount,
            addedAt = Instant.ofEpochMilli(addedAt),
            unlocksAt = Instant.ofEpochMilli(unlocksAt),
            purchased = purchased == 1,
            skipped = skipped == 1
        )
    }

    private fun ImpulseItem.toEntity(): ImpulseItemEntity {
        return ImpulseItemEntity(
            id = id,
            title = title,
            amount = amount,
            addedAt = addedAt.toEpochMilli(),
            unlocksAt = unlocksAt.toEpochMilli(),
            purchased = if (purchased) 1 else 0,
            skipped = if (skipped) 1 else 0
        )
    }
}
