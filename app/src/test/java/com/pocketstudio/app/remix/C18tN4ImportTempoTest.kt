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
        return importNotes(set, p, SongImport.defaults(p).copy(takeTempo = takeTempo)).aboutTheSong()
    }

    /** Without the line of P-23, V1-225 « Je touche « Mettre dans mon projet » : un message dit combien de pistes vides sont retirées. » */
    private fun List<String>.aboutTheSong() = filterNot { "vides seront masquées" in it || "vide sera masquée" in it }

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

    /**
     * Without a part yet, the one the app makes counts the song at the speed it is heard: 80 bars at 160, its whole 2:00
     * (it was 35 bars, 0:53, with 1:08 cut). So « as long as the song » is true, and no cut is said.
     */
    @Test
    fun aPartMadeTooShortIsNotSaidAsLongAsTheSong() {
        val made = Project(tempoBpm = 160.0).copy(remix = Remix(set.id, set.name, 70.0, 0.0, seconds = 120.0, followTempo = true)).withRemixPlaced()
        assertEquals(80, made.song.sumOf { it.bars ?: 0 })
        val said = notes(160.0, takeTempo = false)
        assertEquals("$said", listOf(tooFar, "Ton morceau va s'allonger pour durer autant que la chanson (2:00)."), said)
    }

    /** The other way round, the part made lasts the song's 2:00 too (it was 4:15). */
    @Test
    fun aPartMadeTooLongIsNotSaidAsLongAsTheSong() {
        val p = Project(tempoBpm = 80.0)
        val fast = StemSet(File("fast"), "Fast", 120.0, 0L, SongInfo(bpm = 170.0, firstBeat = 0.0, root = 9, minor = true))
        val said = importNotes(fast, p, SongImport.defaults(p).copy(takeTempo = false)).aboutTheSong()
        assertEquals("$said", listOf(tooFar, "Ton morceau va s'allonger pour durer autant que la chanson (2:00)."), said)
    }

    /** Its parts made bricks hold more than one part can: 667 bars, the whole 16:40 heard (it was 292, 7:18): nothing is cut. */
    @Test
    fun aLongSongInBricksIsCountedAsTheBricksMade() {
        val long = StemSet(File("long"), "Long", 1000.0, 0L, SongInfo(bpm = 70.0, firstBeat = 0.0, root = 9, minor = true))
        val p = Project(tempoBpm = 160.0)
        val remix = Remix(long.id, long.name, 70.0, 0.0, seconds = 1000.0, followTempo = true)
        val made = p.copy(remix = remix).withRemixPlaced().withSongSections(listOf(SongSection("Intro", 0, 100, 0), SongSection("Fin", 100, 191, 1)))!!
        assertEquals(667, made.song.sumOf { it.bars ?: 0 })
        val said = importNotes(long, p, SongImport.defaults(p).copy(takeTempo = false, bricks = true))
        assertTrue("$said", said.none { "sera coupée" in it } && said.any { "autant que la chanson" in it })
    }

    /** Its parts made bricks hold a long song past one part's 256 bars: 18:20 heard, 734 bars made (18:21; it was 321, 8:02): nothing is cut. */
    @Test
    fun theBricksOfALongSongTooFarAreCountedWhole() {
        val long = StemSet(File("long"), "Long", 1100.0, 0L, SongInfo(bpm = 70.0, firstBeat = 0.0, root = 9, minor = true))
        val p = Project(tempoBpm = 160.0)
        val said = importNotes(long, p, SongImport.defaults(p).copy(takeTempo = false, bricks = true))
        assertTrue("$said", said.none { "sera coupée" in it } && said.any { "autant que la chanson (18:21)" in it })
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
