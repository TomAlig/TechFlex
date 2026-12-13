package com.duoc.agroapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import com.duoc.agroapp.ui.components.Selector
import com.duoc.agroapp.ui.components.TopBarConVolver
import com.duoc.agroapp.ui.theme.AzulOscuro
import androidx.compose.material3.MaterialTheme
import com.duoc.agroapp.ui.theme.AzulTechFlex
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.agroapp.R
import com.duoc.agroapp.model.TIPO_PRESTADOR
import com.duoc.agroapp.model.TIPO_PRODUCTOR
import com.duoc.agroapp.viewmodel.RegistroViewModel

//Vista de registro (global): crea la cuenta de un prestador o productor.
@Composable
fun RegistroScreen(
    viewModel: RegistroViewModel,
    onRegistroExitoso: () -> Unit,     //la navegación decide a dónde ir (ej: volver al login)
    onVolver: () -> Unit = {}
) {
    val estado = viewModel.estadoUI
    var verContrasena by remember { mutableStateOf(false) }

    //Cuando el registro termina bien, se navega y se limpia el formulario.
    //LaunchedEffect solo se ejecuta cuando cambia registroExitoso, no en cada redibujo.
    LaunchedEffect(estado.registroExitoso) {
        if (estado.registroExitoso) {
            onRegistroExitoso()
            viewModel.onNavegacionConsumida()
        }
    }

    //Un toque menos: el tipo de usuario más común ya viene elegido.
    LaunchedEffect(Unit) {
        if (estado.tipoUsuario.isNullOrBlank()) viewModel.onTipoUsuarioChange(TIPO_PRODUCTOR)
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        TopBarConVolver(titulo = "", onVolver = onVolver)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())   //permite bajar si el teclado tapa los campos
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Crea tu cuenta", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Solo toma un minuto.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            //Tipo de usuario arriba: define para qué se usa la cuenta.
            Text("Soy…", style = MaterialTheme.typography.labelLarge)
            Selector(
                opciones = listOf(TIPO_PRODUCTOR, TIPO_PRESTADOR),
                seleccionada = estado.tipoUsuario ?: "",
                onSeleccion = { viewModel.onTipoUsuarioChange(it) }
            )
            estado.errorTipoUsuario?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            CampoRegistro("Nombre", estado.nombre, viewModel::onNombreChange, estado.errorNombre)
            CampoRegistro("RUT", estado.rut, viewModel::onRutChange, estado.errorRut, placeholder = "12.345.678-9")
            CampoRegistro(
                "Correo electrónico", estado.correo, viewModel::onCorreoChange, estado.errorCorreo,
                tipoTeclado = KeyboardType.Email
            )
            CampoRegistro(
                "Teléfono", estado.telefono, viewModel::onTelefonoChange, estado.errorTelefono,
                tipoTeclado = KeyboardType.Phone, placeholder = "+56 9 1234 5678"
            )
            //Una sola contraseña, con botón para verla (ya no hay que repetirla).
            CampoRegistro(
                "Contraseña", estado.contrasena, viewModel::onContrasenaChange, estado.errorContrasena,
                tipoTeclado = KeyboardType.Password, esContrasena = !verContrasena,
                trailing = {
                    TextButton(onClick = { verContrasena = !verContrasena }) {
                        Text(if (verContrasena) "Ocultar" else "Mostrar", color = AzulOscuro)
                    }
                }
            )

            //Suscripción: una sola casilla en vez del bloque Sí/No.
            Row(
                modifier = Modifier.fillMaxWidth().clickable { viewModel.onSuscritoChange(estado.suscritoNovedades != true) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = estado.suscritoNovedades == true,
                    onCheckedChange = { viewModel.onSuscritoChange(it) }
                )
                Text("Quiero recibir novedades", style = MaterialTheme.typography.bodyMedium)
            }

            //Mientras se guarda se muestra una ruedita; así no se puede tocar el botón dos veces.
            if (estado.guardando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                Button(
                    onClick = { viewModel.onRegistrarClick() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Crear cuenta", style = MaterialTheme.typography.labelLarge)
                }
            }

            //Correo o RUT repetido (viene del repositorio)
            estado.errorGeneral?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "¿Ya tienes cuenta?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onVolver) {
                    Text("Inicia sesión", color = AzulOscuro, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

//Campo de texto reutilizable, para no repetir el mismo OutlinedTextField cinco veces.
@Composable
private fun CampoRegistro(
    etiqueta: String,
    valor: String,
    onValorChange: (String) -> Unit,
    error: String?,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    esContrasena: Boolean = false,
    placeholder: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(etiqueta) },
        placeholder = placeholder?.let { { Text(it) } },
        trailingIcon = trailing,
        singleLine = true,
        isError = error != null,     //pinta el borde rojo si hay error
        //El texto de error se muestra debajo solo si existe; si no, no ocupa espacio.
        supportingText = if (error != null) { { Text(error) } } else null,
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),   //teclado de números, correo, etc.
        visualTransformation = if (esContrasena) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}
