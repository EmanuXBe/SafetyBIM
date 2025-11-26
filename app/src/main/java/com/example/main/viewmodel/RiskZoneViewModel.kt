package com.example.main.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.main.SafetyApp
import com.example.main.data.RiskZoneRepository
import com.example.main.data.RiskZoneUiModel
import com.example.main.data.model.VerificationStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class RiskZoneViewModel(private val repository: RiskZoneRepository) : ViewModel() {
    val hazardTypes = repository.observeHazardTypes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val riskZones: StateFlow<List<RiskZoneUiModel>> = repository.observeRiskZones()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedDefaultHazards()
        }
    }

    fun saveZone(
        name: String,
        description: String,
        hazardIds: List<UUID>,
        evidenceUri: String?,
        evidenceNote: String?,
        verificationStatus: VerificationStatus
    ) {
        viewModelScope.launch {
            repository.addRiskZone(
                name = name,
                description = description,
                hazardIds = hazardIds,
                evidenceUri = evidenceUri,
                evidenceNote = evidenceNote,
                verificationStatus = verificationStatus
            )
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (context.applicationContext as SafetyApp)
                RiskZoneViewModel(app.repository)
            }
        }

        fun CreationExtras.safetyApp(): SafetyApp =
            (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SafetyApp)
    }
}
