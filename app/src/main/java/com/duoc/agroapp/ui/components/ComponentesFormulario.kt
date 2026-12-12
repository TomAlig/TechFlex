package com.duoc.agroapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.agroapp.ui.theme.AzulClaro
import com.duoc.agroapp.ui.theme.AzulOscuro

//Barra superior de las pantallas secundarias: flecha para volver + título.
@Composable
fun TopBarConVolver(titulo: String, onVolver: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onVolver) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
        }
        Text(titulo, style = MaterialTheme.typography.titleLarge)
    }
}

//Tarjeta blanca con título que agrupa campos o datos.
@Composable
fun SeccionFormulario(
    titulo: String,
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            contenido()
        }
    }
}

//Selector de una opción entre pocas (reemplaza a los radio buttons).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Selector(opciones: List<String>, seleccionada: String, onSeleccion: (String) -> Unit) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        opciones.forEachIndexed { indice, opcion ->
            SegmentedButton(
                selected = seleccionada == opcion,
                onClick = { onSeleccion(opcion) },
                shape = SegmentedButtonDefaults.itemShape(index = indice, count = opciones.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = AzulClaro,
                    activeContentColor = AzulOscuro
                )
            ) { Text(opcion) }
        }
    }
}
