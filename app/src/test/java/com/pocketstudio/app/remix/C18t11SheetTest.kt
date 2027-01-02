package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongImport
import com.pocketstudio.model.SongSection
import com.pocketstudio.model.onlyPassage
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.remixOverrunSteps
import com.pocketstudio.model.remixSteps
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.withRemixPlaced
import com.pocketstudio.model.withSongSections
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-11 (C18-remix-27, 38, 184, 187): the sheet « Mettre … dans mon projet », its « Annuler » and its passage. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t11SheetTest {
    @get:Rule val compose = createComposeRule()

    private var asked: SongImport? = null

    /** The sheet over a song of [seconds] at 120 BPM (a bar of four beats = 2 s), « Seulement un passage » touched. */
    private fun passage(seconds: Double, project: Project = Project(tempoBpm = 120.0)): StemSet {
        val set = StemSet(File("chanson"), "Chanson", seconds, 0L, SongInfo(bpm = 120.0, firstBeat = 0.0))
        compose.setContent { PocketStudioTheme { SongImportSheet(set, project, sections = { emptyList() }, put = { c, _ -> asked = c }, cancel = {}) } }
        touch("import_passage")
        return set
    }

    private fun touch(tag: String, times: Int = 1) = repeat(times) { compose.onNodeWithTag(tag).performScrollTo().performClick() }

    private fun go(): SongImport {
        compose.onNodeWithTag("import_go").performClick()
        compose.waitForIdle()
        return asked!!
    }

    private fun shown(text: String) = compose.onNode(hasTextExactly(text)).assertExists()

    @Test
    fun cancelWhileThePartsAreSoughtAddsNothing() {
        val set = StemSet(File("boys"), "Boys", 200.0, 0L, SongInfo(bpm = 113.0, firstBeat = 0.2, root = 9, minor = true))
        val parts = CompletableDeferred<List<SongSection>>()
        var open by mutableStateOf(true)
        var puts = 0
        compose.setContent {
            PocketStudioTheme {
                if (open) SongImportSheet(set, Project(tempoBpm = 120.0), sections = { parts.await() }, put = { _, _ -> puts++ }, cancel = { open = false })
            }
        }
        compose.onNodeWithTag("import_go").performClick()
        compose.waitForIdle()
        assertEquals("the parts are still being read: nothing in yet", 0, puts)
        compose.onNodeWithTag("import_cancel").performClick()
        compose.waitForIdle()
        assertEquals("« Annuler » was touched and the song went in all the same", 0, puts)
    }

    /** The other side: nobody cancels, the song goes in with its parts once they are read. */
    @Test
    fun control_thePartsReadLateStillPutTheSongIn() {
        val set = StemSet(File("boys"), "Boys", 200.0, 0L, SongInfo(bpm = 113.0, firstBeat = 0.2))
        val parts = CompletableDeferred<List<SongSection>>()
        val puts = ArrayList<Pair<SongImport, List<SongSection>>>()
        compose.setContent {
            PocketStudioTheme { SongImportSheet(set, Project(tempoBpm = 120.0), sections = { parts.await() }, put = { c, s -> puts += c to s }, cancel = {}) }
        }
        compose.onNodeWithTag("import_go").performClick()
        compose.waitForIdle()
        parts.complete(listOf(SongSection("Intro", 0, 94)))
        compose.waitForIdle()
        assertEquals(1, puts.size)
        assertTrue(puts[0].first.bricks)
        assertEquals("Intro", puts[0].second.single().label)
    }

    /** The song as it goes in when nothing is touched, on a project whose brique A holds a beat. */
    private fun onMyBeat(seconds: Double): Pair<SongImport, Project> {
        val mine = Project(tempoBpm = 180.0).let { it.copy(drums = it.drums.toggle(0, 0)) }.sanitized()
        val set = StemSet(File("chanson"), "Chanson", seconds, 0L, SongInfo(bpm = 180.0, firstBeat = 0.0))
        val bars = (seconds * 180 / 240).toInt()
        val parts = listOf(SongSection("Intro", 0, bars / 2, 0), SongSection("Refrain", bars / 2, bars - bars / 2, 1))
        compose.setContent { PocketStudioTheme { SongImportSheet(set, mine, sections = { parts }, put = { c, _ -> asked = c }, cancel = {}) } }
        val choice = go()
        val placed = mine.copy(remix = Remix("s", "S", songBpm = 180.0, seconds = seconds)).withRemixPlaced()
        return choice to if (choice.bricks) placed.withSongSections(parts)!! else placed
    }

    /** Found by the review: 300 bars, more than the one part brique A would play in. The song is whole all the same, on my beat. */
    @Test
    fun aSongTooLongForOnePartIsWholeOnMyBeatToo() {
        val (_, p) = onMyBeat(400.0)
        assertEquals("sixteenths of the song cut", 0L, p.remixOverrunSteps())
        assertTrue("the beat is in every part", p.song.all { p.sceneView(it.scene).drums.lanes[0].hits.size == 1 })
    }

    @Test
    fun control_aSongOnePartHoldsLeavesMyBeatInBriqueA() {
        val (choice, p) = onMyBeat(200.0)
        assertEquals(false, choice.bricks)
        assertEquals(listOf(0), p.song.map { it.scene })
        assertEquals(0L, p.remixOverrunSteps())
    }

    @Test
    fun aPassageNeverAsksForMoreBarsThanTheSongHasLeft() {
        // 20 bars at 120 BPM, from bar 17: 4 are left.
        passage(40.0)
        touch("import_from_more", 4)
        shown("4 mesures")
        val got = go()
        assertEquals("the passage starts on bar 17", 16, got.fromBar)
        assertTrue("${got.bars} bars asked of the 4 left, and shown so", got.fromBar + got.bars <= 20)
    }

    /** « + » on the length stops at the song's end, « − » comes back to the usual lengths, and the length wished comes back with room. */
    @Test
    fun theLengthStopsWhereTheSongEndsAndComesBack() {
        passage(60.0)  // 30 bars
        touch("import_from_more", 6)  // from bar 25: 6 left
        shown("6 mesures")
        touch("import_bars_more")
        shown("6 mesures")
        touch("import_bars_less")
        shown("4 mesures")
        touch("import_from_less")  // from bar 21: 10 left
        touch("import_bars_more", 3)
        shown("10 mesures")
        assertEquals(10, go().bars)
    }

    /** One bar left: « 1 mesure », not « 1 mesures ». */
    @Test
    fun aSingleBarLeftIsWrittenInTheSingular() {
        passage(34.0)  // 17 bars
        touch("import_from_more", 4)
        shown("1 mesure")
        assertEquals(1, go().bars)
    }

    /** A song of 30 bars; the passage's start pushed [more] times, brought back [less] times: its first bar (from 1). */
    private fun firstBar(more: Int, less: Int): Int {
        passage(60.0)
        touch("import_from_more", more)
        touch("import_from_less", less)
        return go().fromBar + 1
    }

    @Test
    fun backFromTheEndTheStartsAreTheSameAsOnTheWay() {
        val bar = firstBar(more = 9, less = 2)
        assertTrue("1, 5, 9… on the way, bar $bar on the way back", (bar - 1) % 4 == 0)
    }

    @Test
    fun control_backFromTheMiddleTheStartsAreTheSame() = assertEquals(9, firstBar(more = 3, less = 1))

    /**
     * What the project becomes with the passage the sheet asked for, as RhythmViewModel.useSong makes it: its song's bars, the steps of the song heard.
     * P-23, C18-remix-187 « En 3/4, quand je prends 8 mesures d'une chanson, mon morceau fait 8 mesures et la chanson les remplit. »:
     * the sheet asks in the project's bars, and useSong alone turns them into the song's.
     */
    private fun placed(set: StemSet, beatsPerBar: Int, asked: SongImport): Pair<Int, Int> {
        val ask = asked.inSongBars(beatsPerBar)
        val song = Remix(set.id, set.name, set.info.bpm, set.info.firstBeat, seconds = set.seconds, stems = Remix.stemsHeard(null))
        val p = Project(tempoBpm = 120.0, beatsPerBar = beatsPerBar, remix = song.onlyPassage(ask.fromBar, ask.bars)).withRemixPlaced()
        assertEquals("the song fills its part", p.partSteps(p.song.single()), p.remixSteps())
        return p.song.single().bars!! to p.remix.startBar * 16 / p.stepsPerBar
    }

    @Test
    fun inThreeBeatsABarEightBarsOfTheSheetMakeASongOfEightBarsItFills() {
        val set = passage(200.0, Project(tempoBpm = 120.0, beatsPerBar = 3))
        shown("8 mesures")
        assertEquals(8 to 0, placed(set, 3, go()))
    }

    /** From « De la mesure 9 » too: the passage starts on the project's ninth bar of the song. */
    @Test
    fun inThreeBeatsABarThePassageStartsOnTheBarShown() {
        val set = passage(200.0, Project(tempoBpm = 120.0, beatsPerBar = 3))
        touch("import_from_more", 2)
        shown("De la mesure 9")
        assertEquals(8 to 8, placed(set, 3, go()))
    }

    /** At the end of the song in 3/4 (40 bars of three beats and a bit): whole groups of four bars only, all inside the song. */
    @Test
    fun inThreeBeatsABarTheEndOfTheSongIsNeverPassed() {
        val set = passage(63.0, Project(tempoBpm = 120.0, beatsPerBar = 3))  // 42 bars of three beats
        touch("import_from_more", 20)
        shown("De la mesure 37")
        shown("4 mesures")
        assertEquals(4 to 36, placed(set, 3, go()))
    }

    @Test
    fun control_inFourBeatsABarEightBarsMakeASongOfEightBars() {
        val set = passage(200.0)
        touch("import_from_more", 2)
        assertEquals(8 to 8, placed(set, 4, go()))
    }
}
