package com.duoc.agroapp.ui.screens

import com.duoc.agroapp.ui.components.SeccionFormulario
import com.duoc.agroapp.ui.components.Selector
import androidx.compose.material3.MaterialTheme
import com.duoc.agroapp.ui.theme.AzulClaro
import com.duoc.agroapp.ui.theme.AzulOscuro
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.duoc.agroapp.R
import com.duoc.agroapp.model.OBSTACULOS_DISPONIBLES
import com.duoc.agroapp.model.OBSTACULO_OTROS
import com.duoc.agroapp.model.OPCIONES_APLICACION
import com.duoc.agroapp.model.TIPOS_PRODUCTO
import com.duoc.agroapp.ui.components.CamaraFotos
import com.duoc.agroapp.viewmodel.CrearSolicitudViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CrearSolicitudScreen(
    viewModel: CrearSolicitudViewModel,
    onSolicitudCreada: () -> Unit,
    onVolver: () -> Unit
) {
    val estado = viewModel.estadoUI
    var menuExpandido by remember { mutableStateOf(false) }

    //Al validar el formulario se envía directo: no hay modal de confirmación.
    LaunchedEffect(estado.mostrarDialogoConfirmacion) {
        if (estado.mostrarDialogoConfirmacion) viewModel.onConfirmarEnvio()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Barra superior: volver + título
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text("Nueva solicitud", style = MaterialTheme.typography.titleLarge)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ---- Terreno ----
            SeccionFormulario("Terreno") {
                // Tipo de producto (desplegable)
                ExposedDropdownMenuBox(expanded = menuExpandido, onExpandedChange = { menuExpandido = it }) {
                    OutlinedTextField(
                        value = estado.tipoProducto,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tipo de producto") },
                        placeholder = { Text("Seleccionar…") },
                        isError = estado.errorTipoProducto != null,
                        supportingText = { estado.errorTipoProducto?.let { Text(it) } },
                        trailingIcon = {
                            if (estado.errorTipoProducto != null) IconoError()
                            else ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuExpandido)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = menuExpandido, onDismissRequest = { menuExpandido = false }) {
                        TIPOS_PRODUCTO.forEach { tipo ->
                            DropdownMenuItem(
                                text = { Text(tipo) },
                                onClick = {
                                    viewModel.onTipoProductoChange(tipo)
                                    menuExpandido = false
                                }
                            )
                        }
                    }
                }

                // Superficie
                OutlinedTextField(
                    value = estado.superficie,
                    onValueChange = { viewModel.onSuperficieChange(it) },
                    label = { Text("Superficie (ha)") },
                    placeholder = { Text("Ej: 10") },
                    isError = estado.errorSuperficie != null,
                    supportingText = { estado.errorSuperficie?.let { Text(it) } },
                    trailingIcon = { if (estado.errorSuperficie != null) IconoError() },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // ¿Tiene agua?
                Text("¿Tiene agua?", style = MaterialTheme.typography.labelLarge)
                Selector(
                    opciones = listOf("Sí", "No"),
                    seleccionada = if (estado.tieneAgua) "Sí" else "No",
                    onSeleccion = { viewModel.onTieneAguaChange(it == "Sí") }
                )
            }

            // ---- Detalles ----
            SeccionFormulario("Detalles") {
                Text("Aplicación", style = MaterialTheme.typography.labelLarge)
                Selector(
                    opciones = OPCIONES_APLICACION,
                    seleccionada = estado.aplicacion,
                    onSeleccion = { viewModel.onAplicacionChange(it) }
                )

                Text("Obstáculos", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OBSTACULOS_DISPONIBLES.forEach { obstaculo ->
                        val marcado = estado.obstaculos.contains(obstaculo)
                        FilterChip(
                            selected = marcado,
                            onClick = { viewModel.onObstaculoChange(obstaculo, !marcado) },
                            label = { Text(obstaculo) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AzulClaro,
                                selectedLabelColor = AzulOscuro
                            )
                        )
                    }
                }

                // Animación: el aviso aparece con fade/expand solo al marcar "Otros".
                AnimatedVisibility(visible = estado.obstaculos.contains(OBSTACULO_OTROS)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = AzulOscuro)
                        Text(
                            "Describe el obstáculo en los comentarios",
                            color = AzulOscuro,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                // Comentarios
                OutlinedTextField(
                    value = estado.comentarios,
                    onValueChange = { viewModel.onComentariosChange(it) },
                    label = { Text("Comentarios adicionales") },
                    placeholder = { Text("Ej: acceso por camino de tierra") },
                    isError = estado.errorComentarios != null,
                    supportingText = { Text(estado.errorComentarios ?: "${estado.comentarios.length}/200") },
                    trailingIcon = { if (estado.errorComentarios != null) IconoError() },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Foto del terreno (recurso nativo: cámara)
                CamaraFotos(
                    onFotoCapturada = { viewModel.onFotoCapturada(it) },
                    onPermisoDenegado = { viewModel.onPermisoCamaraDenegado() }
                )
                estado.errorFoto?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Botón fijo abajo
        Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (estado.guardando) {
                    CircularProgressIndicator()
                } else {
                    Button(
                        onClick = { viewModel.onEnviarClick() },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Crear solicitud", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

//Ícono rojo que se muestra al final de un campo con error.
@Composable
private fun IconoError() {
    Icon(Icons.Filled.Error, contentDescription = "Campo con error", tint = MaterialTheme.colorScheme.error)
}
