package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectJson
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.activeFx
import com.pocketstudio.model.matchingFx
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** S-60-1: « Je change d'ambiance d'effets ou je touche « Aucun » : l'appli ne me demande confirmation que si j'ai réglé des effets moi-même. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class RepRestesMixAmbienceTest {
    @get:Rule val compose = createComposeRule()

    private val applied = ArrayList<Pair<Int, String>>()

    @After fun noCurves() { PlayedCurves.ui = null }

    /** A song of the assistant, saved and opened again. */
    private val song: Project by lazy {
        val style = StarterWizard.STYLES.first { it.id == "techno" }
        val parts = StarterWizard.Part.entries.mapNotNull { part -> StarterWizard.soundsFor(part, style).firstOrNull()?.let { part to it } }.toMap()
        val made = StarterWizard.build(style, style.lines.associate { it.role to null }, style.melody.mood, parts)
        ProjectJson.decode(ProjectJson.encode(made))
    }

    /** A strip the assistant gave effects of its own, that are no ready-made ambience. */
    private fun strips() = song.mixer.channels.withIndex().filter { (_, c) -> c.matchingFx() == null && (c.activeFx() > 0 || c.sends.any { it > 0f }) }

    private fun curved(ch: Int, slot: Int? = null) = song.automation.any { it.target.kind == AutoTarget.INSERT_PARAM && it.target.ch == ch && (slot == null || it.target.slot == slot) }

    private fun panel(ch: Int, channel: Channel, lanes: List<AutomationLane> = song.automation) {
        PlayedCurves.ui = AutomationUi(lanes, 16)
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    QuickFxPanel(ch, channel, QuickFxActions(applyFx = { c, id -> applied += c to id }))
                }
            }
        }
        compose.waitForIdle()
    }

    private fun touch(id: String) {
        compose.onNodeWithTag("fx_preset_$id").performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun asked(times: Int) = compose.onAllNodesWithTag("fx_overwrite").assertCountEquals(times)

    @Test
    fun theAssistantsOwnEffectsAreReplacedWithoutAQuestion() {
        val (ch, c) = strips().first { (i, _) -> !curved(i) }
        panel(ch, c)
        touch("underwater")
        asked(0)
        assertEquals(listOf(ch to "underwater"), applied.toList())
    }

    @Test
    fun noneTakesThemOffWithoutAQuestion() {
        val (ch, c) = strips().first { (i, _) -> !curved(i) }
        panel(ch, c)
        touch("none")
        asked(0)
        assertEquals(listOf(ch to "none"), applied.toList())
    }

    /** The assistant's own curve on its own filter goes without a question either; « Annuler » gives it back. */
    @Test
    fun theAssistantsOwnCurveAsksNothing() {
        val (ch, c) = strips().first { (i, _) -> curved(i) }
        panel(ch, c)
        touch("none")
        asked(0)
        assertEquals(1, applied.size)
    }

    @Test
    fun control_oneKnobTurnedByHandAsks() {
        val (ch, c) = strips().first { (i, _) -> !curved(i) }
        panel(ch, c.copy(macros = c.macros.mapIndexed { i, v -> if (i == 0) 1f - v * 0.9f else v }))
        touch("underwater")
        asked(1)
        assertTrue(applied.isEmpty())
    }

    @Test
    fun control_oneSendMovedByHandAsks() {
        val (ch, c) = strips().first { (i, _) -> !curved(i) }
        panel(ch, c.copy(sends = c.sends.mapIndexed { i, v -> if (i == 0) v + 0.11f else v }))
        touch("none")
        asked(1)
    }

    @Test
    fun control_anEffectOfTheirsSwitchedOffAsks() {
        val (ch, c) = strips().first { (i, c) -> !curved(i) && c.inserts.any { it.effect != EffectType.NONE } }
        val at = c.inserts.indexOfFirst { it.effect != EffectType.NONE }
        panel(ch, c.copy(inserts = c.inserts.mapIndexed { i, ins -> if (i == at) ins.copy(bypass = !ins.bypass) else ins }))
        touch("underwater")
        asked(1)
    }

    /** A curve drawn over by hand: the question says it goes. */
    @Test
    fun control_aCurveRedrawnByHandAsks() {
        val (ch, c) = strips().first { (i, _) -> curved(i) }
        panel(ch, c, song.automation.map { if (it.target.kind == AutoTarget.INSERT_PARAM && it.target.ch == ch) it.withSongPoint(1, 0.123f) else it })
        touch("none")
        asked(1)
    }

    /** The volume, the balance and « Son » are no effect: they change nothing to it. */
    @Test
    fun theVolumeMovedIsNoEffectSetByHand() {
        val (ch, c) = strips().first { (i, _) -> !curved(i) }
        panel(ch, c.copy(volume = 0.31f, pan = 0.2f))
        touch("underwater")
        asked(0)
    }

    /** A project saved before the mark: nothing says who set its effects, the question is asked as before. */
    @Test
    fun control_aProjectOfBeforeAsks() {
        val (ch, _) = strips().first { (i, _) -> !curved(i) }
        val old = ProjectJson.decode(ProjectJson.encode(song).replace(Regex(",\\s*\"fxMade\":\\s*-?\\d+"), ""))
        panel(ch, old.mixer.channels[ch])
        touch("underwater")
        asked(1)
    }
}
