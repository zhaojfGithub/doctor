package com.jdt.infusion.doctor.data.repository

import com.jdt.infusion.doctor.model.InfusionRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InfusionRepositoryImpl @Inject constructor() : InfusionRepository {

    override fun observeRecords(): Flow<List<InfusionRecord>> {
        return DemoDataStore.infusionRecords
    }

    override fun observeRecordById(id: String): Flow<InfusionRecord?> {
        return DemoDataStore.infusionRecords.map { list ->
            list.find { it.id == id }
        }
    }

    override suspend fun getRecordById(id: String): InfusionRecord? {
        return DemoDataStore.infusionRecords.value.find { it.id == id }
    }

    override suspend fun initializeMockDataIfNeeded() {
        // No-op, DemoDataStore self-initializes
    }

    override suspend fun refreshTelemetry() {
        // Mock ticking if needed, but usually not required for static review
    }

    override suspend fun refreshRecords() {
        // No-op
    }

    override suspend fun addRecord(record: InfusionRecord) {
        DemoDataStore.addInfusionRecord(record)
    }

    override suspend fun updateRecord(record: InfusionRecord) {
        DemoDataStore.updateInfusionRecord(record)
    }

    override suspend fun deleteRecord(id: String) {
        // No-op for mock
    }

    override suspend fun clearAll() {
        DemoDataStore.resetToDefaults()
    }
}

