package com.pocketstudio.app.live

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-51 (V1-043, V1-234): « Montée » shows all its buttons, the effects' settings at least four rows. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t51PanelTest {
    @get:Rule
    val compose = createComposeRule()

    private val one = Project(scenes = emptyList(), drums = DrumPattern().toggle(0, 0)).sanitized()

    private fun open(tag: String, p: Project) {
        compose.setContent {
            PocketStudioTheme { LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 3, playing = true, reducedMotion = true), LiveActions(), initialTab = LivePanelTab.Effets) }
        }
        compose.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    /** What is seen of the node, over its height (1: whole; 0: not in view). */
    private fun seen(tag: String): Float = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
        ?.let { it.boundsInRoot.height / it.size.height } ?: 0f

    private fun rise(p: Project = one) {
        open("live_page_BUILD", p)
        val cut = listOf("live_build_up", "live_drop", "live_riser", "live_downlifter").associateWith(::seen).filterValues { it < 0.99f }
        assertEquals("cut or out of view", emptyMap<String, Float>(), cut)
        val dp = compose.density.density
        for (tag in listOf("live_build_up", "live_drop", "live_riser", "live_downlifter")) {
            val h = compose.onNodeWithTag(tag).fetchSemanticsNode().size.height / dp
            assertTrue("$tag is $h dp high", h >= 47.5f)
        }
    }

    @Test fun theNoiseButtonsAreAllSeen() = rise()

    @Test fun theNoiseButtonsAreAllSeenWithASong() = rise(acidTechnoSong())

    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun theNoiseButtonsAreAllSeenOnASmallPhone() = rise()

    @Test @Config(qualifiers = "w400dp-h890dp-xxhdpi") fun theNoiseButtonsAreAllSeenOnATallPhone() = rise()

    private fun fourRows(p: Project = one) {
        open("live_fx_settings", p)
        val rows = listOf(
            "Un effet tenu démarre" to "grid", "Quand on lâche Hachoir, À l'envers, Demi-tempo ou Répéter" to "release",
            "Durée du freinage" to "brake", "Lâché, le freinage repart" to "restart",
        )
        val cut = rows.filter { (title, key) ->
            val t = compose.onAllNodes(hasText(title), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
            seen("live_set_${key}_0") < 0.99f || t == null || t.boundsInRoot.height < t.size.height - 1f
        }.map { it.second }
        assertEquals("rows cut or out of view", emptyList<String>(), cut)
    }

    @Test fun theSettingsShowFourRows() = fourRows()

    @Test fun theSettingsShowFourRowsWithASong() = fourRows(acidTechnoSong())

    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun theSettingsShowFourRowsOnASmallPhone() = fourRows()

    @Test @Config(qualifiers = "w400dp-h890dp-xxhdpi") fun theSettingsShowFourRowsOnATallPhone() = fourRows()

    /** The settings open: a touch on the same button closes them, whatever the panel's height. */
    @Test
    fun theSettingsCloseByTheirButton() {
        open("live_fx_settings", one)
        compose.onNodeWithTag("live_fx_settings_page").assertExists()
        compose.onNodeWithTag("live_fx_settings").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        compose.onNodeWithTag("live_fx_settings_page").assertDoesNotExist()
        compose.onNodeWithTag("live_page_PAD").assertExists()
    }
}
