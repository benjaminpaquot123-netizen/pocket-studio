package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuideFacts
import com.pocketstudio.model.guide.GuideRoles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-73 (C18-rythme-176): a track added to the assistant's song, or copied in it, ducks under the kick like the others. */
class C18t73DuckTest {
    private fun made(): Project {
        val style = StarterWizard.style("retro_techno")!!
        return StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, StarterWizard.Mood.Dark,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
    }

    private fun Project.ducked(id: Int) = InstrumentTrack.mixerChannel(id) in mixer.musicBus!!.members

    @Test
    fun aDuplicatedTrackOfTheAssistantsSongStillDucksUnderTheKick() {
        val p = made()
        val source = p.tracks.first { p.ducked(it.id) }
        val q = p.duplicateTrack(source.id)!!
        val copy = q.tracks.first { t -> p.tracks.none { it.id == t.id } }
        assertTrue("control: the first one ducks", q.ducked(source.id))
        assertTrue("« ${copy.name} », the copy of « ${source.name} », ducks", q.ducked(copy.id))
    }

    @Test
    fun aTrackAddedToTheAssistantsSongDucksUnderTheKick() {
        val p = made()
        val q = NewTracks.add(p, TrackKind.Melody, null, write = true)!!
        val added = q.tracks.first { t -> p.tracks.none { it.id == t.id } }
        assertTrue("« ${added.name} » ducks", q.ducked(added.id))
    }

    /** The sub drop stays out, copied or not. */
    @Test
    fun control_aSubDropStaysOut() {
        val p = made().let { it.addTrack(StarterWizard.SUB_DROP_TRACK)!! }
        val drop = p.tracks.first { it.name == StarterWizard.SUB_DROP_TRACK }
        assertFalse(p.ducked(drop.id))
    }

    /** Copied from « Mes pistes », it stays out too; so does a second one, whose name gets a number. */
    @Test
    fun aCopyOfTheSubDropStaysOut() {
        val p = made().addTrack(StarterWizard.SUB_DROP_TRACK)!!.addTrack(StarterWizard.SUB_DROP_TRACK)!!
        val drops = p.tracks.filter { it.name.startsWith(StarterWizard.SUB_DROP_TRACK) }
        assertTrue("control: a second one", drops.size >= 2)
        drops.forEach { assertFalse("« ${it.name} »", p.ducked(it.id)) }
        val q = p.removeTrack(drops.last().id).duplicateTrack(drops[0].id)!!
        assertFalse(q.ducked(q.tracks.first { t -> t.name.startsWith(StarterWizard.SUB_DROP_TRACK) && t.id != drops[0].id }.id))
    }

    /** The place of a deleted sub drop, taken by a melody, ducks; a melody in the deleted first track's place too. */
    @Test
    fun aTrackInADeletedOnesPlaceDucksUnderTheKick() {
        val p = made().addTrack(StarterWizard.SUB_DROP_TRACK)!!
        val drop = p.tracks.first { it.name == StarterWizard.SUB_DROP_TRACK }.id
        assertTrue(p.removeTrack(drop).addTrack("Lead")!!.ducked(drop))
        val first = made().removeFirstTrack().addTrack("Lead")!!
        assertTrue(first.intoFirstTrack(first.tracks.first { it.name == "Lead" || it.name.startsWith("Lead ") }.id).ducked(0))
    }

    /** Control: a song without the bus gets none. */
    @Test
    fun control_aSongWithoutTheBusGetsNone() {
        val p = Project().addTrack("Lead")!!
        assertNull(p.mixer.musicBus)
        assertNull(p.duplicateTrack(1)!!.removeTrack(1).mixer.musicBus)
    }

    /** A track added is not « the sidechain changed by hand »: the Guide's step does not tick itself, even seen by an older version. */
    @Test
    fun aTrackAddedDoesNotTickTheGuidesSidechainStep() {
        val p = made()
        val bus = p.mixer.musicBus!!
        val older = p.copy(guide = p.guide.copy(seen = mapOf("sidechain" to 31 * p.mixer.sidechainKey + bus.hashCode())))
        val now = GuideActions.withBaseline(p.copy(guide = p.guide.copy(seen = emptyMap())))
        for (seen in listOf(older, now)) {
            fun ticks(q: Project) = GuideFacts.of(q).holds("changed:sidechain", GuideRoles.SONG)
            assertFalse("nothing done", ticks(seen))
            assertFalse("a track added", ticks(seen.addTrack("Lead")!!))
            assertFalse("a track copied", ticks(seen.duplicateTrack(seen.tracks.first().id)!!))
            assertFalse("a track deleted", ticks(seen.removeTrack(seen.tracks.first().id)))
            val byHand = seen.addTrack("Lead")!!.let { it.copy(mixer = it.mixer.copy(musicBus = it.mixer.musicBus!!.copy(depth = 0.77f))) }
            assertTrue("control: the duck changed by hand", ticks(byHand))
        }
    }

    /** A duck set by the Guide can still be brought back (« Ramener ») after a track was added, which ducks before and after. */
    @Test
    fun theGuidesDuckComesBackAfterATrackIsAdded() {
        val p = made()
        val set = GuideActions.withTrackEdit(p, p.copy(mixer = p.mixer.copy(musicBus = p.mixer.musicBus!!.copy(depth = 0.77f))), at = 1L)
        val line = set.guide.history.single().id
        assertEquals("control: without a track added", p.mixer.musicBus, GuideActions.tryRevert(set, line, 2L).project.mixer.musicBus)
        val added = set.addTrack("Lead")!!.sanitized()
        val back = GuideActions.tryRevert(added, line, 2L)
        assertNull(back.problem)
        assertEquals(p.mixer.musicBus!!.depth, back.project.mixer.musicBus!!.depth, 0f)
        assertTrue(back.project.ducked(added.tracks.first { t -> p.tracks.none { it.id == t.id } }.id))
    }
}
