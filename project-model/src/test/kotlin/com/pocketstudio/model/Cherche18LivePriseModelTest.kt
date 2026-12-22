package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** CHERCHE-18, zone live: red proofs in the model (each one is an acceptance test of its lot). */
class Cherche18LivePriseModelTest {
    private fun project() = Project(scenes = listOf(Scene("A", drums = DrumPattern().toggle(0, 0))), scene = 0, drums = DrumPattern().toggle(0, 0)).sanitized()

    /** An on/off effect touched on the take's last beat ends with the take: the song after it is not under the effect. */
    @Test
    fun anEffectTappedOnTheLastBeatEndsWithTheTake() {
        val echo = AutoTarget.live(AutoTarget.LIVE_THROW_ECHO)
        val take = PerformanceTake(0, LiveState.on(0, 0))
        take.gesture(echo, 1f, 60.0, 0f)
        take.gesture(echo, 0f, 61.0, 1f)
        val lane = project().writeTake(take, 64, append = false).project.automation.single()
        val curve = lane.songCurve(32)
        assertEquals("the tap is heard on its beat: $curve", 1f, curve[15])
        assertEquals("let go: nothing after the take: $curve", 0f, curve[16])
    }

    /** The same tap one beat earlier: ends as it should (the reference). */
    @Test
    fun anEffectTappedOneBeatEarlierEnds() {
        val echo = AutoTarget.live(AutoTarget.LIVE_THROW_ECHO)
        val take = PerformanceTake(0, LiveState.on(0, 0))
        take.gesture(echo, 1f, 56.0, 0f)
        take.gesture(echo, 0f, 57.0, 1f)
        val curve = project().writeTake(take, 64, append = false).project.automation.single().songCurve(32)
        assertEquals(0f, curve[16])
    }

    /** Two quick taps on a one-shot pad before its beat: the engine drops the wait at the second tap, the take must too. */
    @Test
    fun aOneShotTappedTwiceBeforeItsBeatIsNotWrittenTwice() {
        val clips = listOf(null, LiveClip("b.wav", "Impact", beats = 1, oneShot = true))
        val spans = LivePadTake.spans(clips, emptySet(), listOf(LivePadTake.Tap(1, 5.0), LivePadTake.Tap(1, 6.0)), 0, 64, 4)
        assertEquals("two taps before the same beat: $spans", emptyList<LivePadTake.Span>(), spans)
    }

    /** « Annuler » of a take keeps the number of bricks the Live grid shows. */
    @Test
    fun undoingATakeKeepsTheGridSize() {
        val rows = LiveCells.ROWS.first { it != LiveCells.DEFAULT_ROWS }
        val before = project()
        val after = before.copy(liveRows = rows, liveTake = "t")
        assertEquals(rows, after.takeUndoTarget(before, emptySet()).liveRows)
    }

    /** « Annuler » of a take keeps Pad Live's pack, page and stars, as it keeps its pads. */
    @Test
    fun undoingATakeKeepsPadLivesPackPageAndStars() {
        val before = project().copy(padLive = PadLiveSet(home = true).withPack(0, "house"))
        val during = before.padLive.withPack(0, "trap").copy(page = 1).withStars(1, 3)
        val after = before.copy(padLive = during, liveTake = "t")
        val back = after.takeUndoTarget(before, emptySet()).padLive
        assertEquals("the pack's name, its page, the stars", Triple("trap", 1, listOf(3)), Triple(back.packOf(0), back.page, back.stars.take(1)))
    }

    /** A brick copied keeps its song passage. */
    @Test
    fun aBrickCopiedKeepsItsSongPassage() {
        val p = project().let { it.copy(remix = it.remix.copy(setId = "s").withCell(0, RemixCell(0, "b.wav", "Passage"))) }
        assertEquals("Passage", p.copySceneTo(1).remix.cell(1)?.name)
    }

    /** A brick that holds a song passage is not an empty one. */
    @Test
    fun aBrickWithASongPassageIsNotEmpty() {
        val p = project().let { it.copy(remix = it.remix.copy(setId = "s").withCell(1, RemixCell(1, "b.wav", "Passage"))) }
        assertNotEquals(1, p.firstEmptyScene())
    }
}
