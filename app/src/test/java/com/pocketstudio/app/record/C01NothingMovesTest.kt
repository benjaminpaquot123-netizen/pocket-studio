package com.pocketstudio.app.record

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C01, SONS-48 (rest): « Quand j'enregistre ma mélodie et que je joue des touches, le bouton ne bouge pas sous
 * mon doigt et le clavier reste visible avec le bouton d'enregistrement. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class C01NothingMovesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private val keyTag = SemanticsMatcher("a key") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("key_\\d+")) == true }

    private fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).getBoundsInRoot()

    /**
     * The four bars' line said at the take's start comes over the top, not in the keys' room: the keys and the
     * take's bar are where they are without it. (The take's bar itself stands 4 dp lower than « ● Enregistrer »:
     * RecordBar.kt, outside this lot, said in docs/lots/C01.md.)
     */
    @Test
    fun theKeysStayWhenTheFourBarsLineComes() {
        h.start(simple = true)
        tap("tab_simple_Clavier")
        h.vm.playingForTest = true
        tap("record_start")
        compose.onNodeWithTag("take_loop_grown").assertExists()
        val key = compose.onAllNodes(keyTag, useUnmergedTree = true).fetchSemanticsNodes()
            .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }.first()
        val keyAt = bounds(key)
        val stopAt = bounds("record_stop")
        h.vm.dismissTakeLoop()
        compose.waitForIdle()
        compose.onNodeWithTag("take_loop_grown").assertDoesNotExist()
        assertEquals("the keys stay under the finger", keyAt, bounds(key))
        assertEquals("« Arrêter » stays under the finger", stopAt, bounds("record_stop"))
    }

    /** The pads' record bar has its place before the first pad sounds. */
    @Test
    fun thePadsStayWhenTheFirstPadSounds() {
        h.start(simple = true)
        tap("tab_simple_Rythme")
        val pad = bounds("pad_1")
        compose.onNodeWithTag("record_start").assertExists()
        h.vm.playingForTest = true
        tap("pad_1")
        assertTrue("something to keep", h.vm.canKeepPlayed.value)
        assertEquals("the pads stay under the finger", pad, bounds("pad_1"))
    }
}
