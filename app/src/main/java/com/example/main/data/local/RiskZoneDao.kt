package com.example.main.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface RiskZoneDao {
    @Transaction
    @Query("SELECT * FROM risk_zones ORDER BY updatedAt DESC")
    fun observeRiskZones(): Flow<List<RiskZoneWithRelations>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRiskZone(zone: RiskZoneEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRefs(refs: List<RiskZoneHazardCrossRef>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvidences(evidences: List<EvidenceEntity>)

    @Query("DELETE FROM zone_hazard_cross_refs WHERE zoneId = :zoneId")
    suspend fun clearCrossRefs(zoneId: UUID)
}
