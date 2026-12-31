package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.prefs.AccentColorPreset
import com.example.data.prefs.ThemeMode

fun contrastColorOn(background: Color): Color =
    if (background.luminance() > 0.45f) Color(0xFF1A1412) else Color(0xFFFFFFFF)

data class SacredNeonTokens(
    val isDark: Boolean,
    val isFlat: Boolean = false,
    val neonIntensity: Float,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val sacredGold: Color,
    val cardBorder: Color,
    val statusReady: Color,
    val cardGradTop: Color = Color(0xFF34235E),
    val cardGradMid: Color = Color(0xFF231744),
    val cardGradBot: Color = Color(0xFF160E2E),
    val cardBevelBottom: Color = Color(0xFF0C0618),
    val heroGradStart: Color = Color(0xFF311B5C),
    val heroGradMid: Color = Color(0xFF1D1138),
    val heroGradEnd: Color = Color(0xFF351366),
    val cardShadowTint: Color = Color(0xFF7B57A8)
)

val LocalSacredNeon = staticCompositionLocalOf {
    SacredNeonTokens(
        isDark = true,
        isFlat = false,
        neonIntensity = 0.78f,
        glowPrimary = NeonPurplePrimary,
        glowSecondary = NeonOrchidSecondary,
        sacredGold = SacredGoldAccentDark,
        cardBorder = DarkOutline,
        statusReady = StatusReadyGreenDark
    )
}

private val MorningDarkColorScheme = darkColorScheme(
    primary = NeonPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = NeonGlowSoft,
    onPrimaryContainer = DarkTextPrimary,
    secondary = NeonOrchidSecondary,
    onSecondary = Color(0xFF1A052D),
    secondaryContainer = Color(0xFF311650),
    onSecondaryContainer = DarkTextPrimary,
    tertiary = SacredGoldAccentDark,
    onTertiary = Color(0xFF291B00),
    background = AmoledBackground,
    onBackground = DarkTextPrimary,
    surface = AmoledSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = AmoledCard,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = AmoledBackground,
    surfaceContainerLow = AmoledSurface,
    surfaceContainer = AmoledCard,
    surfaceContainerHigh = AmoledCardElevated,
    surfaceContainerHighest = Color(0xFF35245E),
    outline = DarkOutline,
    outlineVariant = Color(0xFF2E1E4E),
    error = StatusErrorRose,
    onError = Color.White
)

private val MorningLightColorScheme = lightColorScheme(
    primary = LightNeonPrimary,
    onPrimary = Color.White,
    primaryContainer = LightNeonContainer,
    onPrimaryContainer = LightTextPrimary,
    secondary = LightNeonSecondary,
    onSecondary = Color.White,
    secondaryContainer = LavenderCardElevated,
    onSecondaryContainer = LightTextPrimary,
    tertiary = SacredGoldAccentLight,
    onTertiary = Color.White,
    background = LavenderBackground,
    onBackground = LightTextPrimary,
    surface = LavenderSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LavenderCard,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LavenderCard,
    surfaceContainerLow = LavenderSurface,
    surfaceContainer = LavenderCard,
    surfaceContainerHigh = LavenderCardElevated,
    surfaceContainerHighest = Color(0xFFE5D4FF),
    outline = LightOutline,
    outlineVariant = Color(0xFFE6D9FA),
    error = Color(0xFFB3264E),
    onError = Color.White
)

private val MorningFlatLightColorScheme = lightColorScheme(
    primary = Color(0xFF6B3FA0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE6F7),
    onPrimaryContainer = LightTextPrimary,
    secondary = Color(0xFF8B5CC2),
    onSecondary = Color.White,
    secondaryContainer = FlatPaperCardElevated,
    onSecondaryContainer = LightTextPrimary,
    tertiary = SacredGoldAccentLight,
    onTertiary = Color.White,
    background = FlatPaperBackground,
    onBackground = LightTextPrimary,
    surface = FlatPaperSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = FlatPaperCard,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = FlatPaperCard,
    surfaceContainerLow = FlatPaperSurface,
    surfaceContainer = FlatPaperCard,
    surfaceContainerHigh = FlatPaperCardElevated,
    surfaceContainerHighest = Color(0xFFE6DEEE),
    outline = FlatPaperOutline,
    outlineVariant = Color(0xFFECE6F2),
    error = Color(0xFFB3264E),
    onError = Color.White
)

