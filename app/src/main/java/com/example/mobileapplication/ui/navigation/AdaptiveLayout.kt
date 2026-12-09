package com.example.mobileapplication.ui.navigation

/** Material's window width classes, worked out from the window width in dp. */
enum class WidthClass {
    /** Under 600dp: phones held upright. */
    COMPACT,

    /** 600–839dp: small tablets, and phones on their side. */
    MEDIUM,

    /** 840dp and wider: tablets, and larger phones on their side. */
    EXPANDED;

    companion object {
        fun of(widthDp: Int): WidthClass = when {
            widthDp < 600 -> COMPACT
            widthDp < 840 -> MEDIUM
            else -> EXPANDED
        }
    }
}

/** How the app shell lays out its navigation for a window size. */
object AdaptiveLayout {

    /** Below this width per tab, bottom bar labels use a smaller style and shrink to fit. */
    private const val MIN_TAB_WIDTH_DP = 72

    /** Windows shorter than this (phones on their side) use the smaller headers. */
    private const val SHORT_HEIGHT_DP = 480

    /**
     * True when the tabs go in a side NavigationRail instead of the bottom bar:
     * a Medium or Expanded width in landscape, where a bottom bar would take too much height.
     */
    fun usesNavigationRail(widthDp: Int, heightDp: Int): Boolean =
        WidthClass.of(widthDp) != WidthClass.COMPACT && widthDp > heightDp

    /** True when [tabCount] bottom bar labels don't fit at their normal size in [widthDp]. */
    fun usesCompactTabLabels(widthDp: Int, tabCount: Int): Boolean =
        tabCount > 0 && widthDp / tabCount < MIN_TAB_WIDTH_DP

    /** True when the window is short enough (a phone on its side) to need smaller headers. */
    fun isShortHeight(heightDp: Int): Boolean = heightDp < SHORT_HEIGHT_DP
}
