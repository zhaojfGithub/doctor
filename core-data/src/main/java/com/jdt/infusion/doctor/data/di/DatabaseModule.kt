package com.jdt.infusion.doctor.data.di

import android.content.Context
import androidx.room.Room
import com.jdt.infusion.doctor.data.local.InfusionDao
import com.jdt.infusion.doctor.data.local.InfusionDatabase
import com.jdt.infusion.doctor.data.local.TelemetryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): InfusionDatabase {
        return Room.databaseBuilder(
            context,
            InfusionDatabase::class.java,
            "infusion_doctor_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideInfusionDao(database: InfusionDatabase): InfusionDao {
        return database.infusionDao()
    }

    @Provides
    @Singleton
    fun provideTelemetryDao(database: InfusionDatabase): TelemetryDao {
        return database.telemetryDao()
    }
}
