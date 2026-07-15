package com.jdt.infusion.doctor.data.repository

import com.jdt.infusion.doctor.model.TelemetryRecord
import kotlinx.coroutines.flow.Flow

interface TelemetryRepository {
    fun observeTelemetryByInfusionId(infusionId: String): Flow<List<TelemetryRecord>>
    suspend fun addTelemetry(record: TelemetryRecord)
    suspend fun addTelemetryList(records: List<TelemetryRecord>)
    suspend fun pruneOldTelemetry(infusionId: String, keepCount: Int)
}
