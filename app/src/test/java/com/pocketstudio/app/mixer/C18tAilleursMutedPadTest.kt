package com.pocketstudio.app.mixer

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-AILLEURS, point 16d: a pad cut in the full mode, seen in the simple mode's Mix. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xhdpi")
class C18tAilleursMutedPadTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After fun end() = h.finish()

    private fun words(tag: String): String {
        fun all(n: SemanticsNode): String = n.config.filter { it.value !is androidx.compose.ui.semantics.AccessibilityAction<*> && it.value !is Function<*> }
            .joinToString { "${it.key.name}=${it.value}" } + n.children.joinToString("", "[", "]") { all(it) }
        return all(compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode())
    }

    private fun openMix() {
        h.start(simple = true)
        h.vm.toggleHit(0, 0)
        compose.onNodeWithTag("tab_simple_Mix").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("mix_drums_expand").performClick()
        compose.waitForIdle()
    }

    /** What is said of the pad (texts, names, states: all that is not a gesture) is not the same once it is cut. */
    @Test
    fun aPadCutIsSaidToBeCut() {
        openMix()
        val before = words("mix_pad_0")
        h.vm.togglePadMute(0)
        compose.waitForIdle()
        println("AIL16d $before -> ${words("mix_pad_0")}")
        assertNotEquals("nothing says the sound is cut", before, words("mix_pad_0"))
    }

    @Test
    fun controlAPadTurnedDownIsSaidToBe() {
        openMix()
        val before = words("mix_pad_0")
        h.vm.setChannelVolume(com.pocketstudio.model.Mixer.padChannel(0), 0.2f)
        compose.waitForIdle()
        assertNotEquals(before, words("mix_pad_0"))
    }
}
