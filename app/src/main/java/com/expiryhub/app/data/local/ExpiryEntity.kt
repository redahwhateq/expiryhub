package com.expiryhub.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.expiryhub.app.domain.model.*

@Entity(tableName = "expiry_items")
data class ExpiryEntity(@PrimaryKey val id: String, val name: String, val category: String,
    val customCategory: String?, val expiryEpochDay: Long, val photoPath: String?, val note: String?,
    val quantity: Int?, val createdAt: Long, val updatedAt: Long, val expiryMinuteOfDay: Int? = null)

fun ExpiryEntity.toDomain() = ExpiryItem(id, name, Category.valueOf(category), customCategory,
    expiryEpochDay, photoPath, note, quantity, createdAt, updatedAt, expiryMinuteOfDay)
fun ExpiryItem.toEntity() = ExpiryEntity(id, name, category.name, customCategory, expiryEpochDay,
    photoPath, note, quantity, createdAt, updatedAt, expiryMinuteOfDay)
