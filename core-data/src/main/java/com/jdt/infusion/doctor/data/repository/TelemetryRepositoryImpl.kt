package com.jdt.infusion.doctor.data.repository

import com.jdt.infusion.doctor.data.local.TelemetryDao
import com.jdt.infusion.doctor.data.local.TelemetryMapper
import com.jdt.infusion.doctor.model.TelemetryRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TelemetryRepositoryImpl @Inject constructor(
    private val telemetryDao: TelemetryDao
) : TelemetryRepository {

    override fun observeTelemetryByInfusionId(infusionId: String): Flow<List<TelemetryRecord>> {
        return telemetryDao.observeByInfusionId(infusionId).map { list ->
            list.map { TelemetryMapper.mapToDomain(it) }
        }
    }

    override suspend fun addTelemetry(record: TelemetryRecord) {
        telemetryDao.insert(TelemetryMapper.mapToEntity(record))
    }

    override suspend fun addTelemetryList(records: List<TelemetryRecord>) {
        telemetryDao.insertAll(records.map { TelemetryMapper.mapToEntity(it) })
    }

    override suspend fun pruneOldTelemetry(infusionId: String, keepCount: Int) {
        telemetryDao.deleteOldRecords(infusionId, keepCount)
    }
}
