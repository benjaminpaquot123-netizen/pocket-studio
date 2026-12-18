package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** REV-120: a 1024-bar song with per-beat curves keeps a reasonable JSON, and old files load. */
class SongCurveJsonTest {
    /** A live take over 1024 bars: a point per beat while the knob moves, nothing while it rests. */
    private fun take(): AutomationLane {
        var lane = AutomationLane(AutoTarget.masterVolume(), mode = AutomationLane.SONG, songPerBeat = true)
        for (beat in 0 until AutomationLane.MAX_SONG_BEATS) {
            val phrase = beat / 64
            val inPhrase = beat % 64
            // Moves for 16 beats out of each 64 (a filter swept before a Drop), rests otherwise.
            if (inPhrase < 16) lane = lane.withSongPoint(beat, ((phrase * 7 + inPhrase) % 127) / 127f)
        }
        // A riser drawn as a straight line, a point on every beat.
        for (k in 0 until 256) lane = lane.withSongPoint(2048 + 16 + k % 48 + (k / 48) * 64, 0.25f + 0.002f * (k % 48))
        return lane.withSongJump(64, true)
    }

    private fun songJsonBytes(p: Project): Int {
        val json = ProjectJson.encode(p)
        val lanes = Regex("\"automation\":").find(json)!!.range.first
        return json.length - lanes
    }

    @Test
    fun aLongPerBeatCurveStaysSmall() {
        val lane = take()
        val p = Project(automation = listOf(lane))
        // The curve kept as a plain list of 4096 numbers weighs ≈ 30 KB here (≈ 60 KB for a knob moved on every beat).
        assertTrue("${songJsonBytes(p)}", songJsonBytes(p) < 12_000)
        assertEquals(lane.songValues, ProjectJson.decode(ProjectJson.encode(p)).automation.single().songValues)
    }

    @Test
    fun everyCurveReadsBackExactly() {
        val r = java.util.Random(7)
        repeat(50) {
            var lane = AutomationLane(AutoTarget.masterVolume(), mode = AutomationLane.SONG, songPerBeat = true)
            var v = r.nextFloat()
            for (i in 0 until 1 + r.nextInt(AutomationLane.MAX_SONG_BEATS)) {
                when (r.nextInt(4)) {
                    0 -> lane = lane.withSongPoint(i, null)
                    1 -> lane = lane.withSongPoint(i, v)
                    2 -> { v = (v + 0.01f).coerceAtMost(1f); lane = lane.withSongPoint(i, v) }
                    else -> lane = lane.withSongPoint(i, r.nextFloat())
                }
            }
            val p = Project(automation = listOf(lane))
            assertEquals(lane.songValues, ProjectJson.decode(ProjectJson.encode(p)).automation.single().songValues)
        }
    }

    @Test
    fun anOldFileWithAPlainListStillLoads() {
        val lane = AutomationLane(AutoTarget.masterVolume(), mode = AutomationLane.SONG, songPerBeat = true, songValues = listOf(0.5f, null, null, null, null, 0.75f))
        val old = ProjectJson.encode(Project(automation = listOf(lane))).replace(Regex("\"songValues\":\\[[^\\]]*\\]"), "\"songValues\":[0.5,null,null,null,null,0.75]")
        assertTrue(old.contains("\"songValues\":[0.5,null,null,null,null,0.75]"))
        assertEquals(listOf(0.5f, null, null, null, null, 0.75f), ProjectJson.decode(old).automation.single().songValues)
    }
}
