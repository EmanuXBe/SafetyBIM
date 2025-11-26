package com.example.main.Screens.DrawerScreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import Navigation.AppScreens
import com.example.main.data.model.SyncState
import com.example.main.data.model.VerificationStatus
import com.example.main.viewmodel.RiskZoneViewModel

@Composable
fun RiskZones(navController: NavController) {
    val viewModel: RiskZoneViewModel = viewModel(factory = RiskZoneViewModel.factory(LocalContext.current))
    val zones by viewModel.riskZones.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Zonas de riesgo") },
                actions = {
                    IconButton(onClick = { navController.navigate(AppScreens.AddZoneRisk.name) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Agregar zona")
                    }
                },
                scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
            )
        }
    ) { padding ->
        if (zones.isEmpty()) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No hay zonas registradas",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Agrega una zona desde el botón +",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(zones) { zone ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(zone.name, style = MaterialTheme.typography.titleMedium)
                            Text(zone.description, style = MaterialTheme.typography.bodyMedium)

                            StatusRow(syncState = zone.syncState, verificationStatus = zone.verificationStatus)

                            if (zone.hazards.isNotEmpty()) {
                                Divider()
                                Text("Riesgos", style = MaterialTheme.typography.labelLarge)
                                FlowChips(items = zone.hazards)
                            }

                            if (zone.evidenceCount > 0) {
                                Divider()
                                Text("Evidencias: ${zone.evidenceCount}", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(48.dp)) }
            }
        }
    }
}

@Composable
private fun StatusRow(syncState: SyncState, verificationStatus: VerificationStatus) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Sincronización: ${syncState.toReadable()}", style = MaterialTheme.typography.bodySmall)
        Text("Verificación: ${verificationStatus.toReadable()}", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun FlowChips(items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.chunked(3).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowItems.forEach { hazard ->
                    AssistChip(
                        onClick = {},
                        label = { Text(hazard) },
                        colors = AssistChipDefaults.assistChipColors()
                    )
                }
            }
        }
    }
}

private fun SyncState.toReadable(): String = when (this) {
    SyncState.PENDING -> "Pendiente"
    SyncState.SYNCED -> "Sincronizado"
    SyncState.UPDATED -> "Actualizado"
    SyncState.FAILED -> "Error"
}

private fun VerificationStatus.toReadable(): String = when (this) {
    VerificationStatus.PENDING -> "Pendiente de revisión"
    VerificationStatus.IN_PROGRESS -> "En revisión"
    VerificationStatus.VERIFIED -> "Verificada"
}