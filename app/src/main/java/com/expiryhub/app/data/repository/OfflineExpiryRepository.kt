package com.expiryhub.app.data.repository

import androidx.room.withTransaction
import com.expiryhub.app.data.local.*
import com.expiryhub.app.domain.model.ExpiryItem
import com.expiryhub.app.domain.repository.ExpiryRepository
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OfflineExpiryRepository @Inject constructor(private val db: AppDatabase) : ExpiryRepository {
    private val dao get() = db.expiryDao()
    override fun observeAll() = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override suspend fun get(id: String) = dao.get(id)?.toDomain()
    override suspend fun upsert(item: ExpiryItem) = dao.upsert(item.toEntity())
    override suspend fun delete(item: ExpiryItem) = dao.delete(item.toEntity())
    override suspend fun replaceAll(items: List<ExpiryItem>) = db.withTransaction { dao.deleteAll(); dao.insertAll(items.map { it.toEntity() }) }
    override suspend fun deleteAll() = dao.deleteAll()
}
