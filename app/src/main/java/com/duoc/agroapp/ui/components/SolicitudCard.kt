package com.duoc.agroapp.ui.components

import com.duoc.agroapp.ui.theme.AzulTechFlex
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.duoc.agroapp.ui.theme.AzulClaro
import com.duoc.agroapp.ui.theme.AzulOscuro
import com.duoc.agroapp.ui.theme.FinalizadaFondo
import com.duoc.agroapp.ui.theme.FinalizadaTexto
import com.duoc.agroapp.ui.theme.PendienteFondo
import com.duoc.agroapp.ui.theme.PendienteTexto
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.duoc.agroapp.data.local.SolicitudEntity
import com.duoc.agroapp.model.ESTADO_CON_OFERTAS
import com.duoc.agroapp.model.ESTADO_FINALIZADA
import com.duoc.agroapp.model.ESTADO_PENDIENTE

//Tarjeta de una solicitud: foto, datos principales, estado y botón de eliminar (solo si está pendiente).
//Si la solicitud ya recibió ofertas, al tocar la tarjeta se navega a la pantalla de ofertas.
@Composable
fun SolicitudCard(
    solicitud: SolicitudEntity,
    onEliminar: () -> Unit,
    onVerOfertas: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tieneOfertas = solicitud.estado == ESTADO_CON_OFERTAS || solicitud.estado == ESTADO_FINALIZADA

    //Si la superficie es entera (10.0) se muestra "10", si tiene decimales se deja igual.
    val superficieTexto = if (solicitud.superficieHa % 1.0 == 0.0) {
        solicitud.superficieHa.toInt().toString()
    } else {
        solicitud.superficieHa.toString()
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (tieneOfertas) Modifier.clickable { onVerOfertas() } else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            FotoSolicitud(solicitud.fotoUri)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("${solicitud.tipoProducto} · $superficieTexto ha", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Aplicación ${solicitud.aplicacion.lowercase()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                ChipEstado(solicitud.estado)
                if (tieneOfertas) {
                    Spacer(Modifier.height(6.dp))
                    Text("Ver ofertas →", style = MaterialTheme.typography.labelMedium, color = AzulOscuro)
                }
            }
            //Eliminar queda dentro de un menú (solo si está pendiente).
            if (solicitud.estado == ESTADO_PENDIENTE) {
                var menuAbierto by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { menuAbierto = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Más opciones")
                    }
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        DropdownMenuItem(
                            text = { Text("Eliminar solicitud", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                            onClick = { menuAbierto = false; onEliminar() }
                        )
                    }
                }
            }
        }
    }
}

//Muestra la foto de la solicitud o un ícono si todavía no tiene foto.
@Composable
private fun FotoSolicitud(fotoUri: String?) {
    val formaFoto = RoundedCornerShape(12.dp)
    if (fotoUri != null) {
        AsyncImage(
            model = fotoUri,
            contentDescription = "Foto del terreno",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(formaFoto)
        )
    } else {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(formaFoto)
                .background(AzulClaro),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Agriculture, contentDescription = "Sin foto")
        }
    }
}

//Etiqueta de color según el estado. Al cambiar de estado el color se anima.
@Composable
private fun ChipEstado(estado: String) {
    val (colorFondo, colorTexto) = when (estado) {
        ESTADO_CON_OFERTAS -> AzulClaro to AzulOscuro
        ESTADO_FINALIZADA -> FinalizadaFondo to FinalizadaTexto
        else -> PendienteFondo to PendienteTexto
    }
    val fondoAnimado by animateColorAsState(targetValue = colorFondo, label = "colorEstado")

    Text(
        text = estado,
        color = colorTexto,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(fondoAnimado)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}
