package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Progression
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** REP-GEL, S-59-3: new chords leave a line made by hand where it is, and the app says which. */
@RunWith(RobolectricTestRunner::class)
class RepGelChordsSaidTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun close() = screens.closeAll()

    private fun opened(p: Project): RhythmViewModel = screens.open { RhythmViewModel(app) }.also { vm ->
        vm.session.edit { p }
        vm.dismissNotice()
    }

    private val line = NoteClip(notes = listOf(Note(0, 48, 48), Note(96, 48, 55)))

    /** A song made by hand: a melody, a bass, the 303. */
    private fun byHand(): Project {
        val p = Project().sanitized().addTrack("Basse")!!
        val steps = p.acid.steps.mapIndexed { i, s -> if (i % 4 == 0) AcidStep(gate = true) else s }
        return p.withTrack(p.track(0).copy(name = "Synthé", notes = line)).let { it.withTrack(it.track(1).copy(notes = line)) }
            .copy(acid = p.acid.copy(steps = steps)).sanitized().copy(scenes = listOf(Scene(), Scene())).switchScene(0)
            // Two parts, so the second one gets another chord than the first.
            .let { it.copy(scenes = listOf(it.scenes[0], it.scenes[0]), song = listOf(SongPart(0), SongPart(1))) }.sanitized()
    }

    private fun said(vararg names: String) = tr("Ces accords ne changent pas les notes de : %s.", names.joinToString())

    @Test
    fun theLinesMadeByHandAreNamed() {
        val vm = opened(byHand())
        vm.tryProgression(Progression.Pop)
        assertEquals(said("Synthé", "Basse", tr("Ligne acide (Acid 303)")), vm.notice.value)
        assertEquals(line.notes, vm.project.value.track(1).notes.notes)
    }

    @Test
    fun itIsSaidOnceAndNotForATrackIUntickMyself() {
        val vm = opened(byHand())
        vm.setFollowsChords(1, true)
        vm.tryProgression(Progression.Pop)
        assertEquals(said("Synthé", tr("Ligne acide (Acid 303)")), vm.notice.value)
        vm.dismissNotice()
        vm.tryProgression(Progression.Sad)
        assertNull(vm.notice.value)
        vm.setFollowsChords(1, false)
        assertNull(vm.notice.value)
    }

    @Test
    fun control_aSongOfTheAssistantThatFollowsSaysNothing() {
        val style = StarterWizard.style("trap")!!
        val vm = opened(StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized())
        vm.tryProgression(Progression.Sad)
        assertNull(vm.notice.value)
    }

    /** The assistant's 808 follows, the one on the pad of a song made by hand does not. */
    @Test
    fun the808OfASongMadeByHandIsNamed() {
        val style = StarterWizard.style("trap")!!
        val p = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()
        val vm = opened(p.copy(style = null).sanitized())
        vm.tryProgression(Progression.Sad)
        assertTrue(vm.notice.value.orEmpty(), vm.notice.value.orEmpty().contains(tr("Basse 808")))
    }
}
