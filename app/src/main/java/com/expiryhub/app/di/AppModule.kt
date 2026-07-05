package com.expiryhub.app.di

import android.content.Context
import androidx.room.Room
import com.expiryhub.app.data.local.AppDatabase
import com.expiryhub.app.data.repository.OfflineExpiryRepository
import com.expiryhub.app.domain.repository.ExpiryRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module @InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindRepository(impl: OfflineExpiryRepository): ExpiryRepository
}

@Module @InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "expiryhub.db").build()
}
