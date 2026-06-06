package dev.blazelight.p4oc.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Use this for code blocks, tool output, terminal-style text
val CodeTypography = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 16.sp // Tightened from 18
)

// Monospace style for tool summaries and TUI elements
val TuiTypography = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 14.sp
)

/**
 * TUI code font sizes for consistent typography across code displays.
 * Use these instead of hardcoded `fontSize = X.sp` values.
 */
object TuiCodeFontSize {
    val xs = 9.sp // Tiny indicators, badges
    val sm = 10.sp // Compact code snippets
    val md = 11.sp // Standard code, terminal keys
    val lg = 12.sp // Emphasized code
    val xl = 13.sp // Large code blocks
    val xxl = 14.sp // Input fields, prominent code
}
