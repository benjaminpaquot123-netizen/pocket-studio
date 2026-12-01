package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, MISC-07 (DESIGN principle 14): « Je ne vois qu'un Partager et un ⋮ par écran. » Upright, the thumb's bar
 * carries them: the top bar no longer shows a second ⤴ or ⋮. The two ▶ stay (DECISIONS 2026-11-09, 2B).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Tour11R2OneShareTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @org.junit.After
    fun done() = h.finish()

    @Test
    fun theProModeHasOneShareAtTheThumb() {
        h.start()
        compose.onNodeWithTag("thumb_share").assertIsDisplayed()
        compose.onNodeWithTag("top_share").assertDoesNotExist()
        compose.onNodeWithTag("top_more").assertDoesNotExist()
    }

    @Test
    fun theSimpleModeHasOneMenuAtTheThumb() {
        h.start(simple = true)
        compose.onNodeWithTag("thumb_more").assertIsDisplayed()
        compose.onNodeWithTag("top_more").assertDoesNotExist()
        compose.onNodeWithTag("top_share").assertDoesNotExist()
    }
}
