package com.jdt.infusion.doctor.data.di

import com.jdt.infusion.doctor.data.repository.InfusionRepository
import com.jdt.infusion.doctor.data.repository.InfusionRepositoryImpl
import com.jdt.infusion.doctor.data.repository.TelemetryRepository
import com.jdt.infusion.doctor.data.repository.TelemetryRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindInfusionRepository(
        impl: InfusionRepositoryImpl
    ): InfusionRepository

    @Binds
    @Singleton
    abstract fun bindTelemetryRepository(
        impl: TelemetryRepositoryImpl
    ): TelemetryRepository
}