private val MorningDawnGoldColorScheme = darkColorScheme(
    primary = DawnPrimary,
    onPrimary = Color(0xFF1F1606),
    primaryContainer = DawnContainer,
    onPrimaryContainer = DawnTextPrimary,
    secondary = DawnSecondary,
    onSecondary = Color(0xFF221A0B),
    secondaryContainer = DawnCardElevated,
    onSecondaryContainer = DawnTextPrimary,
    tertiary = DawnGold,
    onTertiary = Color(0xFF261C08),
    background = DawnBackground,
    onBackground = DawnTextPrimary,
    surface = DawnSurface,
    onSurface = DawnTextPrimary,
    surfaceVariant = DawnCard,
    onSurfaceVariant = DawnTextSecondary,
    surfaceContainerLowest = DawnBackground,
    surfaceContainerLow = DawnSurface,
    surfaceContainer = DawnCard,
    surfaceContainerHigh = DawnCardElevated,
    surfaceContainerHighest = Color(0xFF3E342B),
    outline = DawnOutline,
    outlineVariant = Color(0xFF382F26),
    error = StatusErrorRose,
    onError = Color.White
)

private val MorningSapphireColorScheme = darkColorScheme(
    primary = SapphirePrimary,
    onPrimary = Color(0xFF07162A),
    primaryContainer = SapphireContainer,
    onPrimaryContainer = SapphireTextPrimary,
    secondary = SapphireSecondary,
    onSecondary = Color(0xFF081A31),
    secondaryContainer = SapphireCardElevated,
    onSecondaryContainer = SapphireTextPrimary,
    tertiary = SapphireGold,
    onTertiary = Color(0xFF251A04),
    background = SapphireBackground,
    onBackground = SapphireTextPrimary,
    surface = SapphireSurface,
    onSurface = SapphireTextPrimary,
    surfaceVariant = SapphireCard,
    onSurfaceVariant = SapphireTextSecondary,
    surfaceContainerLowest = SapphireBackground,
    surfaceContainerLow = SapphireSurface,
    surfaceContainer = SapphireCard,
    surfaceContainerHigh = SapphireCardElevated,
    surfaceContainerHighest = Color(0xFF294168),
    outline = SapphireOutline,
    outlineVariant = Color(0xFF203452),
    error = StatusErrorRose,
    onError = Color.White
)

private val MorningOliveColorScheme = darkColorScheme(
    primary = OlivePrimary,
    onPrimary = Color(0xFF0D1B10),
    primaryContainer = OliveContainer,
    onPrimaryContainer = OliveTextPrimary,
    secondary = OliveSecondary,
    onSecondary = Color(0xFF132014),
    secondaryContainer = OliveCardElevated,
    onSecondaryContainer = OliveTextPrimary,
    tertiary = OliveGold,
    onTertiary = Color(0xFF231A07),
    background = OliveBackground,
    onBackground = OliveTextPrimary,
    surface = OliveSurface,
    onSurface = OliveTextPrimary,
    surfaceVariant = OliveCard,
    onSurfaceVariant = OliveTextSecondary,
    surfaceContainerLowest = OliveBackground,
    surfaceContainerLow = OliveSurface,
    surfaceContainer = OliveCard,
    surfaceContainerHigh = OliveCardElevated,
    surfaceContainerHighest = Color(0xFF34473A),
    outline = OliveOutline,
    outlineVariant = Color(0xFF253529),
    error = StatusErrorRose,
    onError = Color.White
)

