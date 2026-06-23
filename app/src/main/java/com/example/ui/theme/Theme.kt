package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.example.data.model.UserProfile

// Let's define the ColorSchemes for all customizable palettes:

// 1. COSMIC DARK (Sleek Slate with Violet Neon)
val CosmicDark = darkColorScheme(
    primary = Color(0xFFBA8DF3),
    onPrimary = Color(0xFF120E1E),
    primaryContainer = Color(0xFF4A2B78),
    onPrimaryContainer = Color(0xFFE9DDFF),
    secondary = Color(0xFFA364F7),
    onSecondary = Color(0xFF1E103E),
    secondaryContainer = Color(0xFF2D1656),
    background = Color(0xFF0F1015),
    onBackground = Color(0xFFECEEF4),
    surface = Color(0xFF171921),
    onSurface = Color(0xFFECEEF4),
    surfaceVariant = Color(0xFF262936),
    onSurfaceVariant = Color(0xFFC4C6D0),
    outline = Color(0xFF8E9099)
)

// 2. NORDIC MINT (Light Fresh Scandinavian Minimalist)
val NordicMint = lightColorScheme(
    primary = Color(0xFF00796B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF004D40),
    secondary = Color(0xFF009688),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0F2F1),
    background = Color(0xFFF4F7F6),
    onBackground = Color(0xFF212529),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF212529),
    surfaceVariant = Color(0xFFECEFF1),
    onSurfaceVariant = Color(0xFF455A64),
    outline = Color(0xFF78909C)
)

// 3. SUNSET GOLD (Sophisticated Dark Amber)
val SunsetGold = darkColorScheme(
    primary = Color(0xFFFFB300),
    onPrimary = Color(0xFF2D1F00),
    primaryContainer = Color(0xFF5D4037),
    onPrimaryContainer = Color(0xFFFFECB3),
    secondary = Color(0xFFFF6D00),
    onSecondary = Color(0xFF3E1A00),
    secondaryContainer = Color(0xFF4E342E),
    background = Color(0xFF12100E),
    onBackground = Color(0xFFEEE5DD),
    surface = Color(0xFF1E1A17),
    onSurface = Color(0xFFEEE5DD),
    surfaceVariant = Color(0xFF2F2825),
    onSurfaceVariant = Color(0xFFD7CCC8),
    outline = Color(0xFF8D6E63)
)

// 4. RETRO TERMINAL (Brutalist Matrix Neon)
val RetroTerminal = darkColorScheme(
    primary = Color(0xFF39FF14), // Cyber Green
    onPrimary = Color(0xFF001F00),
    primaryContainer = Color(0xFF003F00),
    onPrimaryContainer = Color(0xFF7FFF7F),
    secondary = Color(0xFF00D2FF), // Neon Blue
    onSecondary = Color(0xFF001F2F),
    secondaryContainer = Color(0xFF002200),
    background = Color(0xFF050505),
    onBackground = Color(0xFF00FF00), // Matrix text
    surface = Color(0xFF101010),
    onSurface = Color(0xFF00FF00),
    surfaceVariant = Color(0xFF181818),
    onSurfaceVariant = Color(0xFF39FF14),
    outline = Color(0xFF39FF14)
)

// 5. ROSE SAKURA (Light Cherry Blossom Minimalist)
val RoseSakura = lightColorScheme(
    primary = Color(0xFFD81B60),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF8BBD0),
    onPrimaryContainer = Color(0xFF880E4F),
    secondary = Color(0xFFE91E63),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFCE4EC),
    background = Color(0xFFFFF6F8),
    onBackground = Color(0xFF372A2F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF372A2F),
    surfaceVariant = Color(0xFFFCE4EC),
    onSurfaceVariant = Color(0xFF5C474D),
    outline = Color(0xFFD81B60)
)

