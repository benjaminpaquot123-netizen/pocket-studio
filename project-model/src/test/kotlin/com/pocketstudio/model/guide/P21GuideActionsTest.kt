package com.pocketstudio.model.guide

import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Test

/** P-21, V2-391: a sound chosen by hand is a line of its track's history, that « Ramener » takes back. */
class P21GuideActionsTest {
    private val key = "inst:0"
    private val first = Project()
    private val sounds = SoundLibrary.SYNTH.filter { it.sound != first.track(0).synth }.take(2)

    private fun chosen(p: Project, n: Int, name: String = sounds[n].name) =
        p.withTrack(p.track(0).copy(engine = InstrumentTrack.ENGINE_SYNTH, synth = sounds[n].sound, name = name))

    @Test
    fun aSoundChosenIsOneLineAndComesBackWithItsName() {
        val after = chosen(first, 0)
        val kept = GuideActions.withSoundEdit(first, after, key, 10_000)
        val lines = GuideHistory.lines(kept.guide.historyOf(key))
        assertEquals(1, lines.size)
        assertEquals(false, lines[0].byGuide)
        val back = GuideActions.tryRevert(kept, lines[0].id, 20_000)
        assertEquals(null, back.problem)
        assertEquals(first.track(0), back.project.track(0))
        assertEquals(true, GuideHistory.lines(back.project.guide.historyOf(key)).single().reverted)
    }

    @Test
    fun theNotesAndTheLayersAreNotTheSound() {
        val kept = GuideActions.withSoundEdit(first, chosen(first, 0), key, 10_000)
        val later = kept.withTrack(kept.track(0).copy(color = first.track(0).color + 1, followChords = !(first.track(0).followChords ?: false)))
        val back = GuideActions.tryRevert(later, kept.guide.history.first().id, 20_000).project.track(0)
        assertEquals(first.track(0).synth, back.synth)
        assertEquals(later.track(0).color, back.color)
        assertEquals(later.track(0).followChords, back.followChords)
    }

    @Test
    fun aNameTypedSinceStays() {
        val kept = GuideActions.withSoundEdit(first, chosen(first, 0), key, 10_000)
        val named = kept.withTrack(kept.track(0).copy(name = "Ma basse"))
        val back = GuideActions.tryRevert(named, kept.guide.history.first().id, 20_000)
        assertEquals(null, back.problem)
        assertEquals("Ma basse", back.project.track(0).name)
        assertEquals(first.track(0).synth, back.project.track(0).synth)
    }

    @Test
    fun soundsTriedInARowAreOneLineBackToTheFirst() {
        val one = GuideActions.withSoundEdit(first, chosen(first, 0), key, 10_000)
        val two = GuideActions.withSoundEdit(one, chosen(one, 1), key, 10_300)
        val line = GuideHistory.lines(two.guide.historyOf(key)).single()
        assertEquals(first.track(0), GuideActions.tryRevert(two, line.id, 20_000).project.track(0))
        // Later on, it is another choice.
        val apart = GuideActions.withSoundEdit(one, chosen(one, 1), key, 60_000)
        assertEquals(2, GuideHistory.lines(apart.guide.historyOf(key)).size)
        // Back to the first sound at once: nothing was chosen in the end.
        val none = GuideActions.withSoundEdit(one, one.withTrack(first.track(0)), key, 10_300)
        assertEquals(emptyList<GuideChange>(), none.guide.historyOf(key))
    }

    @Test
    fun aSoundChangedSinceIsNotErased() {
        val one = GuideActions.withSoundEdit(first, chosen(first, 0), key, 10_000)
        assertNotEquals(null, GuideActions.tryRevert(chosen(one, 1), one.guide.history.first().id, 20_000).problem)
    }

    @Test
    fun theSameSoundLeavesNoLine() {
        val renamed = first.withTrack(first.track(0).copy(name = "Ma basse"))
        assertSame(renamed, GuideActions.withSoundEdit(first, renamed, key, 10_000))
    }
}
