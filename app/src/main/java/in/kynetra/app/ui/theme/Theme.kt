package `in`.kynetra.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Kynetra Brand Colors
val KynetraBlue = Color(0xFF24449A)
val KynetraLightBlue = Color(0xF0F2F5)
val KynetraDarkBg = Color(0xFF141B27)
val KynetraDarkSurface = Color(0xFF202A3B)
val KynetraInkLight = Color(0xFF192332)
val KynetraInkDark = Color(0xFFEDF2FB)
val KynetraMutedLight = Color(0xFF53647C)
val KynetraMutedDark = Color(0xFFB2C0D4)
val KynetraLineLight = Color(0xFFD6DDE7)
val KynetraLineDark = Color(0xFF41516B)
val KynetraWarningLight = Color(0xFFFFF0D5)
val KynetraWarningDark = Color(0xFF42311D)
val KynetraWarnTextLight = Color(0xFF854600)
val KynetraWarnTextDark = Color(0xFFFFBF69)
val KynetraLinkLight = Color(0xFF24449A)
val KynetraLinkDark = Color(0xFFA8C1FF)

@Composable
fun KynetraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) darkColorScheme else lightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

val lightColorScheme = lightColorScheme(
    primary = KynetraBlue,
    secondary = KynetraMutedLight,
    background = KynetraLightBg,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = KynetraInkLight,
    onSurface = KynetraInkLight,
    error = Color(0xFFB3261E),
    onError = Color.White
)

val darkColorScheme = darkColorScheme(
    primary = KynetraLinkDark,
    secondary = KynetraMutedDark,
    background = KynetraDarkBg,
    surface = KynetraDarkSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = KynetraInkDark,
    onSurface = KynetraInkDark,
    error = Color(0xFFCF6679),
    onError = Color.Black
)

val Typography = Typography(
    titleLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Default),
    titleMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Default),
    bodyLarge = TextStyle(fontSize = 17.sp, fontFamily = FontFamily.Default),
    bodyMedium = TextStyle(fontSize = 15.sp, fontFamily = FontFamily.Default),
    bodySmall = TextStyle(fontSize = 14.sp, fontFamily = FontFamily.Default),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Default),
    labelMedium = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Default),
    labelSmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, fontFamily = FontFamily.Default)
)