// 6. SLEEK INTERFACE (High-Fidelity Modern light theme)
val SleekInterface = lightColorScheme(
    primary = Color(0xFF005FB8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE9FF),
    onPrimaryContainer = Color(0xFF003E92),
    secondary = Color(0xFF4F46E5),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEEF2FF),
    onSecondaryContainer = Color(0xFF312E81),
    background = Color(0xFFF7F9FC),
    onBackground = Color(0xFF1B1B1F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1B1F),
    surfaceVariant = Color(0xFFE2E8F0), // slate-200
    onSurfaceVariant = Color(0xFF475569), // slate-600
    outline = Color(0xFF94A3B8) // slate-400
)

@Composable
fun MyApplicationTheme(
    profile: UserProfile = UserProfile(),
    content: @Composable () -> Unit,
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = remember(profile.themeMode, isSystemDark) {
        when (profile.themeMode) {
            "LIGHT" -> false
            "DARK" -> true
            else -> isSystemDark
        }
    }

    val colorScheme = remember(
        isDark,
        profile.lightThemeColorHex,
        profile.darkThemeColorHex,
        profile.pureBlack
    ) {
        if (isDark) {
            val prim = try { Color(android.graphics.Color.parseColor(profile.darkThemeColorHex)) } catch (e: Exception) { Color(0xFFBA8DF3) }
            val sec = prim.copy(alpha = 0.85f)
            val bg = if (profile.pureBlack) Color(0xFF000000) else Color(0xFF0F1015)
            val surf = if (profile.pureBlack) Color(0xFF101010) else Color(0xFF171921)
            val surfVariant = if (profile.pureBlack) Color(0xFF1A1A1A) else Color(0xFF262936)
            val onSurf = Color(0xFFECEEF4)
            val onPrim = Color.White
            val onSec = Color.White

            darkColorScheme(
                primary = prim,
                onPrimary = onPrim,
                primaryContainer = prim.copy(alpha = 0.2f),
                onPrimaryContainer = prim,
                secondary = sec,
                onSecondary = onSec,
                secondaryContainer = sec.copy(alpha = 0.15f),
                onSecondaryContainer = sec,
                background = bg,
                onBackground = onSurf,
                surface = surf,
                onSurface = onSurf,
                surfaceVariant = surfVariant,
                onSurfaceVariant = Color(0xFFC4C6D0),
                outline = Color(0xFF8E9099)
            )
        } else {
            val prim = try { Color(android.graphics.Color.parseColor(profile.lightThemeColorHex)) } catch (e: Exception) { Color(0xFF005FB8) }
            val sec = prim.copy(alpha = 0.85f)
            val bg = Color(0xFFF7F9FC)
            val surf = Color(0xFFFFFFFF)
            val onSurf = Color(0xFF1B1B1F)
            val onPrim = Color.White
            val onSec = Color.White

            lightColorScheme(
                primary = prim,
                onPrimary = onPrim,
                primaryContainer = prim.copy(alpha = 0.12f),
                onPrimaryContainer = prim,
                secondary = sec,
                onSecondary = onSec,
                secondaryContainer = sec.copy(alpha = 0.1f),
                onSecondaryContainer = sec,
                background = bg,
                onBackground = onSurf,
                surface = surf,
                onSurface = onSurf,
                surfaceVariant = Color(0xFFE2E8F0),
                onSurfaceVariant = Color(0xFF475569),
                outline = Color(0xFF94A3B8)
            )
        }
    }

    val currentDensity = androidx.compose.ui.platform.LocalDensity.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp

    val scaleFactor = remember(screenWidth) {
        if (screenWidth < 460) {
            // Scale smoothly so 380dp gets a comfortable ~12% increase in readability/size ratio
            1f + (460f - screenWidth) * 0.0015f
        } else {
            1f
        }
    }

    val customDensity = remember(currentDensity, scaleFactor) {
        object : androidx.compose.ui.unit.Density {
            override val density: Float
                get() = currentDensity.density * scaleFactor
            override val fontScale: Float
                get() = currentDensity.fontScale * scaleFactor
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides customDensity,
            content = content
        )
    }
}