private val MorningParchmentColorScheme = lightColorScheme(
    primary = ParchmentPrimary,
    onPrimary = Color.White,
    primaryContainer = ParchmentContainer,
    onPrimaryContainer = ParchmentTextPrimary,
    secondary = ParchmentSecondary,
    onSecondary = Color.White,
    secondaryContainer = ParchmentCardElevated,
    onSecondaryContainer = ParchmentTextPrimary,
    tertiary = ParchmentGold,
    onTertiary = Color.White,
    background = ParchmentBackground,
    onBackground = ParchmentTextPrimary,
    surface = ParchmentSurface,
    onSurface = ParchmentTextPrimary,
    surfaceVariant = ParchmentCard,
    onSurfaceVariant = ParchmentTextSecondary,
    surfaceContainerLowest = ParchmentCard,
    surfaceContainerLow = ParchmentSurface,
    surfaceContainer = ParchmentCard,
    surfaceContainerHigh = ParchmentCardElevated,
    surfaceContainerHighest = Color(0xFFE7D7BE),
    outline = ParchmentOutline,
    outlineVariant = Color(0xFFE3D5C0),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val MorningBurgundyColorScheme = darkColorScheme(
    primary = BurgundyPrimary,
    onPrimary = Color(0xFF2A0913),
    primaryContainer = BurgundyContainer,
    onPrimaryContainer = BurgundyTextPrimary,
    secondary = BurgundySecondary,
    onSecondary = Color(0xFF301018),
    secondaryContainer = BurgundyCardElevated,
    onSecondaryContainer = BurgundyTextPrimary,
    tertiary = BurgundyGold,
    onTertiary = Color(0xFF261A05),
    background = BurgundyBackground,
    onBackground = BurgundyTextPrimary,
    surface = BurgundySurface,
    onSurface = BurgundyTextPrimary,
    surfaceVariant = BurgundyCard,
    onSurfaceVariant = BurgundyTextSecondary,
    surfaceContainerLowest = BurgundyBackground,
    surfaceContainerLow = BurgundySurface,
    surfaceContainer = BurgundyCard,
    surfaceContainerHigh = BurgundyCardElevated,
    surfaceContainerHighest = Color(0xFF4C2532),
    outline = BurgundyOutline,
    outlineVariant = Color(0xFF3B1B26),
    error = StatusErrorRose,
    onError = Color.White
)

private val MorningMistColorScheme = lightColorScheme(
    primary = MistPrimary,
    onPrimary = Color.White,
    primaryContainer = MistContainer,
    onPrimaryContainer = MistTextPrimary,
    secondary = MistSecondary,
    onSecondary = Color.White,
    secondaryContainer = MistCardElevated,
    onSecondaryContainer = MistTextPrimary,
    tertiary = MistGold,
    onTertiary = Color.White,
    background = MistBackground,
    onBackground = MistTextPrimary,
    surface = MistSurface,
    onSurface = MistTextPrimary,
    surfaceVariant = MistCard,
    onSurfaceVariant = MistTextSecondary,
    surfaceContainerLowest = MistCard,
    surfaceContainerLow = MistSurface,
    surfaceContainer = MistCard,
    surfaceContainerHigh = MistCardElevated,
    surfaceContainerHighest = Color(0xFFD3DFEA),
    outline = MistOutline,
    outlineVariant = Color(0xFFD5E1EC),
    error = Color(0xFFB3264E),
    onError = Color.White
)

fun accentPresetSwatch(preset: AccentColorPreset, isDark: Boolean): Color? = when (preset) {
    AccentColorPreset.DEFAULT -> null
    AccentColorPreset.GOLD -> if (isDark) Color(0xFFE8B84B) else Color(0xFFA66F0D)
    AccentColorPreset.AMETHYST -> if (isDark) Color(0xFFB86BFF) else Color(0xFF6F2DBD)
    AccentColorPreset.SAPPHIRE -> if (isDark) Color(0xFF5BA4F5) else Color(0xFF1F5FA6)
    AccentColorPreset.EMERALD -> if (isDark) Color(0xFF5AC48A) else Color(0xFF1C7A4B)
    AccentColorPreset.BURGUNDY -> if (isDark) Color(0xFFD96B84) else Color(0xFF8C2D45)
    AccentColorPreset.ROSE -> if (isDark) Color(0xFFF08CA8) else Color(0xFFA63D62)
    AccentColorPreset.AMBER -> if (isDark) Color(0xFFF29E4C) else Color(0xFFBA5B0A)
}

private val MorningShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MorningBibleTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentColorPreset: AccentColorPreset = AccentColorPreset.DEFAULT,
    neonIntensity: Float = 0.78f,
    content: @Composable () -> Unit
) {
    val isDark = themeMode != ThemeMode.LIGHT &&
        themeMode != ThemeMode.SYSTEM &&
        themeMode != ThemeMode.WARM_PARCHMENT &&
        themeMode != ThemeMode.MIST_SLATE
    val isFlat = themeMode == ThemeMode.SYSTEM

    val baseScheme = when (themeMode) {
        ThemeMode.SYSTEM -> MorningFlatLightColorScheme
        ThemeMode.DARK -> MorningDarkColorScheme
        ThemeMode.LIGHT -> MorningLightColorScheme
        ThemeMode.DAWN_GOLD -> MorningDawnGoldColorScheme
        ThemeMode.HEAVENLY_SAPPHIRE -> MorningSapphireColorScheme
        ThemeMode.OLIVE_GROVE -> MorningOliveColorScheme
        ThemeMode.WARM_PARCHMENT -> MorningParchmentColorScheme
        ThemeMode.ROYAL_BURGUNDY -> MorningBurgundyColorScheme
        ThemeMode.MIST_SLATE -> MorningMistColorScheme
    }

    val overridePrimary = accentPresetSwatch(accentColorPreset, isDark)
    val colorScheme = if (overridePrimary != null) {
        val overrideContainer = overridePrimary.copy(alpha = if (isDark) 0.24f else 0.16f)
        baseScheme.copy(
            primary = overridePrimary,
            onPrimary = contrastColorOn(overridePrimary),
            primaryContainer = androidx.compose.ui.graphics.lerp(baseScheme.surfaceContainer, overridePrimary, if (isDark) 0.28f else 0.18f),
            onPrimaryContainer = if (isDark) baseScheme.onSurface else baseScheme.onSurface,
            secondary = androidx.compose.ui.graphics.lerp(overridePrimary, if (isDark) Color.White else baseScheme.tertiary, 0.26f),
            outline = androidx.compose.ui.graphics.lerp(baseScheme.outline, overridePrimary, 0.22f)
        )
    } else {
        baseScheme
    }

    val clampedNeon = if (isFlat) (neonIntensity * 0.35f).coerceIn(0f, 1f) else neonIntensity.coerceIn(0f, 1f)
    val activePrimary = colorScheme.primary
    val activeSecondary = colorScheme.secondary

    val baseTokens = when (themeMode) {
        ThemeMode.DAWN_GOLD -> SacredNeonTokens(
            isDark = true,
            isFlat = false,
            neonIntensity = (clampedNeon * 0.65f).coerceIn(0f, 1f),
            glowPrimary = activePrimary.copy(alpha = 0.16f + 0.44f * clampedNeon),
            glowSecondary = activeSecondary.copy(alpha = 0.12f + 0.36f * clampedNeon),
            sacredGold = DawnGold,
            cardBorder = activePrimary.copy(alpha = 0.18f + 0.28f * clampedNeon),
            statusReady = StatusReadyGreenDark,
            cardGradTop = Color(0xFF332B23),
            cardGradMid = Color(0xFF26201B),
            cardGradBot = Color(0xFF1A1511),
            cardBevelBottom = Color(0xFF0E0B08),
            heroGradStart = Color(0xFF3B2E1E),
            heroGradMid = Color(0xFF241D17),
            heroGradEnd = Color(0xFF35281B),
            cardShadowTint = Color(0xFF0C0906)
        )
        ThemeMode.HEAVENLY_SAPPHIRE -> SacredNeonTokens(
            isDark = true,
            isFlat = false,
            neonIntensity = (clampedNeon * 0.72f).coerceIn(0f, 1f),
            glowPrimary = activePrimary.copy(alpha = 0.16f + 0.48f * clampedNeon),
            glowSecondary = activeSecondary.copy(alpha = 0.12f + 0.38f * clampedNeon),
            sacredGold = SapphireGold,
            cardBorder = activePrimary.copy(alpha = 0.18f + 0.30f * clampedNeon),
            statusReady = StatusReadyGreenDark,
            cardGradTop = Color(0xFF203658),
            cardGradMid = Color(0xFF162640),
            cardGradBot = Color(0xFF0E192B),
            cardBevelBottom = Color(0xFF060D17),
            heroGradStart = Color(0xFF1D3B66),
            heroGradMid = Color(0xFF11213A),
            heroGradEnd = Color(0xFF1C3559),
            cardShadowTint = Color(0xFF050B14)
        )
        ThemeMode.OLIVE_GROVE -> SacredNeonTokens(
            isDark = true,
            isFlat = false,
            neonIntensity = (clampedNeon * 0.62f).coerceIn(0f, 1f),
            glowPrimary = activePrimary.copy(alpha = 0.16f + 0.42f * clampedNeon),
            glowSecondary = activeSecondary.copy(alpha = 0.12f + 0.34f * clampedNeon),
            sacredGold = OliveGold,
            cardBorder = activePrimary.copy(alpha = 0.18f + 0.28f * clampedNeon),
            statusReady = StatusReadyGreenDark,
            cardGradTop = Color(0xFF2A3A2F),
            cardGradMid = Color(0xFF1F2B23),
            cardGradBot = Color(0xFF141D17),
            cardBevelBottom = Color(0xFF090E0A),
            heroGradStart = Color(0xFF2A4030),
            heroGradMid = Color(0xFF18241C),
            heroGradEnd = Color(0xFF25392B),
            cardShadowTint = Color(0xFF080D09)
        )
        ThemeMode.WARM_PARCHMENT -> SacredNeonTokens(
            isDark = false,
            isFlat = false,
            neonIntensity = (clampedNeon * 0.55f).coerceIn(0f, 1f),
            glowPrimary = activePrimary.copy(alpha = 0.12f + 0.26f * clampedNeon),
            glowSecondary = activeSecondary.copy(alpha = 0.10f + 0.22f * clampedNeon),
            sacredGold = ParchmentGold,
            cardBorder = activePrimary.copy(alpha = 0.16f + 0.20f * clampedNeon),
            statusReady = StatusReadyGreenLight,
            cardGradTop = Color(0xFFFFFDF9),
            cardGradMid = Color(0xFFFAF3E6),
            cardGradBot = Color(0xFFF0E4CF),
            cardBevelBottom = Color(0xFFCBB697),
            heroGradStart = Color(0xFFFBF3E4),
            heroGradMid = Color(0xFFFFFCF6),
            heroGradEnd = Color(0xFFEEDCC3),
            cardShadowTint = Color(0xFF8C7355)
        )
        ThemeMode.ROYAL_BURGUNDY -> SacredNeonTokens(
            isDark = true,
            isFlat = false,
            neonIntensity = (clampedNeon * 0.70f).coerceIn(0f, 1f),
            glowPrimary = activePrimary.copy(alpha = 0.16f + 0.44f * clampedNeon),
            glowSecondary = activeSecondary.copy(alpha = 0.12f + 0.34f * clampedNeon),
            sacredGold = BurgundyGold,
            cardBorder = activePrimary.copy(alpha = 0.18f + 0.30f * clampedNeon),
            statusReady = StatusReadyGreenDark,
            cardGradTop = Color(0xFF3A1C26),
            cardGradMid = Color(0xFF2B151D),
            cardGradBot = Color(0xFF1C0D12),
            cardBevelBottom = Color(0xFF0E0508),
            heroGradStart = Color(0xFF471E2C),
            heroGradMid = Color(0xFF241017),
            heroGradEnd = Color(0xFF3B1926),
            cardShadowTint = Color(0xFF100408)
        )
        ThemeMode.MIST_SLATE -> SacredNeonTokens(
            isDark = false,
            isFlat = false,
            neonIntensity = (clampedNeon * 0.58f).coerceIn(0f, 1f),
            glowPrimary = activePrimary.copy(alpha = 0.12f + 0.28f * clampedNeon),
            glowSecondary = activeSecondary.copy(alpha = 0.10f + 0.24f * clampedNeon),
            sacredGold = MistGold,
            cardBorder = activePrimary.copy(alpha = 0.16f + 0.22f * clampedNeon),
            statusReady = StatusReadyGreenLight,
            cardGradTop = Color(0xFFFFFFFF),
            cardGradMid = Color(0xFFF6FAFD),
            cardGradBot = Color(0xFFE5EEF6),
            cardBevelBottom = Color(0xFF9EB5CA),
            heroGradStart = Color(0xFFEBF3FA),
            heroGradMid = Color(0xFFFFFFFF),
            heroGradEnd = Color(0xFFD7E6F4),
            cardShadowTint = Color(0xFF5A7996)
        )
        ThemeMode.LIGHT -> SacredNeonTokens(
            isDark = false,
            isFlat = false,
            neonIntensity = clampedNeon,
            glowPrimary = activePrimary.copy(alpha = 0.18f + 0.65f * clampedNeon),
            glowSecondary = activeSecondary.copy(alpha = 0.12f + 0.5f * clampedNeon),
            sacredGold = SacredGoldAccentLight,
            cardBorder = activePrimary.copy(alpha = 0.12f + 0.24f * clampedNeon),
            statusReady = StatusReadyGreenLight,
            cardGradTop = Color(0xFFFFFFFF),
            cardGradMid = Color(0xFFFAF6FF),
            cardGradBot = Color(0xFFE9DCFB),
            cardBevelBottom = Color(0xFF9C7BCC),
            heroGradStart = Color(0xFFF3EAFF),
            heroGradMid = Color(0xFFFFFFFF),
            heroGradEnd = Color(0xFFE7D3FF),
            cardShadowTint = Color(0xFF7B57A8)
        )
        ThemeMode.SYSTEM -> SacredNeonTokens(
            isDark = false,
            isFlat = true,
            neonIntensity = clampedNeon,
            glowPrimary = activePrimary.copy(alpha = 0.14f),
            glowSecondary = activeSecondary.copy(alpha = 0.12f),
            sacredGold = SacredGoldAccentLight,
            cardBorder = FlatPaperOutline,
            statusReady = StatusReadyGreenLight,
            cardShadowTint = Color(0xFF8B8494)
        )
        ThemeMode.DARK -> SacredNeonTokens(
            isDark = true,
            isFlat = false,
            neonIntensity = clampedNeon,
            glowPrimary = activePrimary.copy(alpha = 0.18f + 0.65f * clampedNeon),
            glowSecondary = activeSecondary.copy(alpha = 0.12f + 0.5f * clampedNeon),
            sacredGold = SacredGoldAccentDark,
            cardBorder = activePrimary.copy(alpha = 0.18f + 0.38f * clampedNeon),
            statusReady = StatusReadyGreenDark,
            cardShadowTint = Color(0xFF0C0618)
        )
    }
    val sacredTokens = baseTokens

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalSacredNeon provides sacredTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MorningBibleTypography,
            shapes = MorningShapes,
            content = content
        )
    }
}

