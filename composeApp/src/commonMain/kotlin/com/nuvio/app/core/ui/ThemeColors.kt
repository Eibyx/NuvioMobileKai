package com.nuvio.app.core.ui

import androidx.compose.ui.graphics.Color

data class ThemeColorPalette(
    val secondary: Color,
    val secondaryVariant: Color,
    val accentGradient: List<Color> = listOf(secondary),
    val nativeAccentHex: String,
    val onSecondary: Color = Color.White,
    val onSecondaryVariant: Color = Color.White,
    val focusRing: Color,
    val focusBackground: Color,
    val background: Color = Color(0xFF0D0D0D),
    val backgroundElevated: Color = Color(0xFF1A1A1A),
    val backgroundCard: Color = Color(0xFF242424),
    /** The accent gradient flows over time (animated gradient themes). */
    val animatedGradient: Boolean = false,
)

object ThemeColors {

    val Gold = ThemeColorPalette(
        secondary = Color(0xFFE8A91C),
        secondaryVariant = Color(0xFF9A6200),
        accentGradient = listOf(
            Color(0xFF8A5700),
            Color(0xFFE8A91C),
            Color(0xFFFFF1A8),
            Color(0xFFFFD45C),
            Color(0xFF9A6200),
        ),
        nativeAccentHex = "#FFD45C",
        onSecondary = Color(0xFF111111),
        onSecondaryVariant = Color.White,
        focusRing = Color(0xFFFFD45C),
        focusBackground = Color(0xFF3D2D1A),
        background = Color(0xFF0F0E0B),
        backgroundElevated = Color(0xFF1D1A14),
        backgroundCard = Color(0xFF262116),
    )

    val Jade = ThemeColorPalette(
        secondary = Color(0xFF22D37C),
        secondaryVariant = Color(0xFF0BBF9A),
        accentGradient = listOf(Color(0xFF7BF08D), Color(0xFF22D37C), Color(0xFF0BBF9A)),
        nativeAccentHex = "#7BF08D",
        onSecondary = Color(0xFF111111),
        onSecondaryVariant = Color(0xFF111111),
        focusRing = Color(0xFF7BF08D),
        focusBackground = Color(0xFF153A2C),
        background = Color(0xFF0B0F0D),
        backgroundElevated = Color(0xFF141D18),
        backgroundCard = Color(0xFF16251D),
    )

    val RoseGold = ThemeColorPalette(
        secondary = Color(0xFFEC70A9),
        secondaryVariant = Color(0xFFB75AFF),
        accentGradient = listOf(Color(0xFFB75AFF), Color(0xFFEC70A9), Color(0xFFFFB37A)),
        nativeAccentHex = "#FFB37A",
        onSecondary = Color(0xFF111111),
        onSecondaryVariant = Color.White,
        focusRing = Color(0xFFFFB37A),
        focusBackground = Color(0xFF442037),
        background = Color(0xFF100C0F),
        backgroundElevated = Color(0xFF1F161D),
        backgroundCard = Color(0xFF281A24),
    )

    val ArcticBlue = ThemeColorPalette(
        secondary = Color(0xFF3185F5),
        secondaryVariant = Color(0xFF4D55E8),
        accentGradient = listOf(Color(0xFF4DE3FF), Color(0xFF3185F5), Color(0xFF4D55E8)),
        nativeAccentHex = "#4DE3FF",
        onSecondary = Color.White,
        onSecondaryVariant = Color.White,
        focusRing = Color(0xFF4DE3FF),
        focusBackground = Color(0xFF172844),
        background = Color(0xFF0B0E14),
        backgroundElevated = Color(0xFF141A24),
        backgroundCard = Color(0xFF161E2A),
    )

    val Graphite = ThemeColorPalette(
        secondary = Color(0xFFAAB2BE),
        secondaryVariant = Color(0xFF687381),
        accentGradient = listOf(Color(0xFFF3F5F7), Color(0xFFAAB2BE), Color(0xFF687381)),
        nativeAccentHex = "#F3F5F7",
        onSecondary = Color(0xFF111111),
        onSecondaryVariant = Color(0xFFFFFFFF),
        focusRing = Color(0xFFF3F5F7),
        focusBackground = Color(0xFF30343A),
        background = Color(0xFF0C0D0F),
        backgroundElevated = Color(0xFF17191D),
        backgroundCard = Color(0xFF20242A),
    )

    val Crimson = ThemeColorPalette(
        secondary = Color(0xFFE53935),
        secondaryVariant = Color(0xFFC62828),
        nativeAccentHex = "#E53935",
        focusRing = Color(0xFFFF5252),
        focusBackground = Color(0xFF3D1A1A),
        background = Color(0xFF0D0D0D),
        backgroundElevated = Color(0xFF1A1A1A),
        backgroundCard = Color(0xFF241A1A),
    )

