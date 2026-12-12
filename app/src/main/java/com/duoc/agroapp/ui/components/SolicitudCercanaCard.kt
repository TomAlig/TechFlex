package com.duoc.agroapp.ui.components

import com.duoc.agroapp.ui.theme.AzulClaro
import com.duoc.agroapp.ui.theme.AzulOscuro
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import com.duoc.agroapp.ui.theme.AzulTechFlex
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.agroapp.model.SolicitudCercana

private val NaranjaObstaculo = Color(0xFFE07A00)

//Tarjeta de una solicitud cercana: producto, superficie, distancia, aplicación y obstáculos.
@Suppress("UNUSED_PARAMETER")
@Composable
fun SolicitudCercanaCard(
    numero: Int,
    solicitud: SolicitudCercana,
    onVerDetalle: () -> Unit,
    modifier: Modifier = Modifier,
    mostrarDistancia: Boolean = true
) {
    //Si la superficie es entera (10.0) se muestra "10".
    val superficieTexto = if (solicitud.superficieHa % 1.0 == 0.0) {
        solicitud.superficieHa.toInt().toString()
    } else {
        solicitud.superficieHa.toString()
    }

    Card(
        onClick = onVerDetalle,   //toda la tarjeta abre el detalle
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            //Fila 1: producto + superficie y distancia
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${solicitud.tipoProducto} · $superficieTexto ha",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                if (mostrarDistancia) {
                    Etiqueta("A ${solicitud.distanciaKm} km", fondo = AzulClaro, colorTexto = AzulOscuro)
                }
            }
            //Fila 2: aplicación y obstáculos (íconos)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Aplicación ${solicitud.aplicacion.lowercase()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    solicitud.obstaculos.forEach { IconoObstaculo(it) }
                }
            }
        }
    }
}

//Etiqueta redondeada pequeña ("A 12 km", "10 ha").
@Composable
private fun Etiqueta(texto: String, fondo: Color, colorTexto: Color = Color(0xFF374151)) {
    Text(
        text = texto,
        color = colorTexto,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(fondo)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

//Círculo naranjo con el ícono de cada obstáculo, como en el mockup.
//Los textos son los mismos de OBSTACULOS_DISPONIBLES (Crear solicitud de Luis).
@Composable
fun IconoObstaculo(obstaculo: String) {
    val icono = when (obstaculo) {
        "Antenas" -> Icons.Filled.CellTower
        "Cables" -> Icons.Filled.Cable
        "Torres de alta tensión" -> Icons.Filled.Bolt
        else -> Icons.Filled.MoreHoriz   //"Otros" o cualquier obstáculo nuevo
    }
    Box(
        modifier = Modifier.size(24.dp).clip(CircleShape).background(NaranjaObstaculo),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = obstaculo, tint = Color.White, modifier = Modifier.size(14.dp))
    }
}

//Vista previa con datos de ejemplo, para ver la tarjeta sin correr la app.
@Preview(showBackground = true)
@Composable
private fun SolicitudCercanaCardPreview() {
    SolicitudCercanaCard(
        numero = 1,
        solicitud = SolicitudCercana(1, "Granulada", 10.0, "Diurna", listOf("Cables", "Torres de alta tensión", "Antenas"), 12),
        onVerDetalle = {}
    )
}