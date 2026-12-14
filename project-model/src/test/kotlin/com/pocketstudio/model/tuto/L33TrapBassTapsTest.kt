package com.pocketstudio.model.tuto

import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L33, REV-202: the trap course's 808 held each note to one cell before the next: long and tied, it did not « tap ».
 * Acceptance: la 808 du trap tape dans le tuto. Every held 808 note (longer than two cells) that does not glide
 * stops at least two cells before the next note starts; short hits and the glides (a note held under the next) stay.
 */
class L33TrapBassTapsTest {
    @Test
    fun the808LeavesRoomBeforeEachNote() {
        val notes = TutoTarget.of("trap")!!.roleNotes("bass")!!.notes.sortedBy { it.start }
        val cell = NoteClip.TICKS_PER_STEP
        val tied = notes.zipWithNext().filter { (a, b) -> a.length > 2 * cell && a.start + a.length <= b.start && b.start - (a.start + a.length) < 2 * cell }
        assertTrue("808 notes tied to the next: ${tied.map { it.first.start / cell }}", tied.isEmpty())
        assertTrue("the glides are gone", notes.zipWithNext().count { (a, b) -> a.start + a.length > b.start } >= 2)
    }
}
