package com.willmedina.julius.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.willmedina.julius.data.local.ThemeMode

@Immutable
data class JuliusSemanticColors(
    val income: Color,
    val incomeSoft: Color,
    val expense: Color,
    val expenseSoft: Color,
    val transfer: Color,
    val transferSoft: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val champagne: Color = ChampagneGold,
    val champagneLight: Color = ChampagneLight,
    val champagneDeep: Color = ChampagneDeep,
    val hairline: Color = ObsidianHairline,
    val isDark: Boolean = true
)

private val LightSemanticColors = JuliusSemanticColors(
    income = IncomeGreen,
    incomeSoft = IncomeGreenSoft,
    expense = ExpenseCoral,
    expenseSoft = ExpenseCoralSoft,
    transfer = TransferBlue,
    transferSoft = TransferBlueSoft,
    warning = ChampagneBronze,
    warningContainer = JuliusAmberContainer,
    onWarningContainer = OnJuliusAmberContainer,
    champagne = ChampagneBronze,
    champagneLight = ChampagneGold,
    champagneDeep = Color(0xFF6B4E1B),
    hairline = PorcelainHairline,
    isDark = false
)

private val DarkSemanticColors = JuliusSemanticColors(
    income = DarkIncomeGreen,
    incomeSoft = DarkIncomeGreenSoft,
    expense = DarkExpenseCoral,
    expenseSoft = DarkExpenseCoralSoft,
    transfer = DarkTransferBlue,
    transferSoft = DarkTransferBlueSoft,
    warning = ChampagneGold,
    warningContainer = DarkAmberContainer,
    onWarningContainer = DarkOnAmberContainer,
    champagne = ChampagneGold,
    champagneLight = ChampagneLight,
    champagneDeep = ChampagneDeep,
    hairline = ObsidianHairline,
    isDark = true
)

val LocalJuliusColors = staticCompositionLocalOf { DarkSemanticColors }
val LocalHideAmounts = compositionLocalOf { false }

private val JuliusLightColorScheme = lightColorScheme(
    primary = ChampagneBronze,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = SlateInk,
    onSecondary = Color.White,
    secondaryContainer = PorcelainSurfaceVariant,
    onSecondaryContainer = SlateInk,
    tertiary = ChampagneGold,
    onTertiary = Color(0xFF1A1408),
    tertiaryContainer = JuliusAmberContainer,
    onTertiaryContainer = OnJuliusAmberContainer,
    background = PorcelainBg,
    onBackground = SlateInk,
    surface = PorcelainSurface,
    onSurface = SlateInk,
    surfaceVariant = PorcelainSurfaceVariant,
    onSurfaceVariant = SlateSecondary,
    surfaceContainerLowest = PorcelainSurface,
    surfaceContainerLow = Color(0xFFFAFBFD),
    surfaceContainer = Color(0xFFF1F3F8),
    surfaceContainerHigh = Color(0xFFE8ECF4),
    outline = PorcelainOutline,
    outlineVariant = PorcelainHairline,
    error = ExpenseCoral,
    onError = Color.White,
    errorContainer = ExpenseCoralSoft,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val JuliusDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = DarkOnEmerald,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkOnEmeraldContainer,
    secondary = ChampagneLight,
    onSecondary = DarkOnEmerald,
    secondaryContainer = ObsidianSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = ChampagneLight,
    onTertiary = Color(0xFF1F180A),
    tertiaryContainer = DarkAmberContainer,
    onTertiaryContainer = DarkOnAmberContainer,
    background = ObsidianBg,
    onBackground = DarkTextPrimary,
    surface = ObsidianSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = Color(0xFF07090C),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = Color(0xFF202736),
    outline = ObsidianHairline,
    outlineVariant = ObsidianHairlineSubtle,
    error = DarkExpenseCoral,
    onError = Color(0xFF3A0C0F),
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer
)

val JuliusShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun shouldUseDarkTheme(themeMode: ThemeMode): Boolean = when (themeMode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun JuliusTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    hideAmounts: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = shouldUseDarkTheme(themeMode)
    val colorScheme = if (darkTheme) JuliusDarkColorScheme else JuliusLightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(
        LocalJuliusColors provides semanticColors,
        LocalHideAmounts provides hideAmounts
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JuliusTypography,
            shapes = JuliusShapes,
            content = content
        )
    }
}
