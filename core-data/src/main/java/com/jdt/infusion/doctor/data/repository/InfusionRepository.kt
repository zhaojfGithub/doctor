package com.jdt.infusion.doctor.data.repository

import com.jdt.infusion.doctor.model.InfusionRecord
import kotlinx.coroutines.flow.Flow

interface InfusionRepository {
    fun observeRecords(): Flow<List<InfusionRecord>>
    fun observeRecordById(id: String): Flow<InfusionRecord?>
    suspend fun getRecordById(id: String): InfusionRecord?
    suspend fun refreshRecords()
    suspend fun initializeMockDataIfNeeded()
    suspend fun refreshTelemetry()
    suspend fun addRecord(record: InfusionRecord)
    suspend fun updateRecord(record: InfusionRecord)
    suspend fun deleteRecord(id: String)
    suspend fun clearAll()
}
