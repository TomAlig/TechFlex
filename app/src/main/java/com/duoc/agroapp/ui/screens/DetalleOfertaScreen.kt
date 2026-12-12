package com.duoc.agroapp.ui.screens

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import com.duoc.agroapp.ui.components.SeccionFormulario
import com.duoc.agroapp.ui.components.TopBarConVolver
import com.duoc.agroapp.ui.theme.AzulClaro
import com.duoc.agroapp.ui.theme.AzulOscuro
import androidx.compose.material3.MaterialTheme
import com.duoc.agroapp.ui.theme.AzulTechFlex
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.agroapp.data.local.SolicitudEntity
import com.duoc.agroapp.model.DetalleOfertaEstadoUI
import com.duoc.agroapp.ui.components.IconoObstaculo
import com.duoc.agroapp.viewmodel.DetalleOfertaViewModel

private val CremaObstaculo = Color(0xFFFFF1DC)

//Vista del prestador: muestra una solicitud completa y permite enviarle una oferta.
@Composable
fun DetalleOfertaScreen(
    viewModel: DetalleOfertaViewModel,
    solicitudId: Int,
    onVolver: () -> Unit
) {
    val estado = viewModel.estadoUI

    //Carga la solicitud cuando se abre la pantalla.
    LaunchedEffect(solicitudId) {
        viewModel.cargar(solicitudId)
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        TopBarConVolver(titulo = "Detalle de solicitud", onVolver = onVolver)

        val solicitud = estado.solicitud
        when {
            estado.cargando -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            solicitud == null -> Text(
                "No se encontró la solicitud.",
                modifier = Modifier.padding(20.dp),
                style = MaterialTheme.typography.bodyMedium
            )
            else -> ContenidoDetalle(estado, solicitud, viewModel, Modifier.weight(1f))
        }
    }
}

//Todo lo que se muestra cuando la solicitud ya cargó: resumen, terreno y oferta, cada uno en su tarjeta.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContenidoDetalle(
    estado: DetalleOfertaEstadoUI,
    solicitud: SolicitudEntity,
    viewModel: DetalleOfertaViewModel,
    modifier: Modifier = Modifier
) {
    //Si la superficie es entera (10.0) se muestra "10".
    val superficie = if (solicitud.superficieHa % 1.0 == 0.0) {
        solicitud.superficieHa.toInt().toString()
    } else {
        solicitud.superficieHa.toString()
    }
    //"Antenas,Cables" -> ["Antenas", "Cables"], igual que en Solicitudes cerca.
    val obstaculos = solicitud.obstaculos.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        //Resumen: producto y superficie como título, aplicación debajo y estado a la derecha.
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${solicitud.tipoProducto} · $superficie ha", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Aplicación ${solicitud.aplicacion.lowercase()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = solicitud.estado,
                    style = MaterialTheme.typography.labelSmall,
                    color = AzulOscuro,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AzulClaro)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        SeccionFormulario("Terreno") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = AzulTechFlex, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (solicitud.tieneAgua) "Con agua disponible" else "Sin agua disponible",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Text("Obstáculos", style = MaterialTheme.typography.labelLarge)
            if (obstaculos.isEmpty()) {
                Text("Sin obstáculos reportados", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                //Todos en una sola zona de etiquetas, en vez de una fila por obstáculo.
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    obstaculos.forEach { obstaculo ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CremaObstaculo)
                                .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconoObstaculo(obstaculo)
                            Spacer(Modifier.width(6.dp))
                            Text(obstaculo, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Text("Comentarios", style = MaterialTheme.typography.labelLarge)
            Text(solicitud.comentarios.ifBlank { "Sin comentarios" }, style = MaterialTheme.typography.bodyMedium)
        }

        SeccionFormulario("Tu oferta") {
            if (estado.ofertaEnviada) {
                //Si ya ofertó, en vez del formulario se muestra un aviso.
                Text(
                    "¡Oferta enviada! El productor la verá en sus ofertas.",
                    color = AzulOscuro,
                    style = MaterialTheme.typography.labelLarge
                )
            } else {
                val errorPrecio = estado.errorPrecio
                OutlinedTextField(
                    value = estado.precioTexto,
                    onValueChange = { viewModel.onPrecioChange(it) },
                    label = { Text("Precio por ha") },
                    prefix = { Text("$ ") },
                    singleLine = true,
                    isError = errorPrecio != null,
                    supportingText = if (errorPrecio != null) { { Text(errorPrecio) } } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),   //teclado numérico
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                //El total se recalcula solo mientras el prestador escribe (ver precioTotal en el estado).
                val total = estado.precioTotal
                Text(
                    text = if (total != null) {
                        "Total de la aplicación: " + formatearPesos(total) + " + IVA"
                    } else {
                        "Ingresa un precio para ver el total"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (estado.enviando) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    Button(
                        onClick = { viewModel.onOfertarClick() },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Enviar oferta", style = MaterialTheme.typography.labelLarge)
                    }
                }

                //Ej: "Ya enviaste una oferta para esta solicitud"
                estado.errorGeneral?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

//1000 -> "$ 1.000" (formato chileno con punto de miles).
private fun formatearPesos(monto: Long): String {
    return "$ " + "%,d".format(monto).replace(',', '.')
}
