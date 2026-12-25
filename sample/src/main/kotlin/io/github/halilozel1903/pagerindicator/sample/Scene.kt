package io.github.halilozel1903.pagerindicator.sample

/** Screenshot scenes, picked with the `scene` intent extra. */
enum class Scene(val key: String, val tab: Tab) {
    /** The onboarding pager on its second page. */
    Onboarding("onboarding", Tab.Welcome),

    /** Every style following one pager, held mid-swipe. */
    Styles("styles", Tab.Styles),

    /** 40 pages with scrolling dot windows, and a vertical pager. */
    Many("many", Tab.Many),

    /** The gallery of cards on a tablet in landscape. */
    TabletGallery("tablet-gallery", Tab.Styles),
    ;

    companion object {
        fun from(key: String?): Scene? = entries.firstOrNull { it.key == key }
    }
}

/** The sample's three screens. */
enum class Tab(val label: String) {
    Welcome("Welcome"),
    Styles("Styles"),
    Many("Many pages"),
}

/**
 * Where screenshot scenes hold their pagers: page 3 and 40 % of the way to page 4, so the worm is stretched, the
 * expanding pill is mid-handover and the jumping dot is in the air.
 */
const val SCENE_PAGE = 2
const val SCENE_OFFSET = 0.4f
