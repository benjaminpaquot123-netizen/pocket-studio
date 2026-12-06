package com.pocketstudio.app

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.onAllNodesWithTag

/*
 * Tour 11, MISC-07 (DESIGN principle 14): one ⤴ Partager and one ⋮ per screen. Upright with the thumb's bar up they are
 * the bar's (thumb_share / thumb_more), the top bar has none; lying down or on a short screen they are the top bar's.
 * The tests that went through « the » ⤴ or ⋮ touch the one the screen shows.
 */

/** The ⋮ the screen shows: the thumb's bar's, else the top bar's. */
fun SemanticsNodeInteractionsProvider.oneMore(): String = shownOf("thumb_more", "top_more")

/** The ⤴ Partager the screen shows: the thumb's bar's, else the top bar's. */
fun SemanticsNodeInteractionsProvider.oneShare(): String = shownOf("thumb_share", "top_share")

private fun SemanticsNodeInteractionsProvider.shownOf(thumb: String, top: String): String =
    if (onAllNodesWithTag(thumb).fetchSemanticsNodes().isNotEmpty()) thumb else top
