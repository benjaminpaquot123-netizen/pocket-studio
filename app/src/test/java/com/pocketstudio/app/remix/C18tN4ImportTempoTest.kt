package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongImport
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongSection
import com.pocketstudio.model.withRemixPlaced
import com.pocketstudio.model.withSongSections
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * remix-125: a song more than twice as slow or as fast as the project is not stretched: the import window says so, with the
 * sentence of the rest of the app, and counts the song's length as it is heard.
 */
@RunWith(RobolectricTestRunner::class)
class C18tN4ImportTempoTest {
    @get:Rule
    val compose = createComposeRule()

    private val tooFar = "Le tempo de ton morceau est trop loin de celui de la chanson pour la caler (de la moitié au double)."
    private val set = StemSet(File("slow"), "Slow", 120.0, 0L, SongInfo(bpm = 70.0, firstBeat = 0.0, root = 9, minor = true))

    private fun notes(bpm: Double, takeTempo: Boolean, song: List<SongPart> = emptyList()): List<String> {
        val p = Project(tempoBpm = bpm, song = song)
        return importNotes(set, p, SongImport.defaults(p).copy(takeTempo = takeTempo))
    }

    @Test
    fun aSongTooFarFromMyTempoIsNotSaidToFollowIt() {
        val said = notes(160.0, takeTempo = false)
        assertTrue("$said", said.none { "suivra ton tempo" in it })
        assertTrue("$said", tooFar in said)
    }

    /** 120 s at its own speed stay 2:00: a song of 40 bars at 160 (1:00) cuts a minute of it. */
    @Test
    fun itsLengthIsTheOneHeard() {
        val said = notes(160.0, takeTempo = false, song = listOf(SongPart(scene = 0, bars = 40)))
        assertTrue("$said", said.any { "La fin de Slow sera coupée" in it && "1:00" in it })
    }

    /** Without a part yet, the one the app makes lasts 35 bars (0:53): not « as long as the song », and the cut is said. */
    @Test
    fun aPartMadeTooShortIsNotSaidAsLongAsTheSong() {
        val said = notes(160.0, takeTempo = false)
        assertTrue("$said", said.none { "autant que la chanson" in it })
        assertTrue("$said", said.any { "La fin de Slow sera coupée" in it && "1:08" in it })
    }

    /** The other way round, the part made lasts 4:15 for a song of 2:00. */
    @Test
    fun aPartMadeTooLongIsNotSaidAsLongAsTheSong() {
        val p = Project(tempoBpm = 80.0)
        val fast = StemSet(File("fast"), "Fast", 120.0, 0L, SongInfo(bpm = 170.0, firstBeat = 0.0, root = 9, minor = true))
        val said = importNotes(fast, p, SongImport.defaults(p).copy(takeTempo = false))
        assertEquals("$said", listOf(tooFar), said)
    }

    /** Its parts made bricks hold more than one part can: 292 bars (7:18) of the 16:40 heard, and the cut is counted from them. */
    @Test
    fun aLongSongInBricksIsCountedAsTheBricksMade() {
        val long = StemSet(File("long"), "Long", 1000.0, 0L, SongInfo(bpm = 70.0, firstBeat = 0.0, root = 9, minor = true))
        val p = Project(tempoBpm = 160.0)
        val remix = Remix(long.id, long.name, 70.0, 0.0, seconds = 1000.0, followTempo = true)
        val made = p.copy(remix = remix).withRemixPlaced().withSongSections(listOf(SongSection("Intro", 0, 100, 0), SongSection("Fin", 100, 191, 1)))!!
        assertEquals(292, made.song.sumOf { it.bars ?: 0 })
        val said = importNotes(long, p, SongImport.defaults(p).copy(takeTempo = false, bricks = true))
        assertTrue("$said", said.any { "La fin de Long sera coupée" in it && "9:23" in it })
    }

    /** Its parts made bricks hold a long song past one part's 256 bars: 18:20 heard, 321 bars made (8:02), 10:19 cut. */
    @Test
    fun theBricksOfALongSongTooFarAreCountedWhole() {
        val long = StemSet(File("long"), "Long", 1100.0, 0L, SongInfo(bpm = 70.0, firstBeat = 0.0, root = 9, minor = true))
        val p = Project(tempoBpm = 160.0)
        val said = importNotes(long, p, SongImport.defaults(p).copy(takeTempo = false, bricks = true))
        assertTrue("$said", said.any { "La fin de Long sera coupée" in it && "10:19" in it })
    }

    @Test
    fun controlWithinTheDoubleItFollowsMyTempo() {
        val said = notes(140.0, takeTempo = false)
        assertTrue("$said", said.any { "suivra ton tempo" in it } && tooFar !in said)
        assertTrue("$said", said.any { "(1:00)" in it })
    }

    @Test
    fun controlTheProjectThatTakesTheSongsTempoIsLeftAlone() {
        val said = notes(160.0, takeTempo = true)
        assertTrue("$said", tooFar !in said && said.any { "Ton projet passera à 70 BPM" in it } && said.any { "(2:00)" in it })
        assertEquals(2, said.size)
    }

    private fun sheet(bpm: Double) = compose.setContent {
        PocketStudioTheme { SongImportSheet(set, Project(tempoBpm = bpm), sections = { emptyList() }, put = { _, _ -> }, cancel = {}) }
    }

    /** The choice that keeps my tempo does not say the song is fitted to it when it is not. */
    @Test
    fun theChoiceDoesNotSayTheSongFitsMyTempo() {
        sheet(160.0)
        compose.onNodeWithTag("import_tempo_mine", useUnmergedTree = false).assertTextContains("Mon projet garde son tempo (160 BPM)")
    }

    @Test
    fun controlWithinTheDoubleTheChoiceSaysItFits() {
        sheet(140.0)
        compose.onNodeWithTag("import_tempo_mine", useUnmergedTree = false).assertTextContains("Slow se cale sur mon tempo (140 BPM)")
    }
}
