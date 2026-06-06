package dev.blazelight.p4oc.ui.theme.opencode

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Maps OpenCodeTheme to Material3 ColorScheme.
 * Enables standard M3 components to use our theme colors automatically.
 */
fun OpenCodeTheme.toMaterial3ColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = background,
            primaryContainer = backgroundPanel,
            onPrimaryContainer = primary,

            secondary = secondary,
            onSecondary = background,
            secondaryContainer = backgroundPanel,
            onSecondaryContainer = secondary,

            tertiary = accent,
            onTertiary = background,
            tertiaryContainer = backgroundPanel,
            onTertiaryContainer = accent,

            error = error,
            onError = background,
            errorContainer = backgroundPanel,
            onErrorContainer = error,

            background = background,
            onBackground = text,

            surface = background,
            onSurface = text,
            surfaceVariant = backgroundPanel,
            onSurfaceVariant = textMuted,
            surfaceTint = primary,

            inverseSurface = text,
            inverseOnSurface = background,
            inversePrimary = primary,

            surfaceContainerLowest = background,
            surfaceContainerLow = backgroundPanel,
            surfaceContainer = backgroundPanel,
            surfaceContainerHigh = backgroundElement,
            surfaceContainerHighest = backgroundElement,
            surfaceBright = backgroundPanel,
            surfaceDim = background,

            outline = border,
            outlineVariant = borderSubtle,

            scrim = background.copy(alpha = 0.5f)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = background,
            primaryContainer = backgroundPanel,
            onPrimaryContainer = primary,

            secondary = secondary,
            onSecondary = background,
            secondaryContainer = backgroundPanel,
            onSecondaryContainer = secondary,

            tertiary = accent,
            onTertiary = background,
            tertiaryContainer = backgroundPanel,
            onTertiaryContainer = accent,

            error = error,
            onError = background,
            errorContainer = backgroundPanel,
            onErrorContainer = error,

            background = background,
            onBackground = text,

            surface = background,
            onSurface = text,
            surfaceVariant = backgroundPanel,
            onSurfaceVariant = textMuted,
            surfaceTint = primary,

            inverseSurface = text,
            inverseOnSurface = background,
            inversePrimary = primary,

            surfaceContainerLowest = background,
            surfaceContainerLow = backgroundPanel,
            surfaceContainer = backgroundPanel,
            surfaceContainerHigh = backgroundElement,
            surfaceContainerHighest = backgroundElement,
            surfaceBright = backgroundPanel,
            surfaceDim = background,

            outline = border,
            outlineVariant = borderSubtle,

            scrim = background.copy(alpha = 0.5f)
        )
    }
}

/**
 * Applies Material 3 roles to the semantic OpenCode tokens consumed by custom UI.
 *
 * Syntax colors remain from the selected bundled theme, because editor and code
 * highlighting need a richer palette than Material 3's app-level color roles.
 */
fun OpenCodeTheme.withMaterial3ColorScheme(colorScheme: ColorScheme): OpenCodeTheme {
    val semantic = if (isDark) {
        Material3SemanticColors.Dark
    } else {
        Material3SemanticColors.Light
    }

    return copy(
        primary = colorScheme.primary,
        secondary = colorScheme.secondary,
        accent = colorScheme.tertiary,
        text = colorScheme.onBackground,
        textMuted = colorScheme.onSurfaceVariant,
        background = colorScheme.background,
        error = colorScheme.error,
        warning = semantic.warning,
        success = semantic.success,
        info = colorScheme.secondary,
        backgroundPanel = colorScheme.surfaceContainer,
        backgroundElement = colorScheme.surfaceContainerHigh,
        border = colorScheme.outline,
        borderActive = colorScheme.primary,
        borderSubtle = colorScheme.outlineVariant,
        diffAdded = semantic.success,
        diffRemoved = colorScheme.error,
        diffContext = colorScheme.onSurfaceVariant,
        diffHunkHeader = colorScheme.tertiary,
        diffHighlightAdded = semantic.success,
        diffHighlightRemoved = colorScheme.error,
        diffAddedBg = semantic.diffAddedBg,
        diffRemovedBg = semantic.diffRemovedBg,
        diffContextBg = colorScheme.surfaceContainerLow,
        diffLineNumber = colorScheme.onSurfaceVariant,
        diffAddedLineNumberBg = semantic.diffAddedLineNumberBg,
        diffRemovedLineNumberBg = semantic.diffRemovedLineNumberBg,
        markdownText = colorScheme.onBackground,
        markdownHeading = colorScheme.primary,
        markdownLink = colorScheme.primary,
        markdownLinkText = colorScheme.secondary,
        markdownCode = colorScheme.tertiary,
        markdownBlockQuote = colorScheme.onSurfaceVariant,
        markdownEmph = colorScheme.onSurface,
        markdownStrong = colorScheme.onSurface,
        markdownHorizontalRule = colorScheme.outlineVariant,
        markdownListItem = colorScheme.primary,
        markdownListEnumeration = colorScheme.secondary,
        markdownImage = colorScheme.primary,
        markdownImageText = colorScheme.secondary,
        markdownCodeBlock = colorScheme.onSurface
    )
}

private data class Material3SemanticColors(
    val success: Color,
    val warning: Color,
    val diffAddedBg: Color,
    val diffRemovedBg: Color,
    val diffAddedLineNumberBg: Color,
    val diffRemovedLineNumberBg: Color,
) {
    companion object {
        val Light = Material3SemanticColors(
            success = Color(0xFF386A20),
            warning = Color(0xFF8A5100),
            diffAddedBg = Color(0xFFDFF8D8),
            diffRemovedBg = Color(0xFFFFDAD6),
            diffAddedLineNumberBg = Color(0xFFC3E8B6),
            diffRemovedLineNumberBg = Color(0xFFFFC7C0),
        )

        val Dark = Material3SemanticColors(
            success = Color(0xFFA6D88A),
            warning = Color(0xFFFFB95C),
            diffAddedBg = Color(0xFF1F351A),
            diffRemovedBg = Color(0xFF4E1F1B),
            diffAddedLineNumberBg = Color(0xFF2C4624),
            diffRemovedLineNumberBg = Color(0xFF66302A),
        )
    }
}
