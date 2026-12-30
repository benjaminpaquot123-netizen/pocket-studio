package com.pocketstudio.app.rhythm

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.app.session.PartSheet
import com.pocketstudio.app.session.partSheetUi
import com.pocketstudio.app.session.t1808Model
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.partEnergy
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** T18-08 (V2-052, V2-158): an energy a part cannot have changes nothing, and the sheet and the notice say the true reason. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T1808EnergySaidTest {
    @get:Rule val compose = createComposeRule()
    private val screens = TestScreens()

    @After
    fun close() = screens.closeAll()

    private val drumsOnly = Project(drums = DrumPattern(steps = 16).toggle(0, 0).toggle(1, 4)).sanitized().renameScene(0, "Drop").copy(song = listOf(SongPart(0, 4))).sanitized()

    private fun withTrackOf(name: String, pitch: Int): Project {
        val p = drumsOnly.addTrack(name)!!
        return p.withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 4, pitch))))).sanitized()
    }

    private fun show(p: Project): RhythmViewModel {
        val vm = screens.t1808Model(p)
        compose.setContent {
            val q by vm.project.collectAsState()
            PocketStudioTheme { partSheetUi(q, 0)?.let { PartSheet(it, onIntent = { i -> vm.partIntent(0, i) }, close = {}, project = q) } }
        }
        return vm
    }

    private fun touch(tag: String): String {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
        return compose.onAllNodesWithTag("part_sheet_done").fetchSemanticsNodes().firstOrNull()?.config?.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()
    }

    /** The level [level] is refused on [p]: nothing changed, and the line and the notice say why ([words]). */
    private fun refused(p: Project, level: Int, words: String) {
        val vm = show(p)
        val before = vm.project.value
        val line = touch("part_energy_$level")
        assertFalse("« $line »", "Fait" in line)
        assertTrue("the sheet: « $line »", words in line)
        assertEquals("nothing half done", before, vm.project.value)
        assertEquals("the notice says the same", line, vm.notice.value)
        assertEquals(null, vm.done.value)
    }

    /** V2-052: « Je touche l'énergie 4 et elle ne peut pas monter : la feuille dit la vraie raison, jamais « Fait ». » */
    @Test
    fun energyFourWithEveryPartTakenSaysSo() =
        refused(drumsOnly.copy(scenes = drumsOnly.allScenes + List(Scene.MAX - 1) { i -> drumsOnly.allScenes[0].copy(label = "S$i") }).sanitized(), 4, "24")

    /** V2-158: « Je choisis une énergie impossible : la feuille me dit tout de suite pourquoi. » */
    @Test
    fun energyOneOnDrumsAloneSaysThereIsNothingElse() = refused(drumsOnly, 1, "batterie")

    @Test
    fun energyTwoOnDrumsAloneSaysThereIsNothingElse() = refused(drumsOnly, 2, "batterie")

    @Test
    fun energyTwoWithoutABassSaysThereIsNone() = refused(withTrackOf("Lead", 72), 2, "pas de basse")

    @Test
    fun energyOneWithTheBassAloneSaysItWouldBeSilent() {
        // The drums go, the bass stays (GestureBudgetTest#energyIsTwoGestures): said as the energy 2 it is, and why not 1.
        val vm = show(withTrackOf("Basse", 36))
        val line = touch("part_energy_1")
        assertEquals(2, vm.project.value.partEnergy(0))
        assertTrue("« $line »", "énergie 2" in line && "énergie 1 coupe la batterie et la basse" in line)
        assertEquals("the bar says the same", line, vm.done.value)
        // Nothing more to take away: refused, and why.
        val calm = vm.project.value
        val again = touch("part_energy_1")
        assertEquals(calm, vm.project.value)
        assertTrue("« $again »", "Fait" !in again && "énergie 1 coupe la batterie et la basse" in again)
    }

    /** The levels it can have still say « Fait », and the one already lit says nothing (C18T-69). */
    @Test
    fun controlTheLevelsItCanHaveAreDone() {
        val vm = show(withTrackOf("Basse", 36))
        assertEquals("", touch("part_energy_3"))
        assertTrue("Fait" in touch("part_energy_2"))
        assertEquals(2, vm.project.value.partEnergy(0))
        assertTrue("Fait" in touch("part_energy_4"))
        assertEquals(4, vm.project.value.partEnergy(0))
    }

    /** The whole part at once: a piece that cannot follow is never said done. */
    @Test
    fun theWholePartSaysThatAPieceCouldNotFollow() {
        val p = drumsOnly.copy(
            scenes = drumsOnly.allScenes + List(Scene.MAX - 1) { i -> drumsOnly.allScenes[0].copy(label = if (i == 0) "Drop +" else if (i == 1) "Drop 2" else "S$i", drums = drumsOnly.drums.toggle(2, i % 16)) },
            song = listOf(SongPart(0, play = mapOf(SongPart.DRUMS to 1)), SongPart(2)),
        ).sanitized()
        assertEquals(4, p.partEnergy(0))
        val vm = screens.t1808Model(p)
        vm.partIntent(0, PartIntent.WholeEnergy(4))
        assertEquals(p.song, vm.project.value.song)
        assertTrue("« ${vm.notice.value} »", "24" in vm.notice.value.orEmpty())
        assertEquals(null, vm.done.value)
    }

    /** V2-158: « Je choisis une énergie impossible : la feuille me dit tout de suite pourquoi. » (no scroll needed, even lying down) */
    @Test
    @Config(qualifiers = "w780dp-h360dp-land")
    fun theReasonIsOnTheScreenWhenThePhoneLiesDown() {
        show(Project(drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().copy(song = listOf(SongPart(0))).sanitized())
        repeat(2) {
            touch("part_energy_1")
            compose.onNodeWithTag("part_sheet_done").assertIsDisplayed()
        }
    }

    /** V2-158: the 808 of a pad is a bass: what lacks is a free part to play it alone. */
    @Test
    fun energyTwoOnAn808WithEveryPartTakenSaysSo() {
        val p = drumsOnly.copy(padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808))).sanitized()
        refused(p.copy(scenes = p.allScenes + List(Scene.MAX - 1) { i -> p.allScenes[0].copy(label = "S$i") }).sanitized(), 2, "24")
    }

    /** V2-158: a recorded loop plays on its own: the energy 1 is not refused as if nothing else played. */
    @Test
    fun energyOneOnDrumsAndARecordingLeavesTheRecording() {
        val clip = AudioClip("loop.wav", "Boucle", seconds = 2.0, loopSteps = 16, scene = 0)
        val vm = show(drumsOnly.copy(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(0, "Boucle", clip = clip))).sanitized())
        val line = touch("part_energy_1")
        assertTrue("« $line »", "Fait : énergie 1" in line)
        assertEquals(1, vm.project.value.partEnergy(0))
    }
    /** V2-158: a recording is not a bass: « 2 » is refused, and the reason does not deny what plays. */
    @Test
    fun energyTwoOnDrumsAndARecordingSaysThereIsNoBass() {
        val clip = AudioClip("loop.wav", "Boucle", seconds = 2.0, loopSteps = 16, scene = 0)
        refused(drumsOnly.copy(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(0, "Boucle", clip = clip))).sanitized(), 2, "pas de basse")
    }

    /** V2-158: « 1 » then « 2 »: with nothing but the recording left, « 2 » is not said done either. */
    @Test
    fun energyTwoAfterOneOnARecordingSaysThereIsNoBass() {
        val clip = AudioClip("loop.wav", "Boucle", seconds = 2.0, loopSteps = 16, scene = 0)
        val vm = show(drumsOnly.copy(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(0, "Boucle", clip = clip))).sanitized())
        touch("part_energy_1")
        val line = touch("part_energy_2")
        assertTrue("« $line »", "pas de basse" in line)
        assertEquals(1, vm.project.value.partEnergy(0))
    }
}
