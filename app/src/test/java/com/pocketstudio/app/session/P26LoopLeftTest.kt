package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-26, V2-202: « Je quitte la grande vue : ma boucle reste allumée, ou un mot dit qu'elle s'arrête. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class P26LoopLeftTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun inTheBigView() {
        h.start(simple = false)
        compose.onNodeWithTag("tab_Structure").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("timeline_expand").performClick()
        compose.waitForIdle()
        compose.runOnIdle { h.vm.setSongLoop(0..0) }
        compose.waitForIdle()
        assertNotNull("the loop is lit", h.vm.songLoop.value)
    }

    private fun leave() {
        compose.onNodeWithTag("timeline_back").performClick()
        compose.waitForIdle()
    }

    @Test
    fun leavingWithTheLoopLitSaysItStops() {
        inTheBigView()
        leave()
        assertNull(h.vm.songLoop.value)
        assertEquals("La boucle s'arrête quand tu quittes la grande vue : ▶ joue de nouveau tout le morceau.", h.vm.notice.value)
    }

    /** Turned off by hand first: nothing to say. */
    @Test
    fun leavingWithTheLoopOffSaysNothing() {
        inTheBigView()
        compose.runOnIdle { h.vm.setSongLoop(null) }
        compose.waitForIdle()
        leave()
        assertNull(h.vm.notice.value)
    }
}
