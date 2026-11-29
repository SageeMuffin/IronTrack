package com.irontrack.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.irontrack.app.data.repo.AccentColor
import com.irontrack.app.data.repo.ThemePref

val SuccessGreen = Color(0xFF4CAF7A)
val WarningAmber = Color(0xFFE0A030)
val MissedRed = Color(0xFFE5534B)
val WeekAColor = Color(0xFF4F8EF7)
val WeekBColor = Color(0xFFB46BF2)
/** Évolution d'une performance : bleu = progression, jaune = baisse. */
val DeltaUpBlue = Color(0xFF3B9BFF)
val DeltaDownYellow = Color(0xFFF2C230)

/** Déclinaisons d'une couleur d'accent pour les thèmes sombre et clair. */
data class AccentPalette(
    val swatch: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkContainer: Color,
    val darkOnContainer: Color,
    val lightPrimary: Color,
    val lightContainer: Color,
    val lightOnContainer: Color,
)

fun AccentColor.palette(): AccentPalette = when (this) {
    AccentColor.ORANGE -> AccentPalette(Color(0xFFFF6B2C), Color(0xFFFF6B2C), Color(0xFF1A0A00), Color(0xFF5A2A10), Color(0xFFFFDBCB), Color(0xFFC2470F), Color(0xFFFFDBCB), Color(0xFF3A1300))
    AccentColor.RED -> AccentPalette(Color(0xFFEF4444), Color(0xFFFF5C5C), Color(0xFF2A0000), Color(0xFF6B1A1A), Color(0xFFFFDAD6), Color(0xFFC62828), Color(0xFFFFDAD6), Color(0xFF410002))
    AccentColor.PINK -> AccentPalette(Color(0xFFEC4899), Color(0xFFFF6BB5), Color(0xFF2A0018), Color(0xFF6A1F46), Color(0xFFFFD8E8), Color(0xFFB8256F), Color(0xFFFFD8E8), Color(0xFF3E0022))
    AccentColor.PURPLE -> AccentPalette(Color(0xFF8B5CF6), Color(0xFFA78BFA), Color(0xFF1A0B3D), Color(0xFF3F2A78), Color(0xFFE9DDFF), Color(0xFF6D3FD6), Color(0xFFE9DDFF), Color(0xFF22005D))
    AccentColor.BLUE -> AccentPalette(Color(0xFF3B82F6), Color(0xFF6AA3FF), Color(0xFF001A3F), Color(0xFF1E3F73), Color(0xFFD8E2FF), Color(0xFF1F5FCC), Color(0xFFD8E2FF), Color(0xFF001A43))
    AccentColor.CYAN -> AccentPalette(Color(0xFF06B6D4), Color(0xFF3DD5EE), Color(0xFF00222A), Color(0xFF0E4A57), Color(0xFFC6F1FA), Color(0xFF00788C), Color(0xFFC6F1FA), Color(0xFF001F26))
    AccentColor.GREEN -> AccentPalette(Color(0xFF22C55E), Color(0xFF4ADE80), Color(0xFF00210D), Color(0xFF14532D), Color(0xFFC8F5D4), Color(0xFF15803D), Color(0xFFC8F5D4), Color(0xFF002110))
    AccentColor.YELLOW -> AccentPalette(Color(0xFFEAB308), Color(0xFFFACC15), Color(0xFF211A00), Color(0xFF5A4500), Color(0xFFFFEFB0), Color(0xFF8A6A00), Color(0xFFFFEFB0), Color(0xFF261A00))
}

