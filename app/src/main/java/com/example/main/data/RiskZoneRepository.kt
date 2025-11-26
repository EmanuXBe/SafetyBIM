package com.example.main.data

import com.example.main.data.local.EvidenceEntity
import com.example.main.data.local.HazardTypeDao
import com.example.main.data.local.RiskZoneDao
import com.example.main.data.local.RiskZoneEntity
import com.example.main.data.local.RiskZoneHazardCrossRef
import com.example.main.data.local.RiskZoneWithRelations
import com.example.main.data.model.SyncState
import com.example.main.data.model.VerificationStatus
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

data class RiskZoneUiModel(
    val id: UUID,
    val name: String,
    val description: String,
    val hazards: List<String>,
    val evidenceCount: Int,
    val syncState: SyncState,
    val verificationStatus: VerificationStatus
)

class RiskZoneRepository(
    private val riskZoneDao: RiskZoneDao,
    private val hazardTypeDao: HazardTypeDao,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    fun observeHazardTypes() = hazardTypeDao.observeTypes()

    fun observeRiskZones(): Flow<List<RiskZoneUiModel>> =
        riskZoneDao.observeRiskZones().map { zones ->
            zones.map { it.toUiModel() }
        }

    suspend fun seedDefaultHazards() = withContext(dispatcher) {
        if (hazardTypeDao.count() == 0) {
            hazardTypeDao.insertAll(DefaultHazards.catalog)
        }
    }

    suspend fun addRiskZone(
        name: String,
        description: String,
        hazardIds: List<UUID>,
        evidenceUri: String?,
        evidenceNote: String?,
        verificationStatus: VerificationStatus
    ) = withContext(dispatcher) {
        val now = System.currentTimeMillis()
        val zoneId = UUID.randomUUID()
        val zone = RiskZoneEntity(
            id = zoneId,
            name = name,
            description = description,
            createdAt = now,
            updatedAt = now,
            syncState = SyncState.PENDING,
            verificationStatus = verificationStatus
        )
        riskZoneDao.insertRiskZone(zone)
        if (hazardIds.isNotEmpty()) {
            val refs = hazardIds.map { RiskZoneHazardCrossRef(zoneId = zoneId, hazardId = it) }
            riskZoneDao.insertCrossRefs(refs)
        }

        val evidence = evidenceUri?.takeIf { it.isNotBlank() } != null || evidenceNote?.isNotBlank() == true
        if (evidence) {
            val evidenceEntity = EvidenceEntity(
                id = UUID.randomUUID(),
                zoneId = zoneId,
                uri = evidenceUri.orEmpty(),
                note = evidenceNote?.takeIf { it.isNotBlank() },
                createdAt = now,
                uploaded = false
            )
            riskZoneDao.insertEvidences(listOf(evidenceEntity))
        }
    }
}

private fun RiskZoneWithRelations.toUiModel(): RiskZoneUiModel = RiskZoneUiModel(
    id = zone.id,
    name = zone.name,
    description = zone.description,
    hazards = hazards.map { it.label },
    evidenceCount = evidences.size,
    syncState = zone.syncState,
    verificationStatus = zone.verificationStatus
)

object DefaultHazards {
    val catalog = listOf(
        hazard("Riesgo eléctrico", "Electricidad", "#F9A825"),
        hazard("Caída de objetos", "Golpes", "#FF7043"),
        hazard("Trabajo en altura", "Alturas", "#90CAF9"),
        hazard("Espacios confinados", "Confinados", "#81C784"),
        hazard("Incendio/Explosión", "Fuego", "#EF5350"),
        hazard("Atmósfera peligrosa", "Ambiental", "#8E24AA"),
        hazard("Tránsito de maquinaria", "Maquinaria", "#FBC02D"),
        hazard("Resbalón/Tropiezo", "Superficie", "#29B6F6"),
        hazard("Proyección de partículas", "Partículas", "#AB47BC"),
        hazard("Ruido/Vibración", "Condiciones", "#7E57C2"),
        hazard("Iluminación deficiente", "Condiciones", "#FFA726")
    )

    private fun hazard(label: String, category: String, color: String) =
        com.example.main.data.local.HazardTypeEntity(
            label = label,
            category = category,
            color = color
        )
}
