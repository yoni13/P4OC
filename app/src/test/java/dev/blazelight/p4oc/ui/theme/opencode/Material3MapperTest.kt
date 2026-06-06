package dev.blazelight.p4oc.ui.theme.opencode

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class Material3MapperTest {

    @Test
    fun `withMaterial3ColorScheme maps app tokens from material roles`() {
        val source = createFallbackTheme(isDark = false)
        val colorScheme = lightColorScheme(
            primary = Color(0xFF006A60),
            secondary = Color(0xFF4A635F),
            tertiary = Color(0xFF456179),
            background = Color(0xFFFAFDFB),
            onBackground = Color(0xFF191C1B),
            surfaceContainer = Color(0xFFECEFED),
            surfaceContainerHigh = Color(0xFFE6E9E7),
            outline = Color(0xFF6F7976),
            outlineVariant = Color(0xFFBEC9C5),
        )

        val mapped = source.withMaterial3ColorScheme(colorScheme)

        assertEquals(colorScheme.primary, mapped.primary)
        assertEquals(colorScheme.secondary, mapped.secondary)
        assertEquals(colorScheme.tertiary, mapped.accent)
        assertEquals(colorScheme.background, mapped.background)
        assertEquals(colorScheme.onBackground, mapped.text)
        assertEquals(colorScheme.surfaceContainer, mapped.backgroundPanel)
        assertEquals(colorScheme.surfaceContainerHigh, mapped.backgroundElement)
        assertEquals(colorScheme.outline, mapped.border)
        assertEquals(colorScheme.outlineVariant, mapped.borderSubtle)
    }

    @Test
    fun `withMaterial3ColorScheme preserves selected syntax theme`() {
        val source = createFallbackTheme(isDark = false)

        val mapped = source.withMaterial3ColorScheme(lightColorScheme())

        assertEquals(source.syntaxKeyword, mapped.syntaxKeyword)
        assertEquals(source.syntaxString, mapped.syntaxString)
        assertEquals(source.syntaxFunction, mapped.syntaxFunction)
        assertEquals(source.syntaxPunctuation, mapped.syntaxPunctuation)
    }
}
