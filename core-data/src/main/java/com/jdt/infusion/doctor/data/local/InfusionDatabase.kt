package com.jdt.infusion.doctor.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [InfusionEntity::class, TelemetryEntity::class], version = 1, exportSchema = true)
@TypeConverters(RoomConverters::class)
abstract class InfusionDatabase : RoomDatabase() {
    abstract fun infusionDao(): InfusionDao
    abstract fun telemetryDao(): TelemetryDao
}
