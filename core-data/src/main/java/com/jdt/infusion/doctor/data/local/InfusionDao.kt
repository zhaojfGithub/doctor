package com.jdt.infusion.doctor.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface InfusionDao {

    @Query("SELECT * FROM infusion_records ORDER BY bedNumber ASC")
    fun observeAll(): Flow<List<InfusionEntity>>

    @Query("SELECT * FROM infusion_records")
    suspend fun getAll(): List<InfusionEntity>

    @Query("SELECT * FROM infusion_records WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<InfusionEntity?>

    @Query("SELECT * FROM infusion_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): InfusionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<InfusionEntity>)

    @Update
    suspend fun update(record: InfusionEntity)

    @Query("SELECT COUNT(*) FROM infusion_records")
    suspend fun count(): Int

    @Query("DELETE FROM infusion_records")
    suspend fun clearAll()
}
