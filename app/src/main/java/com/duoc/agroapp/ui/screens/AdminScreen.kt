package com.duoc.agroapp.ui.screens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.duoc.agroapp.ui.theme.AzulOscuro
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import com.duoc.agroapp.ui.theme.AzulTechFlex
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.agroapp.data.local.UserEntity
import com.duoc.agroapp.ui.components.TechFlexTopBar
import com.duoc.agroapp.viewmodel.AdminViewModel

//Vista del administrador: lista de usuarios registrados con opción de eliminarlos.
@Composable
fun AdminScreen(viewModel: AdminViewModel, onPerfilClick: () -> Unit = {}) {
    val estado = viewModel.estadoUI

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        TechFlexTopBar(onPerfilClick = onPerfilClick)
        Text("Administración", style = MaterialTheme.typography.headlineMedium)
        Text("${estado.usuarios.size} usuarios registrados", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))

        when {
            estado.cargando -> CircularProgressIndicator(
                color = AzulTechFlex,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            estado.usuarios.isEmpty() -> Text("Todavía no hay usuarios registrados.")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(estado.usuarios, key = { it.email }) { usuario ->
                    TarjetaUsuario(usuario, onEliminar = { viewModel.onEliminarClick(usuario) })
                }
            }
        }
    }

    //Modal de confirmación antes de eliminar (mismo patrón que Mis solicitudes).
    estado.usuarioAEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { viewModel.onCancelarEliminar() },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Seguro que quieres eliminar a ${usuario.nombre} (${usuario.email})? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { viewModel.onConfirmarEliminar() }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onCancelarEliminar() }) { Text("Cancelar") }
            }
        )
    }
}

//Tarjeta de un usuario: nombre, correo, tipo y botón de eliminar.
@Composable
private fun TarjetaUsuario(usuario: UserEntity, onEliminar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(usuario.nombre.ifBlank { "Sin nombre" }, style = MaterialTheme.typography.titleMedium)
                Text(usuario.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(usuario.tipoUsuario, style = MaterialTheme.typography.labelMedium, color = AzulOscuro)
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar usuario", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
