package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class AppSemanticColors(
    val goldAccent: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val positive: Color,
    val positiveContainer: Color,
    val onPositiveContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val isDark: Boolean
)

val LocalAppSemanticColors = staticCompositionLocalOf {
    AppSemanticColors(
        goldAccent = Color(0xFFFFD666),
        goldContainer = Color(0xFF2C2312),
        onGoldContainer = Color(0xFFFFE6A3),
        positive = Color(0xFF4ADE80),
        positiveContainer = Color(0xFF132A1C),
        onPositiveContainer = Color(0xFFB7F7CC),
        warning = Color(0xFFFBBF24),
        warningContainer = Color(0xFF2D2211),
        onWarningContainer = Color(0xFFFDE68A),
        dangerContainer = Color(0xFF34181A),
        onDangerContainer = Color(0xFFFFC9C9),
        isDark = true
    )
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(
    themeMode: String = "dark",
    accentPalette: String = "crimson_gold",
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDarkTheme) {
        val (primary, secondary, tertiary) = when (accentPalette) {
            "jade_bamboo" -> Triple(JadePrimaryDark, JadeSecondaryDark, JadeTertiaryDark)
            "indigo_moon" -> Triple(IndigoPrimaryDark, IndigoSecondaryDark, IndigoTertiaryDark)
            "royal_lotus" -> Triple(LotusPrimaryDark, LotusSecondaryDark, LotusTertiaryDark)
            else -> Triple(CrimsonPrimaryDark, CrimsonSecondaryDark, CrimsonTertiaryDark)
        }
        val primaryContainerColor = when (accentPalette) {
            "jade_bamboo" -> Color(0xFF142B22)
            "indigo_moon" -> Color(0xFF182240)
            "royal_lotus" -> Color(0xFF301627)
            else -> Color(0xFF33151B)
        }
        val onPrimaryContainerColor = when (accentPalette) {
            "jade_bamboo" -> Color(0xFFD5F9E9)
            "indigo_moon" -> Color(0xFFDDE3FF)
            "royal_lotus" -> Color(0xFFFFDCEB)
            else -> Color(0xFFFFE5E7)
        }
        darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF1A0D10),
            primaryContainer = primaryContainerColor,
            onPrimaryContainer = onPrimaryContainerColor,
            secondary = secondary,
            onSecondary = Color(0xFF1C1606),
            secondaryContainer = Color(0xFF2B2212),
            onSecondaryContainer = Color(0xFFFFE6A3),
            tertiary = tertiary,
            background = OledDarkBackground,
            onBackground = Color(0xFFF5F1E8),
            surface = OledDarkSurface,
            onSurface = Color(0xFFF5F1E8),
            surfaceVariant = OledDarkSurfaceVariant,
            onSurfaceVariant = Color(0xFFBCC2D1),
            outline = OledDarkOutline,
            outlineVariant = OledDarkOutlineVariant,
            error = Color(0xFFFF8A8A),
            errorContainer = Color(0xFF38171A),
            onErrorContainer = Color(0xFFFFD6D6)
        )
    } else {
        val (primary, secondary, tertiary) = when (accentPalette) {
            "jade_bamboo" -> Triple(JadePrimaryLight, JadeSecondaryLight, JadeTertiaryLight)
            "indigo_moon" -> Triple(IndigoPrimaryLight, IndigoSecondaryLight, IndigoTertiaryLight)
            "royal_lotus" -> Triple(LotusPrimaryLight, LotusSecondaryLight, LotusTertiaryLight)
            else -> Triple(CrimsonPrimaryLight, CrimsonSecondaryLight, CrimsonTertiaryLight)
        }
        val primaryContainerColor = when (accentPalette) {
            "jade_bamboo" -> Color(0xFFDEF2E8)
            "indigo_moon" -> Color(0xFFE1E6FA)
            "royal_lotus" -> Color(0xFFFBE2ED)
            else -> Color(0xFFFCE6E7)
        }
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primaryContainerColor,
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFFFF2CF),
            onSecondaryContainer = Color(0xFF5A3E00),
            tertiary = tertiary,
            background = RicePaperBackground,
            onBackground = Color(0xFF1C1814),
            surface = RicePaperSurface,
            onSurface = Color(0xFF1C1814),
            surfaceVariant = RicePaperSurfaceVariant,
            onSurfaceVariant = Color(0xFF5A5247),
            outline = RicePaperOutline,
            outlineVariant = RicePaperOutlineVariant,
            error = Color(0xFFBA1A1A),
            errorContainer = Color(0xFFFFEBEE),
            onErrorContainer = Color(0xFF7D1014)
        )
    }

    val semanticColors = if (useDarkTheme) {
        AppSemanticColors(
            goldAccent = Color(0xFFFFD666),
            goldContainer = Color(0xFF2C2312),
            onGoldContainer = Color(0xFFFFE6A3),
            positive = Color(0xFF4ADE80),
            positiveContainer = Color(0xFF132A1C),
            onPositiveContainer = Color(0xFFB7F7CC),
            warning = Color(0xFFFBBF24),
            warningContainer = Color(0xFF2D2211),
            onWarningContainer = Color(0xFFFDE68A),
            dangerContainer = Color(0xFF34181A),
            onDangerContainer = Color(0xFFFFC9C9),
            isDark = true
        )
    } else {
        AppSemanticColors(
            goldAccent = Color(0xFFA67300),
            goldContainer = Color(0xFFFFF3CC),
            onGoldContainer = Color(0xFF5E4100),
            positive = Color(0xFF1B7A43),
            positiveContainer = Color(0xFFE5F6EC),
            onPositiveContainer = Color(0xFF12542D),
            warning = Color(0xFFA36200),
            warningContainer = Color(0xFFFFF3DC),
            onWarningContainer = Color(0xFF6B3E00),
            dangerContainer = Color(0xFFFFEBEE),
            onDangerContainer = Color(0xFF8C1D18),
            isDark = false
        )
    }

    CompositionLocalProvider(LocalAppSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
