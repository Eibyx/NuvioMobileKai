package com.nuvio.app.core.ui

import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.theme_amber
import nuvio.composeapp.generated.resources.theme_crimson
import nuvio.composeapp.generated.resources.theme_emerald
import nuvio.composeapp.generated.resources.theme_ocean
import nuvio.composeapp.generated.resources.theme_rose
import nuvio.composeapp.generated.resources.theme_violet
import nuvio.composeapp.generated.resources.theme_white
import nuvio.composeapp.generated.resources.theme_gold
import nuvio.composeapp.generated.resources.theme_jade
import nuvio.composeapp.generated.resources.theme_rose_gold
import nuvio.composeapp.generated.resources.theme_arctic_blue
import nuvio.composeapp.generated.resources.theme_graphite
import nuvio.composeapp.generated.resources.theme_black_gold
import nuvio.composeapp.generated.resources.theme_champagne
import nuvio.composeapp.generated.resources.theme_platinum
import nuvio.composeapp.generated.resources.theme_bronze
import nuvio.composeapp.generated.resources.theme_sapphire
import nuvio.composeapp.generated.resources.theme_ruby
import nuvio.composeapp.generated.resources.theme_deep_emerald
import nuvio.composeapp.generated.resources.theme_lavender
import nuvio.composeapp.generated.resources.theme_custom
import nuvio.composeapp.generated.resources.theme_amethyst
import nuvio.composeapp.generated.resources.theme_blossom
import nuvio.composeapp.generated.resources.theme_lagoon
import nuvio.composeapp.generated.resources.theme_messenger
import nuvio.composeapp.generated.resources.theme_sunset
import org.jetbrains.compose.resources.StringResource

enum class AppTheme {
    GOLD,
    JADE,
    ROSE_GOLD,
    ARCTIC_BLUE,
    GRAPHITE,
    // Kai's metallic and jewel themes.
    BLACK_GOLD,
    CHAMPAGNE,
    PLATINUM,
    BRONZE,
    SAPPHIRE,
    RUBY,
    DEEP_EMERALD,
    LAVENDER,
    CUSTOM,
    CRIMSON,
    OCEAN,
    VIOLET,
    EMERALD,
    AMBER,
    ROSE,
    WHITE,
    // Animated gradient themes (yesnt10's Enhanced fork).
    MESSENGER,
    AMETHYST,
    BLOSSOM,
    LAGOON,
    SUNSET,
}

val AppTheme.labelRes: StringResource
    get() = when (this) {
        AppTheme.GOLD -> Res.string.theme_gold
        AppTheme.JADE -> Res.string.theme_jade
        AppTheme.ROSE_GOLD -> Res.string.theme_rose_gold
        AppTheme.ARCTIC_BLUE -> Res.string.theme_arctic_blue
        AppTheme.GRAPHITE -> Res.string.theme_graphite
        AppTheme.BLACK_GOLD -> Res.string.theme_black_gold
        AppTheme.CHAMPAGNE -> Res.string.theme_champagne
        AppTheme.PLATINUM -> Res.string.theme_platinum
        AppTheme.BRONZE -> Res.string.theme_bronze
        AppTheme.SAPPHIRE -> Res.string.theme_sapphire
        AppTheme.RUBY -> Res.string.theme_ruby
        AppTheme.DEEP_EMERALD -> Res.string.theme_deep_emerald
        AppTheme.LAVENDER -> Res.string.theme_lavender
        AppTheme.CUSTOM -> Res.string.theme_custom
        AppTheme.CRIMSON -> Res.string.theme_crimson
        AppTheme.OCEAN -> Res.string.theme_ocean
        AppTheme.VIOLET -> Res.string.theme_violet
        AppTheme.EMERALD -> Res.string.theme_emerald
        AppTheme.AMBER -> Res.string.theme_amber
        AppTheme.ROSE -> Res.string.theme_rose
        AppTheme.WHITE -> Res.string.theme_white
        AppTheme.MESSENGER -> Res.string.theme_messenger
        AppTheme.AMETHYST -> Res.string.theme_amethyst
        AppTheme.BLOSSOM -> Res.string.theme_blossom
        AppTheme.LAGOON -> Res.string.theme_lagoon
        AppTheme.SUNSET -> Res.string.theme_sunset
    }
