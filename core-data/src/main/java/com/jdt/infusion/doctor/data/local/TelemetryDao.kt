package com.jdt.infusion.doctor.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TelemetryDao {

    @Query("SELECT * FROM telemetry_records WHERE infusionRecordId = :infusionId ORDER BY receivedAt DESC")
    fun observeByInfusionId(infusionId: String): Flow<List<TelemetryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: TelemetryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<TelemetryEntity>)

    @Query("DELETE FROM telemetry_records WHERE infusionRecordId = :infusionId AND id NOT IN (SELECT id FROM telemetry_records WHERE infusionRecordId = :infusionId ORDER BY receivedAt DESC LIMIT :keepCount)")
    suspend fun deleteOldRecords(infusionId: String, keepCount: Int)
}