private fun darkScheme(a: AccentPalette, oled: Boolean) = darkColorScheme(
    primary = a.darkPrimary,
    onPrimary = a.darkOnPrimary,
    primaryContainer = a.darkContainer,
    onPrimaryContainer = a.darkOnContainer,
    secondary = Color(0xFF9DB2D6),
    onSecondary = Color(0xFF0D1B33),
    secondaryContainer = Color(0xFF242F42),
    onSecondaryContainer = Color(0xFFD6E3FF),
    tertiary = WeekBColor,
    onTertiary = Color(0xFF1F0A33),
    background = if (oled) Color.Black else Color(0xFF0D0E12),
    onBackground = Color(0xFFECEDF2),
    surface = if (oled) Color.Black else Color(0xFF0D0E12),
    onSurface = Color(0xFFECEDF2),
    surfaceVariant = if (oled) Color(0xFF17191E) else Color(0xFF242730),
    onSurfaceVariant = Color(0xFFA9ADBA),
    surfaceContainerLowest = if (oled) Color.Black else Color(0xFF08090C),
    surfaceContainerLow = if (oled) Color(0xFF08090B) else Color(0xFF13151A),
    surfaceContainer = if (oled) Color(0xFF0E0F13) else Color(0xFF171920),
    surfaceContainerHigh = if (oled) Color(0xFF15171C) else Color(0xFF1E2129),
    surfaceContainerHighest = if (oled) Color(0xFF1D2026) else Color(0xFF272B35),
    surfaceBright = if (oled) Color(0xFF1D2026) else Color(0xFF30343F),
    surfaceDim = if (oled) Color.Black else Color(0xFF0D0E12),
    outline = Color(0xFF7C8090),
    outlineVariant = if (oled) Color(0xFF23262E) else Color(0xFF2C303B),
    scrim = Color.Black,
    error = MissedRed,
    onError = Color(0xFF2A0000),
)

private fun lightScheme(a: AccentPalette) = lightColorScheme(
    primary = a.lightPrimary,
    onPrimary = Color.White,
    primaryContainer = a.lightContainer,
    onPrimaryContainer = a.lightOnContainer,
    secondary = Color(0xFF465E8A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFE7F7),
    onSecondaryContainer = Color(0xFF14233F),
    tertiary = Color(0xFF8A45CC),
    background = Color(0xFFF4F5F8),
    onBackground = Color(0xFF15161B),
    surface = Color(0xFFF4F5F8),
    onSurface = Color(0xFF15161B),
    surfaceVariant = Color(0xFFE6E7EE),
    onSurfaceVariant = Color(0xFF575B68),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCFCFE),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF7F7FA),
    surfaceContainerHighest = Color(0xFFECEDF2),
    surfaceBright = Color.White,
    surfaceDim = Color(0xFFDEDFE6),
    outline = Color(0xFF858896),
    outlineVariant = Color(0xFFDCDDE5),
    error = Color(0xFFBA1A1A),
)

/** Coins généreux et cohérents : cartes à 22 dp, feuilles et dialogues à 28 dp, champs à 12 dp. */
private val IronShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

/** Décale la teinte d'une couleur (en degrés) en gardant sa saturation et sa luminosité. */
private fun Color.shiftHue(degrees: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(toArgb(), hsv)
    return Color.hsv(((hsv[0] + degrees) % 360f + 360f) % 360f, hsv[1], hsv[2], alpha)
}

/** Dégradé d'accent (boutons principaux, carte « séance en cours ») : il suit la couleur choisie dans les paramètres. */
@Composable
@ReadOnlyComposable
fun accentBrush(): Brush {
    val primary = MaterialTheme.colorScheme.primary
    return Brush.linearGradient(
        colors = listOf(primary.shiftHue(14f), primary, primary.shiftHue(-16f)),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )
}

@Composable
fun IronTrackTheme(theme: ThemePref, accent: AccentColor = AccentColor.ORANGE, oledBlack: Boolean = false, content: @Composable () -> Unit) {
    val dark = when (theme) {
        ThemePref.DARK -> true
        ThemePref.LIGHT -> false
        ThemePref.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = accent.palette()
    // Icônes de la barre d'état lisibles selon le thème de l'application (et non celui du téléphone).
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(
        colorScheme = if (dark) darkScheme(palette, oledBlack) else lightScheme(palette),
        typography = IronTypography,
        shapes = IronShapes,
        content = content,
    )
}
