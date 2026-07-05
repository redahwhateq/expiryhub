package com.expiryhub.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpiryDao {
    @Query("SELECT * FROM expiry_items") fun observeAll(): Flow<List<ExpiryEntity>>
    @Query("SELECT * FROM expiry_items WHERE id=:id") suspend fun get(id: String): ExpiryEntity?
    @Upsert suspend fun upsert(item: ExpiryEntity)
    @Delete suspend fun delete(item: ExpiryEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(items: List<ExpiryEntity>)
    @Query("DELETE FROM expiry_items") suspend fun deleteAll()
}