    val Ocean = ThemeColorPalette(
        secondary = Color(0xFF1E88E5),
        secondaryVariant = Color(0xFF1565C0),
        nativeAccentHex = "#1E88E5",
        focusRing = Color(0xFF42A5F5),
        focusBackground = Color(0xFF1A2D3D),
        background = Color(0xFF0D0D0F),
        backgroundElevated = Color(0xFF1A1A1E),
        backgroundCard = Color(0xFF1A1F24),
    )

    val Violet = ThemeColorPalette(
        secondary = Color(0xFF8E24AA),
        secondaryVariant = Color(0xFF6A1B9A),
        nativeAccentHex = "#8E24AA",
        focusRing = Color(0xFFAB47BC),
        focusBackground = Color(0xFF2D1A3D),
        background = Color(0xFF0D0D0F),
        backgroundElevated = Color(0xFF1A1A1E),
        backgroundCard = Color(0xFF1F1A24),
    )

    val Emerald = ThemeColorPalette(
        secondary = Color(0xFF43A047),
        secondaryVariant = Color(0xFF2E7D32),
        nativeAccentHex = "#43A047",
        focusRing = Color(0xFF66BB6A),
        focusBackground = Color(0xFF1A3D1E),
        background = Color(0xFF0D0D0D),
        backgroundElevated = Color(0xFF1A1A1A),
        backgroundCard = Color(0xFF1A241A),
    )

    val Amber = ThemeColorPalette(
        secondary = Color(0xFFFB8C00),
        secondaryVariant = Color(0xFFEF6C00),
        nativeAccentHex = "#FB8C00",
        focusRing = Color(0xFFFFA726),
        focusBackground = Color(0xFF3D2D1A),
        background = Color(0xFF0F0D0D),
        backgroundElevated = Color(0xFF1E1A1A),
        backgroundCard = Color(0xFF24201A),
    )

    val Rose = ThemeColorPalette(
        secondary = Color(0xFFD81B60),
        secondaryVariant = Color(0xFFC2185B),
        nativeAccentHex = "#D81B60",
        focusRing = Color(0xFFEC407A),
        focusBackground = Color(0xFF3D1A2D),
        background = Color(0xFF0D0D0D),
        backgroundElevated = Color(0xFF1A1A1A),
        backgroundCard = Color(0xFF241A1F),
    )

    val White = ThemeColorPalette(
        secondary = Color(0xFFF5F5F5),
        secondaryVariant = Color(0xFFE0E0E0),
        nativeAccentHex = "#F5F5F5",
        onSecondary = Color(0xFF111111),
        onSecondaryVariant = Color(0xFF111111),
        focusRing = Color(0xFFFFFFFF),
        focusBackground = Color(0xFF303030),
        background = Color(0xFF0D0D0D),
        backgroundElevated = Color(0xFF1A1A1A),
        backgroundCard = Color(0xFF222222),
    )

    // Animated gradient themes, ported from yesnt10's Enhanced fork.

    val Messenger = ThemeColorPalette(
        secondary = Color(0xFF168AFF),
        secondaryVariant = Color(0xFF0072FF),
        accentGradient = listOf(
            Color(0xFF006DFF),
            Color(0xFF168AFF),
            Color(0xFF00A8FF),
            Color(0xFF38BDF8),
            Color(0xFF5CC8FF),
            Color(0xFF8AD8FF),
        ),
        nativeAccentHex = "#168AFF",
        focusRing = Color(0xFF38BDF8),
        focusBackground = Color(0xFF132B45),
        background = Color(0xFF090E15),
        backgroundElevated = Color(0xFF131A23),
        backgroundCard = Color(0xFF192432),
        animatedGradient = true,
    )

    val Amethyst = ThemeColorPalette(
        secondary = Color(0xFF8B5CF6),
        secondaryVariant = Color(0xFF7C3AED),
        accentGradient = listOf(
            Color(0xFF6D28D9),
            Color(0xFF7C3AED),
            Color(0xFF9333EA),
            Color(0xFFA855F7),
            Color(0xFFC084FC),
            Color(0xFFD8B4FE),
        ),
        nativeAccentHex = "#8B5CF6",
        focusRing = Color(0xFFA855F7),
        focusBackground = Color(0xFF281A3D),
        background = Color(0xFF0F0B14),
        backgroundElevated = Color(0xFF1B1522),
        backgroundCard = Color(0xFF251B2F),
        animatedGradient = true,
    )

