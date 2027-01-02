package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 9, T31b: stopped, a later part picked to edit, the top chip still said the first part (« Intro mes. 1/3 »).
 * Acceptance: à l'arrêt, l'indicateur du haut nomme la partie que je viens de choisir, à sa mesure dans le morceau.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class Tour9StripNamesEditedPartTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun said(): String {
        val node = compose.onNodeWithTag("top_position", useUnmergedTree = false).fetchSemanticsNode()
        return node.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty() +
            " " + compose.onNodeWithTag("top_position_bar", useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()
    }

    @Test
    fun stoppedALaterPartPickedIsSaid() {
        h.start(simple = false)
        compose.waitForIdle()
        // The song: Intro (bar 1), Refrain (bar 2), Drop (bar 3).
        val names = listOf("Intro", "Refrain", "Drop")
        for ((scene, bar) in listOf(1 to 2, 2 to 3, 0 to 1, 2 to 3)) {
            compose.runOnUiThread { h.vm.selectScene(scene) }
            compose.waitForIdle()
            val text = said()
            assertTrue("part ${names[scene]} picked, the strip says « $text »", names[scene] in text && "$bar/3" in text)
        }
    }
}
