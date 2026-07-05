package com.expiryhub.app.domain.repository

import com.expiryhub.app.domain.model.ExpiryItem
import kotlinx.coroutines.flow.Flow

interface ExpiryRepository {
    fun observeAll(): Flow<List<ExpiryItem>>
    suspend fun get(id: String): ExpiryItem?
    suspend fun upsert(item: ExpiryItem)
    suspend fun delete(item: ExpiryItem)
    suspend fun replaceAll(items: List<ExpiryItem>)
    suspend fun deleteAll()
}