    val Blossom = ThemeColorPalette(
        secondary = Color(0xFFEC4899),
        secondaryVariant = Color(0xFFDB2777),
        accentGradient = listOf(
            Color(0xFFDB2777),
            Color(0xFFEC4899),
            Color(0xFFF472B6),
            Color(0xFFFDA4AF),
            Color(0xFFF43F7D),
            Color(0xFFFB7185),
        ),
        nativeAccentHex = "#EC4899",
        focusRing = Color(0xFFF472B6),
        focusBackground = Color(0xFF3D1830),
        background = Color(0xFF120A10),
        backgroundElevated = Color(0xFF21141D),
        backgroundCard = Color(0xFF2D1926),
        animatedGradient = true,
    )

    val Lagoon = ThemeColorPalette(
        secondary = Color(0xFF14B8A6),
        secondaryVariant = Color(0xFF0891B2),
        accentGradient = listOf(
            Color(0xFF0891B2),
            Color(0xFF06B6D4),
            Color(0xFF22D3EE),
            Color(0xFF14B8A6),
            Color(0xFF2DD4BF),
            Color(0xFF5EEAD4),
        ),
        nativeAccentHex = "#14B8A6",
        focusRing = Color(0xFF2DD4BF),
        focusBackground = Color(0xFF123A3A),
        background = Color(0xFF081110),
        backgroundElevated = Color(0xFF121E1D),
        backgroundCard = Color(0xFF182A28),
        animatedGradient = true,
    )

    val Sunset = ThemeColorPalette(
        secondary = Color(0xFFF97316),
        secondaryVariant = Color(0xFFF43F5E),
        accentGradient = listOf(
            Color(0xFFF43F5E),
            Color(0xFFFB7185),
            Color(0xFFFDA4AF),
            Color(0xFFF97316),
            Color(0xFFFB923C),
            Color(0xFFFDBA74),
        ),
        nativeAccentHex = "#F97316",
        focusRing = Color(0xFFFB7185),
        focusBackground = Color(0xFF402019),
        background = Color(0xFF120C09),
        backgroundElevated = Color(0xFF211713),
        backgroundCard = Color(0xFF2D1E18),
        animatedGradient = true,
    )

    // ---- Kai's metallic and jewel themes ----

    val BlackGold = ThemeColorPalette(
        secondary = Color(0xFFD4A537),
        secondaryVariant = Color(0xFF8C6A1C),
        accentGradient = listOf(
            Color(0xFF6E5214),
            Color(0xFFD4A537),
            Color(0xFFF7E3A1),
            Color(0xFFD4A537),
            Color(0xFF6E5214),
        ),
        nativeAccentHex = "#E9C46A",
        onSecondary = Color(0xFF0A0A0A),
        onSecondaryVariant = Color.White,
        focusRing = Color(0xFFF2D27A),
        focusBackground = Color(0xFF2A2210),
        background = Color(0xFF050505),
        backgroundElevated = Color(0xFF111110),
        backgroundCard = Color(0xFF1A1813),
    )

    val Champagne = ThemeColorPalette(
        secondary = Color(0xFFE6C78F),
        secondaryVariant = Color(0xFFB08D57),
        accentGradient = listOf(Color(0xFFB08D57), Color(0xFFE6C78F), Color(0xFFFFF0D2)),
        nativeAccentHex = "#F3DDB2",
        onSecondary = Color(0xFF111111),
        onSecondaryVariant = Color(0xFF111111),
        focusRing = Color(0xFFF3DDB2),
        focusBackground = Color(0xFF3A3020),
        background = Color(0xFF100E0B),
        backgroundElevated = Color(0xFF1E1B16),
        backgroundCard = Color(0xFF29241C),
    )

    val Platinum = ThemeColorPalette(
        secondary = Color(0xFFD9DEE6),
        secondaryVariant = Color(0xFF9AA4B2),
        accentGradient = listOf(
            Color(0xFF8D96A3),
            Color(0xFFD9DEE6),
            Color(0xFFFFFFFF),
            Color(0xFFC3CAD4),
        ),
        nativeAccentHex = "#E8ECF2",
        onSecondary = Color(0xFF111111),
        onSecondaryVariant = Color(0xFF111111),
        focusRing = Color(0xFFFFFFFF),
        focusBackground = Color(0xFF33373E),
        background = Color(0xFF0C0D10),
        backgroundElevated = Color(0xFF181A1F),
        backgroundCard = Color(0xFF22252C),
    )

