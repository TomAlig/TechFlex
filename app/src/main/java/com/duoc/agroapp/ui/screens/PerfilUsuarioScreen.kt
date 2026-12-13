package com.duoc.agroapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import com.duoc.agroapp.ui.components.SeccionFormulario
import com.duoc.agroapp.ui.components.TopBarConVolver
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.BorderStroke
import android.widget.Toast
import androidx.annotation.Nullable
import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.duoc.agroapp.R
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.duoc.agroapp.viewmodel.PerfilViewModel
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
fun PerfilUsuarioScreen(viewmodel: PerfilViewModel, onCerrarSesion: () -> Unit,  onVolver: () -> Unit) {

    //Context para toast (mensaje en respuesta a los cambios del perfil).)
    val context = LocalContext.current

    //Variables para la edicion de datos, por lo pronto solo el nombre y la contraseña.
    var nombreInput by remember { mutableStateOf("") }
    var contrasenaInput by remember { mutableStateOf("") }

    //viewmodel toma el valor de usuario desde PerfilViewModel y monitorea su estado.
    val usuarioBaseDatos by viewmodel.usuario.observeAsState()

    LaunchedEffect(usuarioBaseDatos) { // Apunta a usuarioBaseDatos para verificar que los datos lleguen.
        usuarioBaseDatos?.let { usuario ->
            nombreInput = usuario.nombre        // En cuanto llega el dato real, cambia
            contrasenaInput = usuario.contrasena // lo mete a las variables de la UI
        }
    }

    //Si existe, dibuja el resto.
    usuarioBaseDatos?.let { usuarioReal ->
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            TopBarConVolver(titulo = "Mi perfil", onVolver = onVolver)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.placeholder_user),
                    contentDescription = "Foto Perfil",
                    modifier = Modifier.size(96.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                //Lo que se puede editar, junto.
                SeccionFormulario("Mis datos") {
                    OutlinedTextField(
                        value = nombreInput,
                        onValueChange = { nombreInput = it },   //Actualiza la variable remember al escribir
                        label = { Text("Nombre") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contrasenaInput,
                        onValueChange = { contrasenaInput = it },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),   //Censura la contraseña
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                //Lo que no se puede editar, como texto simple.
                SeccionFormulario("Cuenta") {
                    Column {
                        Text("Correo electrónico", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(usuarioReal.email, style = MaterialTheme.typography.bodyLarge)   //Pasa el correo real desde el usuario en room
                    }
                    Column {
                        Text("Tipo de usuario", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(usuarioReal.tipoUsuario.ifEmpty { "No especificado" }, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            //Botones fijos abajo, uno sobre otro.
            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val usuarioModificado = usuarioReal.copy(   //Envía los cambios a la DB.
                                nombre = nombreInput,
                                contrasena = contrasenaInput
                            )
                            viewmodel.editarDatosUsuario(usuarioModificado)
                            Toast.makeText(context, "Cambios guardados con éxito.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Guardar cambios", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onCerrarSesion,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cerrar sesión", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
