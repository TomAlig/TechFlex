package com.duoc.agroapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Un solo esquema claro con la identidad de marca. Sin colores dinámicos del sistema,
// para que la app se vea igual en todos los dispositivos.
private val TechFlexColorScheme = lightColorScheme(
    primary = AzulTechFlex,
    onPrimary = Color.White,
    primaryContainer = AzulClaro,
    onPrimaryContainer = AzulOscuro,
    secondary = AzulOscuro,
    background = FondoApp,
    onBackground = TextoPrincipal,
    surface = Color.White,
    onSurface = TextoPrincipal,
    surfaceVariant = Color(0xFFEEF1F6),
    onSurfaceVariant = TextoSecundario,
    outline = BordeCampo,
    error = ErrorTechFlex
)

@Composable
fun AgroAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TechFlexColorScheme,
        typography = Typography,
        content = content
    )
}