    val Bronze = ThemeColorPalette(
        secondary = Color(0xFFCD7F32),
        secondaryVariant = Color(0xFF8B4A1C),
        accentGradient = listOf(Color(0xFF7A3E14), Color(0xFFCD7F32), Color(0xFFF2B27A)),
        nativeAccentHex = "#E39A5A",
        onSecondary = Color(0xFF111111),
        onSecondaryVariant = Color.White,
        focusRing = Color(0xFFF2B27A),
        focusBackground = Color(0xFF3D2516),
        background = Color(0xFF110C09),
        backgroundElevated = Color(0xFF201712),
        backgroundCard = Color(0xFF2B1E17),
    )

    val Sapphire = ThemeColorPalette(
        secondary = Color(0xFF2F5BEA),
        secondaryVariant = Color(0xFF1B3399),
        accentGradient = listOf(Color(0xFF14247A), Color(0xFF2F5BEA), Color(0xFF7FA2FF)),
        nativeAccentHex = "#5B82FF",
        onSecondary = Color.White,
        onSecondaryVariant = Color.White,
        focusRing = Color(0xFF7FA2FF),
        focusBackground = Color(0xFF16214A),
        background = Color(0xFF080B14),
        backgroundElevated = Color(0xFF111726),
        backgroundCard = Color(0xFF172033),
    )

    val Ruby = ThemeColorPalette(
        secondary = Color(0xFFE0115F),
        secondaryVariant = Color(0xFF9B0A3F),
        accentGradient = listOf(Color(0xFF6E0730), Color(0xFFE0115F), Color(0xFFFF6B9A)),
        nativeAccentHex = "#FF3D7F",
        onSecondary = Color.White,
        onSecondaryVariant = Color.White,
        focusRing = Color(0xFFFF6B9A),
        focusBackground = Color(0xFF45122A),
        background = Color(0xFF12080C),
        backgroundElevated = Color(0xFF211217),
        backgroundCard = Color(0xFF2C171F),
    )

    val DeepEmerald = ThemeColorPalette(
        secondary = Color(0xFF0F9D6B),
        secondaryVariant = Color(0xFF07613F),
        accentGradient = listOf(Color(0xFF04442C), Color(0xFF0F9D6B), Color(0xFF4FD8A2)),
        nativeAccentHex = "#2FC48C",
        onSecondary = Color.White,
        onSecondaryVariant = Color.White,
        focusRing = Color(0xFF4FD8A2),
        focusBackground = Color(0xFF0E3326),
        background = Color(0xFF060E0B),
        backgroundElevated = Color(0xFF0F1A15),
        backgroundCard = Color(0xFF14241D),
    )

    val Lavender = ThemeColorPalette(
        secondary = Color(0xFFB79CF2),
        secondaryVariant = Color(0xFF8566D1),
        accentGradient = listOf(Color(0xFF8566D1), Color(0xFFB79CF2), Color(0xFFE6DAFF)),
        nativeAccentHex = "#CDB8FA",
        onSecondary = Color(0xFF111111),
        onSecondaryVariant = Color.White,
        focusRing = Color(0xFFE6DAFF),
        focusBackground = Color(0xFF2E2547),
        background = Color(0xFF0E0C13),
        backgroundElevated = Color(0xFF1A1722),
        backgroundCard = Color(0xFF241F2F),
    )

    fun getColorPalette(
        theme: AppTheme,
        customColors: CustomThemeColors = CustomThemeColors.Default,
    ): ThemeColorPalette = when (theme) {
        AppTheme.CUSTOM -> customColors.toColorPalette()
        AppTheme.GOLD -> Gold
        AppTheme.JADE -> Jade
        AppTheme.ROSE_GOLD -> RoseGold
        AppTheme.ARCTIC_BLUE -> ArcticBlue
        AppTheme.GRAPHITE -> Graphite
        AppTheme.BLACK_GOLD -> BlackGold
        AppTheme.CHAMPAGNE -> Champagne
        AppTheme.PLATINUM -> Platinum
        AppTheme.BRONZE -> Bronze
        AppTheme.SAPPHIRE -> Sapphire
        AppTheme.RUBY -> Ruby
        AppTheme.DEEP_EMERALD -> DeepEmerald
        AppTheme.LAVENDER -> Lavender
        AppTheme.CRIMSON -> Crimson
        AppTheme.OCEAN -> Ocean
        AppTheme.VIOLET -> Violet
        AppTheme.EMERALD -> Emerald
        AppTheme.AMBER -> Amber
        AppTheme.ROSE -> Rose
        AppTheme.WHITE -> White
        AppTheme.MESSENGER -> Messenger
        AppTheme.AMETHYST -> Amethyst
        AppTheme.BLOSSOM -> Blossom
        AppTheme.LAGOON -> Lagoon
        AppTheme.SUNSET -> Sunset
    }
}
