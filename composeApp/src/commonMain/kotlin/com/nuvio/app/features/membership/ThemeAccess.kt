package com.nuvio.app.features.membership

import com.nuvio.app.core.ui.AppTheme
import com.nuvio.app.core.ui.CustomThemeColors

private val supporterThemes = linkedMapOf(
    AppTheme.GOLD to CosmeticEntitlement.GOLD_THEME,
    AppTheme.JADE to CosmeticEntitlement.JADE_THEME,
    AppTheme.ROSE_GOLD to CosmeticEntitlement.ROSE_GOLD_THEME,
    AppTheme.ARCTIC_BLUE to CosmeticEntitlement.ARCTIC_BLUE_THEME,
    AppTheme.GRAPHITE to CosmeticEntitlement.GRAPHITE_THEME,
)

/** Kai's own metallic and jewel themes, shown with the supporter ones. */
private val kaiPremiumThemes = listOf(
    AppTheme.BLACK_GOLD,
    AppTheme.CHAMPAGNE,
    AppTheme.PLATINUM,
    AppTheme.BRONZE,
    AppTheme.SAPPHIRE,
    AppTheme.RUBY,
    AppTheme.DEEP_EMERALD,
    AppTheme.LAVENDER,
)

/** In Kai every theme is open: the supporter themes need no membership. */
private val premiumThemes = supporterThemes.keys.toList() + kaiPremiumThemes

private val standardThemes = listOf(AppTheme.WHITE) + AppTheme.entries.filterNot {
    it == AppTheme.WHITE || it == AppTheme.CUSTOM || it in premiumThemes
}

@Suppress("UNUSED_PARAMETER")
fun availableAppThemes(entitlements: CosmeticEntitlements): List<AppTheme> =
    premiumThemes + AppTheme.CUSTOM + standardThemes

fun resolveAppTheme(
    selectedTheme: AppTheme?,
    entitlements: CosmeticEntitlements,
): AppTheme {
    if (selectedTheme == null) {
        // Supporters still start on the first theme their membership gave them.
        return supporterThemes
            .filterValues(entitlements::includes)
            .keys
            .firstOrNull()
            ?: AppTheme.WHITE
    }
    return selectedTheme.takeIf { it in availableAppThemes(entitlements) } ?: AppTheme.WHITE
}

/** The custom theme keeps its gradient with or without membership. */
@Suppress("UNUSED_PARAMETER")
fun resolveCustomThemeColors(colors: CustomThemeColors, memberTier: MemberTier?): CustomThemeColors = colors
