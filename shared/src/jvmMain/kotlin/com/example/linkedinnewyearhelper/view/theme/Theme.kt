package com.example.linkedinnewyearhelper.view.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.unit.dp

// colour roles from _bmad-output/ux-quick-v2-redesign/DESIGN.md
private val Light = lightColorScheme(
    primary = Color(0xFF00696B), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF9CF1F0), onPrimaryContainer = Color(0xFF004F51),
    secondary = Color(0xFF4A6363), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCE8E7), onSecondaryContainer = Color(0xFF2F4A4A),
    tertiary = Color(0xFF7C5800), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDEA6), onTertiaryContainer = Color(0xFF5E4200),
    error = Color(0xFFBA1A1A), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFF8FAFB), onBackground = Color(0xFF191C1E),
    surface = Color(0xFFF8FAFB), onSurface = Color(0xFF191C1E), onSurfaceVariant = Color(0xFF41484D),
    outline = Color(0xFF71787E), outlineVariant = Color(0xFFC1C7CE),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF2F4F6),
    surfaceContainer = Color(0xFFECEEF1), surfaceContainerHigh = Color(0xFFE6E8EB),
    surfaceContainerHighest = Color(0xFFE0E3E6),
    inverseSurface = Color(0xFF2E3133), inverseOnSurface = Color(0xFFEFF1F3), inversePrimary = Color(0xFF80D5D4),
    scrim = Color(0xFF000000),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF80D5D4), onPrimary = Color(0xFF003737),
    primaryContainer = Color(0xFF004F51), onPrimaryContainer = Color(0xFF9CF1F0),
    secondary = Color(0xFFB0CCCB), onSecondary = Color(0xFF1B3534),
    secondaryContainer = Color(0xFF324B4B), onSecondaryContainer = Color(0xFFCCE8E7),
    tertiary = Color(0xFFF0BF5C), onTertiary = Color(0xFF412D00),
    tertiaryContainer = Color(0xFF5E4200), onTertiaryContainer = Color(0xFFFFDEA6),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF101416), onBackground = Color(0xFFE0E3E6),
    surface = Color(0xFF101416), onSurface = Color(0xFFE0E3E6), onSurfaceVariant = Color(0xFFC1C7CE),
    outline = Color(0xFF8B9198), outlineVariant = Color(0xFF41484D),
    surfaceContainerLowest = Color(0xFF0B0F11), surfaceContainerLow = Color(0xFF191C1E),
    surfaceContainer = Color(0xFF1D2022), surfaceContainerHigh = Color(0xFF272A2D),
    surfaceContainerHighest = Color(0xFF323538),
    inverseSurface = Color(0xFFE0E3E6), inverseOnSurface = Color(0xFF2E3133), inversePrimary = Color(0xFF00696B),
    scrim = Color(0xFF000000),
)

/** Follows the macOS light/dark setting. */
@Composable
fun AppTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)

/** The one hover overlay, for rows and template columns alike: primary at 12% (light) or 16% (dark). */
val ColorScheme.hover: Color get() = primary.copy(alpha = if (surface.luminance() < 0.5f) 0.16f else 0.12f)

/**
 * Keyboard focus ring: 3 dp primary, 2 dp outside the bounds of the focus target that follows this modifier.
 * An outline, so it never looks like the focused Connection (fill and bar).
 */
@Composable
fun Modifier.focusRing(shape: Shape = RoundedCornerShape(50), visible: Boolean = true): Modifier {
    var focused by remember { mutableStateOf(false) }
    val color = MaterialTheme.colorScheme.primary
    return onFocusChanged { focused = it.isFocused }.drawWithContent {
        drawContent()
        if (focused && visible) {
            val stroke = 3.dp.toPx()
            val out = 2.dp.toPx() + stroke / 2
            val ring = Size(size.width + 2 * out, size.height + 2 * out)
            translate(-out, -out) { drawOutline(shape.createOutline(ring, layoutDirection, this), color, style = Stroke(stroke)) }
        }
    }
}
