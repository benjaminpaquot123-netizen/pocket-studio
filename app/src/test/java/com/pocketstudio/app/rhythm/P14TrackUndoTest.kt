package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Note
import com.pocketstudio.model.Project
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** P-14: adding, deleting and emptying a track says it, and « Annuler » comes back to the right one. */
@RunWith(RobolectricTestRunner::class)
class P14TrackUndoTest : P14Vm() {
    private fun four(): Project = generateSequence(Project()) { it.addTrack("Piste") }.elementAt(3)

    /** V2-192: « Je supprime une piste : la voisine est choisie ; Annuler choisit la piste revenue. » */
    @Test
    fun deletingATrackChoosesItsNeighbourAndUndoChoosesItAgain() {
        val vm = open(four())
        val (a, b, c) = vm.project.value.tracks.map { it.id }
        vm.selectTrack(b)
        vm.removeTrack(b)
        assertEquals("the neighbour", c, vm.selectedTrack.value)
        vm.undo()
        assertEquals("the track that came back", b, vm.selectedTrack.value)
        vm.selectTrack(c)
        vm.removeTrack(c)
        assertEquals("the last one: the one before it", b, vm.selectedTrack.value)
        vm.undoDone()
        assertEquals("« Annuler » of the message too", c, vm.selectedTrack.value)
        // Another one than the track shown: the choice stays, then the one that comes back is shown.
        vm.selectTrack(c)
        vm.removeTrack(a)
        assertEquals(c, vm.selectedTrack.value)
        vm.undo()
        assertEquals(a, vm.selectedTrack.value)
    }

    /** V2-192, the first track: it is only hidden, the next one listed is chosen. */
    @Test
    fun deletingTheFirstTrackChoosesTheNextOneAndUndoChoosesItAgain() {
        val vm = open(four())
        val a = vm.project.value.tracks.first().id
        vm.selectTrack(0)
        vm.deleteTrack(0)
        assertTrue(vm.project.value.firstTrackDeleted)
        assertEquals(a, vm.selectedTrack.value)
        vm.undo()
        assertFalse(vm.project.value.firstTrackDeleted)
        assertEquals(0, vm.selectedTrack.value)
    }

    /** Control: an undo that brings no track back leaves the choice alone. */
    @Test
    fun anUndoThatBringsNoTrackBackLeavesTheChoiceAlone() {
        val vm = open(four())
        val (a, b) = vm.project.value.tracks.map { it.id }
        vm.renameTrack(a, "Autre")
        vm.selectTrack(b)
        vm.undo()
        assertEquals(b, vm.selectedTrack.value)
    }

    /** V2-334: « J'ajoute une piste vide : un message le dit. » */
    @Test
    fun anEmptyTrackAddedIsSaid() {
        val vm = open(Project())
        vm.addTrack()
        val name = vm.project.value.track(vm.selectedTrack.value).name
        assertTrue("nothing said", vm.done.value != null)
        assertTrue("« ${vm.done.value} » does not name « $name »", name in vm.done.value!!)
        vm.undoDone()
        assertEquals(1, vm.project.value.instrumentTracks.size)
        assertNull(vm.done.value)
    }

    /** V2-334, « + Piste » with a kind chosen and no melody: an empty track too. */
    @Test
    fun anEmptyTrackOfAKindIsSaid() {
        com.pocketstudio.model.TrackKind.entries.forEach { kind ->
            val vm = open(Project())
            vm.addTrackOf(kind, write = false)
            val name = vm.project.value.track(vm.selectedTrack.value).name
            assertEquals("$kind", "Piste « ${com.pocketstudio.model.DefaultNames.shown(name)} » ajoutée.", vm.done.value)
            vm.undoDone()
            assertEquals("$kind", 1, vm.project.value.instrumentTracks.size)
        }
    }

    /** V2-195: « Je vide une piste : un message dit combien de notes sont parties, avec Annuler. » */
    @Test
    fun emptyingATrackSaysHowManyNotesWent() {
        val p = Project().addTrack("Piste")!!
        val id = p.tracks.single().id
        val vm = open(p.withTrack(p.track(id).let { it.copy(notes = it.notes.copy(notes = listOf(Note(0, 2, 60), Note(4, 2, 62), Note(8, 2, 64)))) }))
        assertEquals(0, vm.selectedTrack.value)
        vm.clearTrackNotes(id)
        assertEquals(0, vm.project.value.track(id).notes.notes.size)
        assertEquals("Notes effacées : 3", vm.done.value)
        vm.undoDone()
        assertEquals(3, vm.project.value.track(id).notes.notes.size)
        // An empty one: nothing went, nothing is said.
        vm.clearTrackNotes(0)
        assertNull(vm.done.value)
    }

    /** C18-rythme-115: « Annuler me ramène sur une autre piste : l'arpégiateur montré allumé joue sur elle. » */
    @Test
    fun theArpeggiatorShownOnPlaysOnTheTrackUndoComesBackTo() {
        val vm = open(Project())
        vm.addTrack()
        val added = vm.selectedTrack.value
        assertTrue(added != 0)
        vm.setArp(vm.play.value.arp.copy(on = true))
        assertEquals("setup: on the new track", true, lastArp(added))
        vm.undo()
        assertEquals(0, vm.selectedTrack.value)
        assertTrue("setup: the switch is still shown on", vm.play.value.arp.on)
        assertEquals("the switch is on, the track shown plays without it", true, lastArp(0))
    }

    /** Whether the arpeggiator last sent to [track] is on; null: never sent. */
    private fun lastArp(track: Int): Boolean? = synchronized(sink.posted) { sink.posted.toList() }
        .lastOrNull { it[1] == EXPRESSION && (it[3] as Int) == (NativeEngine.EXPR_ARP_ON or (track shl 16)) }?.let { (it[2] as Float) > 0.5f }

    private companion object { const val EXPRESSION = 60 }
}
