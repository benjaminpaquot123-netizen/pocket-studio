package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.ui.acidPlays
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Rule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CMA-38: the Mode simple's Mix shows every track, the Acid 303 too, even before it plays a step. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C05SimpleMixAcidTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun done() = h.finish()

    @Test
    fun theSimpleMixShowsTheAcidEvenSilent() {
        h.start(simple = true) { session.edit { it.copy(acid = AcidPattern()) }; toggleHit(0, 0) }
        val p = h.vm.project.value
        assertFalse("precondition: the acid plays no step", acidPlays(p))
        // « Mes pistes » keeps it hidden while it is silent (round 1 n° 32).
        assertFalse(simpleTracks(p).any { it.key == SongPart.ACID })
        compose.onNodeWithTag("tab_simple_Mix").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("simple_mix").assertIsDisplayed()
        assertTrue("the Mix has the 303's strip", compose.onAllNodes(hasTestTag("mix_strip_1")).fetchSemanticsNodes().isNotEmpty())
    }
}
