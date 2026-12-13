package com.duoc.agroapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.agroapp.model.ESTADO_CON_OFERTAS
import com.duoc.agroapp.model.ESTADO_PENDIENTE
import com.duoc.agroapp.ui.components.SolicitudCard
import com.duoc.agroapp.ui.components.TechFlexTopBar
import com.duoc.agroapp.viewmodel.MisSolicitudesViewModel

private const val FILTRO_TODAS = "Todas"

@Composable
fun MisSolicitudesScreen(
    viewModel: MisSolicitudesViewModel,
    onNuevaSolicitud: () -> Unit,
    onVerOfertas: (Int) -> Unit,
    onPerfilClick: () -> Unit = {}
) {
    val estado = viewModel.estadoUI
    var filtro by remember { mutableStateOf(FILTRO_TODAS) }
    val visibles = if (filtro == FILTRO_TODAS) estado.solicitudes else estado.solicitudes.filter { it.estado == filtro }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp)
        ) {
            TechFlexTopBar(onPerfilClick = onPerfilClick)

            Text("Mis solicitudes", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))

            //Filtros por estado
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(FILTRO_TODAS, ESTADO_PENDIENTE, ESTADO_CON_OFERTAS).forEach { opcion ->
                    FilterChip(
                        selected = filtro == opcion,
                        onClick = { filtro = opcion },
                        label = { Text(opcion) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            when {
                estado.cargando -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                visibles.isEmpty() -> {
                    Text(
                        if (estado.solicitudes.isEmpty()) "Aún no tienes solicitudes. Crea la primera con el botón +."
                        else "No hay solicitudes con este estado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    //Espacio abajo para que el botón + no tape la última tarjeta.
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        //La key permite que al eliminar una tarjeta, las demás se muevan con animación.
                        items(visibles, key = { solicitud -> solicitud.id }) { solicitud ->
                            SolicitudCard(
                                solicitud = solicitud,
                                onEliminar = { viewModel.onEliminarClick(solicitud) },
                                onVerOfertas = { onVerOfertas(solicitud.id) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }

        //Único camino para crear una solicitud.
        ExtendedFloatingActionButton(
            onClick = onNuevaSolicitud,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Nueva solicitud") }
        )
    }

    // Modal de confirmación para eliminar
    estado.solicitudAEliminar?.let { solicitud ->
        AlertDialog(
            onDismissRequest = { viewModel.onCancelarEliminar() },
            title = { Text("Eliminar solicitud") },
            text = { Text("¿Seguro que quieres eliminar la solicitud de ${solicitud.superficieHa} ha? Esta acción no se puede deshacer.") },
            confirmButton = { TextButton(onClick = { viewModel.onConfirmarEliminar() }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { viewModel.onCancelarEliminar() }) { Text("Cancelar") } }
        )
    }
}
