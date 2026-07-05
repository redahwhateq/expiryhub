package com.expiryhub.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.AutoMigration

@Database(entities = [ExpiryEntity::class], version = 2, exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)])
abstract class AppDatabase : RoomDatabase() { abstract fun expiryDao(): ExpiryDao }
