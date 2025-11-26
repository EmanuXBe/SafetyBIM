package com.example.main.Screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.rememberUpdatedState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.main.data.model.VerificationStatus
import com.example.main.viewmodel.RiskZoneViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRiskZone(
    navController: NavController,
    viewModel: RiskZoneViewModel = viewModel(factory = RiskZoneViewModel.factory(LocalContext.current))
) {
    var nombreZona by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var evidenciaUri by rememberSaveable { mutableStateOf("") }
    var evidenciaNota by rememberSaveable { mutableStateOf("") }
    var verificationStatus by rememberSaveable { mutableStateOf(VerificationStatus.PENDING) }

    val hazardTypes by viewModel.hazardTypes.collectAsStateWithLifecycle()
    val seleccionados = remember { mutableStateListOf<UUID>() }
    val currentNavController by rememberUpdatedState(navController)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar zona de riesgo") },
                scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nombreZona,
                onValueChange = { nombreZona = it },
                label = { Text("Nombre de la zona") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción / Observaciones") },
                minLines = 3,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Tipos de riesgo",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(hazardTypes) { hazard ->
                    val isChecked = seleccionados.contains(hazard.id)
                    RiesgoItem(
                        titulo = hazard.label,
                        checked = isChecked,
                        onCheckedChange = { isCheckedNow ->
                            if (isCheckedNow) {
                                if (!isChecked) seleccionados.add(hazard.id)
                            } else {
                                seleccionados.remove(hazard.id)
                            }
                        }
                    )
                }
            }

            Text(
                text = "Evidencia (foto o nota)",
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
                value = evidenciaUri,
                onValueChange = { evidenciaUri = it },
                label = { Text("URI de foto (opcional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            OutlinedTextField(
                value = evidenciaNota,
                onValueChange = { evidenciaNota = it },
                label = { Text("Nota de evidencia (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            VerificationSelector(
                selected = verificationStatus,
                onSelected = { verificationStatus = it }
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.weight(1f)
                ) { Text("Cancelar") }

                val canSave = nombreZona.isNotBlank() && seleccionados.isNotEmpty()
                Button(
                    onClick = {
                        viewModel.saveZone(
                            name = nombreZona,
                            description = descripcion,
                            hazardIds = seleccionados.toList(),
                            evidenceUri = evidenciaUri,
                            evidenceNote = evidenciaNota,
                            verificationStatus = verificationStatus
                        )
                        currentNavController.popBackStack()
                    },
                    enabled = canSave,
                    modifier = Modifier.weight(1f)
                ) { Text("Guardar") }
            }
        }
    }
}

@Composable
private fun RiesgoItem(
    titulo: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        tonalElevation = if (checked) 2.dp else 0.dp,
        shape = MaterialTheme.shapes.medium
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge)
            Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VerificationSelector(
    selected: VerificationStatus,
    onSelected: (VerificationStatus) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val options = VerificationStatus.values()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        TextField(
            readOnly = true,
            value = when (selected) {
                VerificationStatus.PENDING -> "Pendiente de verificación"
                VerificationStatus.IN_PROGRESS -> "En revisión"
                VerificationStatus.VERIFIED -> "Verificada"
            },
            onValueChange = {},
            label = { Text("Estado de verificación") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { status ->
                DropdownMenuItem(
                    text = {
                        Text(
                            when (status) {
                                VerificationStatus.PENDING -> "Pendiente de verificación"
                                VerificationStatus.IN_PROGRESS -> "En revisión"
                                VerificationStatus.VERIFIED -> "Verificada"
                            }
                        )
                    },
                    onClick = {
                        onSelected(status)
                        expanded = false
                    }
                )
            }
        }
    }
}
