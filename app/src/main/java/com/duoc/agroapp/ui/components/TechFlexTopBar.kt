package com.duoc.agroapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.duoc.agroapp.R

//Encabezado único de la app: logo a la izquierda y avatar a la derecha (abre el perfil).
@Composable
fun TechFlexTopBar(
    onPerfilClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_tecmundo_connect),
            contentDescription = "Logo Tecmundo Connect",
            modifier = Modifier.height(44.dp),
            contentScale = ContentScale.Fit
        )
        IconButton(onClick = onPerfilClick, modifier = Modifier.size(48.dp)) {
            Image(
                painter = painterResource(id = R.drawable.placeholder_user),
                contentDescription = "Mi perfil",
                modifier = Modifier.size(40.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}
