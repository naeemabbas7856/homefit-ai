package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.local.daos.HomeFitDao
import com.example.data.repository.HomeFitRepositoryImpl
import com.example.domain.repository.HomeFitRepository
import com.example.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Dependency Injection Module providing SQLite AppDatabase, Room DAOs, and Repositories via Hilt.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            Constants.DATABASE_NAME
        )
        .fallbackToDestructiveMigration() // Supports rapid development modifications in schema v1
        .build()
    }

    @Provides
    @Singleton
    fun provideHomeFitDao(database: AppDatabase): HomeFitDao {
        return database.homeFitDao()
    }

    @Provides
    @Singleton
    fun provideHomeFitRepository(dao: HomeFitDao): HomeFitRepository {
        return HomeFitRepositoryImpl(dao)
    }
}
