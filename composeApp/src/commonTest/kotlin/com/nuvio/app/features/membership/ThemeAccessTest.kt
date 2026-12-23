package com.nuvio.app.features.membership

import com.nuvio.app.core.ui.AppTheme
import com.nuvio.app.core.ui.CustomThemeColors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThemeAccessTest {
    @Test
    fun memberWithoutSavedThemeDefaultsToGold() {
        val entitlements = CosmeticEntitlements(setOf(CosmeticEntitlement.GOLD_THEME))

        assertEquals(AppTheme.GOLD, resolveAppTheme(null, entitlements))
    }

    @Test
    fun everyThemeIsOpenWithoutMembership() {
        val themes = availableAppThemes(CosmeticEntitlements.None)

        assertEquals(AppTheme.entries.toSet(), themes.toSet())
        assertEquals(themes.size, themes.distinct().size)
        AppTheme.entries.forEach { theme ->
            assertEquals(theme, resolveAppTheme(theme, CosmeticEntitlements.None))
        }
    }

    @Test
    fun metallicThemesComeFirstThenCustomThenStandard() {
        val themes = availableAppThemes(CosmeticEntitlements.None)

        assertEquals(AppTheme.GOLD, themes.first())
        assertTrue(themes.indexOf(AppTheme.BLACK_GOLD) < themes.indexOf(AppTheme.CUSTOM))
        assertTrue(themes.indexOf(AppTheme.CUSTOM) < themes.indexOf(AppTheme.WHITE))
        assertEquals(AppTheme.WHITE, resolveAppTheme(null, CosmeticEntitlements.None))
    }

    @Test
    fun customGradientStaysWithoutMembership() {
        val saved = CustomThemeColors(0x112233, 0x445566, 0x778899)

        (listOf(null) + MemberTier.entries).forEach { tier ->
            assertEquals(saved, resolveCustomThemeColors(saved, tier))
        }
        assertEquals("#112233,#445566,#778899", saved.encode())
    }
}
