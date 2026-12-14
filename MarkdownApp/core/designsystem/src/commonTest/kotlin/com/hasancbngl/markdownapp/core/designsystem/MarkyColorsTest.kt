package com.hasancbngl.markdownapp.core.designsystem

import androidx.compose.ui.graphics.Color
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.hasancbngl.markdownapp.core.designsystem.theme.DarkMarkyColors
import com.hasancbngl.markdownapp.core.designsystem.theme.LightMarkyColors
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyColors
import kotlin.test.Test

/**
 * Guards the colour tokens against transcription errors: every value must match the design
 * source (designs/design-system/app.js → COLORS), including the #RRGGBBAA translucent ones.
 */
class MarkyColorsTest {

    // token, light, dark — copied verbatim from app.js
    private val designTokens: List<Triple<String, String, String>> = listOf(
        Triple("bg", "#F5F4FA", "#12111A"),
        Triple("surface", "#FFFFFF", "#1D1C28"),
        Triple("surface-2", "#ECEAF4", "#262534"),
        Triple("surface-raised", "#FFFFFF", "#3A374F"),
        Triple("outline", "#E3E1EE", "#2E2C3D"),
        Triple("ink", "#1C1B29", "#EDEBF8"),
        Triple("ink-2", "#6C6981", "#9C99B2"),
        Triple("ink-3", "#9D9AB0", "#6A6780"),
        Triple("accent", "#5B4BDB", "#A196FF"),
        Triple("accent-pressed", "#4A3BC4", "#B6AEFF"),
        Triple("on-accent", "#FFFFFF", "#17132E"),
        Triple("accent-soft", "#ECE9FF", "#2C2848"),
        Triple("accent-soft-pressed", "#DCD6FF", "#3A3460"),
        Triple("on-accent-soft", "#4A3BC4", "#C9C4FF"),
        Triple("danger", "#D33A4E", "#FF6F80"),
        Triple("danger-pressed", "#B42D40", "#FF8D9A"),
        Triple("on-danger", "#FFFFFF", "#2B0A11"),
        Triple("danger-soft", "#FDE8EB", "#3B1D25"),
        Triple("tint-amber", "#FFF0D4", "#3A2F1A"),
        Triple("tint-mint", "#DFF5EA", "#173328"),
        Triple("tint-sky", "#DEEEFF", "#172B40"),
        Triple("highlight", "#FFE58F", "#6B5A12"),
        Triple("on-highlight", "#1C1B29", "#FFF6D6"),
        Triple("selection", "#D3CDFF", "#463F7A"),
        Triple("code-bg", "#1E1D2B", "#0B0A12"),
        Triple("code-ink", "#E6E4F5", "#E6E4F5"),
        Triple("code-muted", "#9C99B2", "#8A87A0"),
        Triple("code-accent", "#C9C4FF", "#C9C4FF"),
        Triple("code-chip", "#FFFFFF14", "#FFFFFF14"),
        Triple("inverse", "#2A2938", "#EDEBF8"),
        Triple("on-inverse", "#F3F2FA", "#1C1B29"),
        Triple("inverse-accent", "#C9C4FF", "#5B4BDB"),
        Triple("inverse-danger", "#FF8D9A", "#D33A4E"),
        Triple("inverse-pressed", "#F3F2FA1F", "#1C1B291F"),
        Triple("scrim", "#100E2073", "#000000A3"),
        Triple("state-pressed", "#1C1B2914", "#EDEBF81A"),
        Triple("disabled-bg", "#E7E6EE", "#262534"),
        Triple("disabled-ink", "#A9A6BA", "#57546B"),
    )

    private fun MarkyColors.token(name: String): Color = when (name) {
        "bg" -> bg
        "surface" -> surface
        "surface-2" -> surface2
        "surface-raised" -> surfaceRaised
        "outline" -> outline
        "ink" -> ink
        "ink-2" -> ink2
        "ink-3" -> ink3
        "accent" -> accent
        "accent-pressed" -> accentPressed
        "on-accent" -> onAccent
        "accent-soft" -> accentSoft
        "accent-soft-pressed" -> accentSoftPressed
        "on-accent-soft" -> onAccentSoft
        "danger" -> danger
        "danger-pressed" -> dangerPressed
        "on-danger" -> onDanger
        "danger-soft" -> dangerSoft
        "tint-amber" -> tintAmber
        "tint-mint" -> tintMint
        "tint-sky" -> tintSky
        "highlight" -> highlight
        "on-highlight" -> onHighlight
        "selection" -> selection
        "code-bg" -> codeBg
        "code-ink" -> codeInk
        "code-muted" -> codeMuted
        "code-accent" -> codeAccent
        "code-chip" -> codeChip
        "inverse" -> inverse
        "on-inverse" -> onInverse
        "inverse-accent" -> inverseAccent
        "inverse-danger" -> inverseDanger
        "inverse-pressed" -> inversePressed
        "scrim" -> scrim
        "state-pressed" -> statePressed
        "disabled-bg" -> disabledBg
        "disabled-ink" -> disabledInk
        else -> error("Unknown token $name")
    }

    /** CSS hex: #RRGGBB or #RRGGBBAA (alpha last). */
    private fun cssHex(hex: String): Color {
        val rgb = hex.substring(1, 7).toLong(16)
        val alpha = if (hex.length == 9) hex.substring(7, 9).toLong(16) else 0xFFL
        return Color((alpha shl 24) or rgb)
    }

    @Test
    fun `light palette matches the design`() {
        designTokens.forEach { (name, light, _) ->
            assertThat(LightMarkyColors.token(name), name = "light $name").isEqualTo(cssHex(light))
        }
    }

    @Test
    fun `dark palette matches the design`() {
        designTokens.forEach { (name, _, dark) ->
            assertThat(DarkMarkyColors.token(name), name = "dark $name").isEqualTo(cssHex(dark))
        }
    }

    @Test
    fun `every token of the class is covered by the design table`() {
        // MarkyColors has one property per design token plus isDark.
        val propertyCount = LightMarkyColors.toString().count { it == '=' }
        assertThat(designTokens.size + 1).isEqualTo(propertyCount)
    }

    @Test
    fun `palettes flag their theme`() {
        assertThat(LightMarkyColors.isDark).isFalse()
        assertThat(DarkMarkyColors.isDark).isTrue()
    }
}
