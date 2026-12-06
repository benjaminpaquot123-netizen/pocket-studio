package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertTextContains
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.mixer.MixerActions
import com.pocketstudio.app.mixer.SendSliders
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Lot L28-TUTO-1, DIALOG-04 (tester: « effects_box_20 | send_20_0 | incompris »): during house's reverb step (the clap
 * and the chords), the user opens the chords' effects box by themselves while the step pointed at the clap's. « Quand
 * je règle un envoi dans la boîte d'effets d'une piste, l'aide parle de cette piste-là, pas d'un autre instrument. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class L28TutoSendBoxTest {
    @get:Rule
    val compose = createComposeRule()

    private class MemoryStore : TutoStore {
        val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) {
            if (progress == null) saved.remove(projectId) else saved[projectId] = progress
        }
    }

    private class Player : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean = true
        override fun stop() {}
        override fun heard(): Long = 0L
    }

    private val scope = MainScope()

    @After
    fun end() {
        scope.cancel()
        TutoHints.reset()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    @Test
    fun dialog04_theBoxTheUserOpenedHasItsOwnStripsNoteAndDottedSend() {
        val target = TutoTarget.of("house")!!
        val song = target.song.copy(mixer = target.song.mixer.copy(channels = target.song.mixer.channels.map { c -> c.copy(sends = c.sends.map { 0f }) }))
        val flow = MutableStateFlow<Project>(song)
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Player(), debounceMs = 10,
        )
        idle()
        c.start("house", TutoLevel.Pro)
        val ch = c.ui.value!!.chapters.indexOfFirst { it.steps.any { s -> s.id == "reverb" } }
        c.goTo(ch, c.ui.value!!.chapters[ch].steps.indexOfFirst { it.id == "reverb" })
        idle(100)
        assertEquals("reverb", c.ui.value!!.current.id)
        val go = c.place()!!
        val first = go.effects!!
        val bus = go.send!!
        val chans = TutoChecks.sendChannels(flow.value, bus, c.ui.value!!.current)
        val other = chans.first { it != first }
        // As AppRoot sets them at the step's start: the box the step points at, and the note.
        TutoHints.active = true
        TutoHints.send = first to bus
        TutoHints.sendNote = c.sendNote(flow.value)
        val sends = flow.value.mixer.channels[other].sends
        compose.setContent { PocketStudioTheme { SendSliders(other, sends, MixerActions()) } }
        compose.waitForIdle()
        // The other strip's box, opened by hand: its send dotted, the note says « here » for it, not for the first.
        compose.onNodeWithTag("tuto_send_$bus").assertExists()
        val note = compose.onAllNodesWithTag("tuto_send_note").fetchSemanticsNodes()
        assertEquals("one note in the box", 1, note.size)
        val text = note.single().config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString { it.text }
        assertTrue("the note is about this box's strip: $text", Regex("à régler ici").findAll(text).count() == 1)
        compose.onNodeWithTag("tuto_send_note").assertTextContains(" : à régler ici", substring = true)
        val here = text.split(" · ").single { "à régler ici" in it }
        assertTrue("« here » names the open strip, not the one the step pointed at: $text", "ensuite" in text && here.isNotBlank())
        TutoHints.send = other to bus
        assertEquals("the same « here » as when the step itself opened this box", c.sendNote(flow.value), text)
    }

    private fun controllerOn(stepId: String): Pair<TutoController, MutableStateFlow<Project>> {
        val target = TutoTarget.of("house")!!
        val song = target.song.copy(mixer = target.song.mixer.copy(channels = target.song.mixer.channels.map { c -> c.copy(sends = c.sends.map { 0f }) }))
        val flow = MutableStateFlow<Project>(song)
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Player(), debounceMs = 10,
        )
        idle()
        c.start("house", TutoLevel.Pro)
        val ch = c.ui.value!!.chapters.indexOfFirst { it.steps.any { s -> s.id == stepId } }
        c.goTo(ch, c.ui.value!!.chapters[ch].steps.indexOfFirst { it.id == stepId })
        idle(100)
        assertEquals(stepId, c.ui.value!!.current.id)
        return c to flow
    }

    /**
     * DIALOG-08 (tester: « effects_box_7 | send_7_1 | affichage »): « Quand je monte un envoi pendant le tuto, la carte
     * du tuto reste visible et confirme l'étape. » The effects box is a window over the tutorial's panel: the step's
     * card is in it, and says the step is done once the send is up (even after the step went on to the next one).
     */
    @Test
    fun dialog08_theEffectsBoxCarriesTheTutorialsCardAndConfirmsTheStep() {
        val (c, flow) = controllerOn("lead_delay")
        val go = c.place()!!
        val ch = go.effects!!
        val bus = go.send!!
        TutoHints.active = true
        TutoHints.send = ch to bus
        TutoHints.sendNote = c.sendNote(flow.value)
        val channel = androidx.compose.runtime.mutableStateOf(flow.value.mixer.channels[ch])
        compose.setContent { PocketStudioTheme { com.pocketstudio.app.mixer.EffectsBox(ch, channel.value, MixerActions()) } }
        compose.waitForIdle()
        compose.onNodeWithTag("tuto_box_card").assertExists()
        compose.onNodeWithTag("tuto_box_card", useUnmergedTree = true).assertTextContains("Envoi", substring = true)
        // The send made: the project changes, the note is read again (AppRoot), the step ticks and goes on.
        flow.value = flow.value.copy(mixer = flow.value.mixer.copy(channels = flow.value.mixer.channels.mapIndexed { i, s ->
            if (i == ch) s.copy(sends = s.sends.mapIndexed { b, v -> if (b == bus) 0.5f else v }) else s
        }))
        idle(200)
        channel.value = flow.value.mixer.channels[ch]
        TutoHints.sendNote = c.sendNote(flow.value)
        compose.waitForIdle()
        compose.onNodeWithTag("tuto_box_card").assertExists()
        compose.onNodeWithTag("tuto_box_card", useUnmergedTree = true).assertTextContains("✓", substring = true)
    }
}
