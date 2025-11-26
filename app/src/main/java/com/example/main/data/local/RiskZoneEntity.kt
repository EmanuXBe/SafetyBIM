package com.example.main.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.main.data.model.SyncState
import com.example.main.data.model.VerificationStatus
import java.util.UUID

@Entity(tableName = "risk_zones")
data class RiskZoneEntity(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    val name: String,
    val description: String,
    val createdAt: Long,
    val updatedAt: Long,
    val syncState: SyncState,
    val verificationStatus: VerificationStatus
)

@Entity(tableName = "hazard_types")
data class HazardTypeEntity(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    val label: String,
    val category: String,
    val color: String
)

@Entity(tableName = "zone_hazard_cross_refs", primaryKeys = ["zoneId", "hazardId"])
data class RiskZoneHazardCrossRef(
    val zoneId: UUID,
    val hazardId: UUID
)

@Entity(tableName = "evidences")
data class EvidenceEntity(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    val zoneId: UUID,
    val uri: String,
    val note: String?,
    val createdAt: Long,
    val uploaded: Boolean
)

data class RiskZoneWithRelations(
    @Embedded val zone: RiskZoneEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "zoneId"
    )
    val evidences: List<EvidenceEntity>,
    @Relation(
        parentColumn = "id",
        entity = HazardTypeEntity::class,
        associateBy = androidx.room.Junction(
            value = RiskZoneHazardCrossRef::class,
            parentColumn = "zoneId",
            entityColumn = "hazardId"
        )
    )
    val hazards: List<HazardTypeEntity>
)
