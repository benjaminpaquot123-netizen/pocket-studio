package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuideChange
import com.pocketstudio.model.guide.GuideTrack
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-58: what a track leaves behind in the song, or takes with it. */
class P58TracksTest {
    private fun withTrack(): Pair<Project, Int> = Project().addTrack()!!.let { it to it.tracks.last().id }

    private fun line(id: String, before: List<String>, after: List<String>) = GuideChange(
        GuideTrack.MASTER, GuideChange.PART, "${GuideActions.MUTED}0:0",
        JsonArray(before.map(::JsonPrimitive)), JsonArray(after.map(::JsonPrimitive)), 1L, id = id,
    )

    /** S-73-4: a line that only said where the deleted track is silent goes with it. */
    @Test
    fun aLineOnlyAboutTheDeletedTracksSilencesGoes() {
        val (p, id) = withTrack()
        val q = p.copy(guide = p.guide.copy(history = listOf(line("c1", emptyList(), listOf(SongPart.inst(id))))))
        assertEquals(emptyList<GuideChange>(), q.removeTrack(id).guide.history)
    }

    /** The line that also silences another track stays, for that one. */
    @Test
    fun control_aLineAboutAnotherTrackTooStays() {
        val (p, id) = withTrack()
        val q = p.copy(guide = p.guide.copy(history = listOf(line("c1", emptyList(), listOf(SongPart.inst(id), "drums")))))
        assertEquals(listOf(JsonArray(listOf(JsonPrimitive("drums")))), q.removeTrack(id).guide.history.map { it.after })
    }

    /** S-90-3: a version of the song put aside, back: the copied track is silent where its model is. */
    @Test
    fun theCopyIsSilentWhereItsModelIsInAVersionKept() {
        val (base, id) = withTrack()
        val key = SongPart.inst(id)
        val silent = base.copy(song = listOf(SongPart(0, muted = setOf(key)), SongPart(0))).sanitized()
        val kept = silent.copy(songVersions = listOf(SongVersion(at = 1L, song = silent.song)), song = listOf(SongPart(0)))
        val d = kept.duplicateTrackInSong(id)!!
        val copy = SongPart.inst(d.tracks.map { it.id }.first { n -> kept.tracks.none { it.id == n } })
        val back = d.restoreVersion(0, 2L)
        assertFalse("the model", back.song[0].plays(key))
        assertFalse("the copy, part 1", back.song[0].plays(copy))
        assertTrue("the copy, part 2", back.song[1].plays(copy))
    }

    /** A track with a curve on an effect, its song kept, then another effect there ([swapped]), copied; the version back: the copy's curves. */
    private fun copyCurves(swapped: Boolean): List<AutomationLane> {
        val (base, id) = withTrack()
        val ch = InstrumentTrack.mixerChannel(id)
        fun Project.on(type: EffectType) = copy(mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c ->
            if (i == ch) c.copy(inserts = listOf(Insert.of(type)) + c.inserts.drop(1)) else c
        }))
        val curve = AutomationLane(AutoTarget(AutoTarget.INSERT_PARAM, ch, 0, 0), songValues = listOf(0.2f, 0.8f))
        val kept = base.on(EffectType.EQ).copy(song = listOf(SongPart(0)), automation = listOf(curve)).sanitized().withVersionKept(SongVersion.BEFORE_TAKE, 1L)
        val now = if (swapped) kept.on(EffectType.CHORUS).copy(automation = emptyList()) else kept
        val d = now.copy(song = listOf(SongPart(0), SongPart(0))).duplicateTrackInSong(id)!!
        val copy = InstrumentTrack.mixerChannel(d.tracks.map { it.id }.first { n -> kept.tracks.none { it.id == n } })
        return d.restoreVersion(0, 2L).automation.filter { it.target.ch == copy }
    }

    /** S-90-3: the curve of an effect replaced since does not come back on the copy's new effect, as on the model. */
    @Test
    fun theCopyKeepsNoCurveOfAnEffectReplacedSince() {
        assertEquals(emptyList<AutomationLane>(), copyCurves(swapped = true))
    }

    /** The effect still there: its curve comes back on the copy too. */
    @Test
    fun control_theCopyHasTheCurveOfAnEffectStillThere() {
        assertEquals(1, copyCurves(swapped = false).size)
    }

    /** S-70-1: in 3/4 and in 2/4, the first track added to an empty project loops over the part, not over 16 steps. */
    @Test
    fun theFirstTrackAddedIsAsLongAsThePart() {
        for (beats in 2..3) for (gone in listOf(false, true)) for (bars in 1..2) {
            val new = Project(firstTrackHidden = gone).withBeatsPerBar(beats)
            val p = if (bars == 1) new else new.copy(drums = new.drums.copy(steps = beats * 4 * bars))
            val steps = beats * 4 * bars
            val q = p.addTrack()!!
            assertEquals("$beats/4, $bars bar(s), first track gone: $gone", steps, q.tracks.last().notes.steps)
            assertEquals("$beats/4, $bars bar(s), saved", steps, q.sanitized().tracks.last().notes.steps)
        }
    }
}
