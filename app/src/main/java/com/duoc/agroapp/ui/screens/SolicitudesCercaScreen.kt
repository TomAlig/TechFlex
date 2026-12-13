package com.duoc.agroapp.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import com.duoc.agroapp.ui.theme.AzulTechFlex
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.agroapp.R
import com.duoc.agroapp.ui.components.SolicitudCercanaCard
import com.duoc.agroapp.ui.components.TechFlexTopBar
import com.duoc.agroapp.viewmodel.SolicitudesCercaViewModel
import androidx.compose.material.icons.filled.LocationOn
import com.duoc.agroapp.ui.components.UbicacionPrestador

//Vista del prestador: lista de solicitudes abiertas, de la más cercana a la más lejana.
@Composable
fun SolicitudesCercaScreen(
    viewModel: SolicitudesCercaViewModel,
    onVerDetalle: (Int) -> Unit,        //recibe el id de la solicitud tocada
    onPerfilClick: () -> Unit = {}      //abre la vista de perfil
) {
    val estado = viewModel.estadoUI

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        TechFlexTopBar(onPerfilClick = onPerfilClick)
        Spacer(Modifier.height(12.dp))

        Text("Solicitudes cerca de ti", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))

        //Si ya se leyo la ubicacion se muestra, si no aparece el boton para pedirla
        val latitud = estado.latitud
        val longitud = estado.longitud
        if (latitud != null && longitud != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = AzulTechFlex)
                Spacer(Modifier.width(4.dp))
                //Las coordenadas eran ruido: basta saber que se está usando la ubicación.
                Text(
                    text = "Ordenadas por cercanía a tu ubicación",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            UbicacionPrestador(
                onUbicacionObtenida = { lat, lng -> viewModel.onUbicacionObtenida(lat, lng) },
                onError = { mensaje -> viewModel.onErrorUbicacion(mensaje) }
            )
        }

        //Mensaje si no dio permiso o no se pudo leer el gps
        estado.errorUbicacion?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(12.dp))

        //Tres casos: cargando, sin solicitudes o la lista
        when {
            estado.cargando -> {
                CircularProgressIndicator(
                    color = AzulTechFlex,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
            estado.solicitudes.isEmpty() -> {
                Text("No hay solicitudes cerca por ahora.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> {
                //LazyColumn solo dibuja las tarjetas visibles en pantalla, así sirve para listas largas.
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                    //itemsIndexed entrega también la posición, para numerar las tarjetas (1, 2, 3...).
                    itemsIndexed(estado.solicitudes, key = { _, solicitud -> solicitud.id }) { indice, solicitud ->
                        SolicitudCercanaCard(
                            numero = indice + 1,
                            solicitud = solicitud,
                            mostrarDistancia = (latitud != null && longitud != null),
                            onVerDetalle = { onVerDetalle(solicitud.id) }
                        )
                    }
                }
            }
        }
    }
}