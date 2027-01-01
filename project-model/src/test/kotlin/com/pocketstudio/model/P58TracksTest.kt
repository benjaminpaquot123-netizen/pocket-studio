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

}
