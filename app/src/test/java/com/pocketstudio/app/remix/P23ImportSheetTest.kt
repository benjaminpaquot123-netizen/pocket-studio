package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongImport
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongSection
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** P-23: the sheet « Mettre dans mon projet », what it says and its two buttons. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P23ImportSheetTest {
    @get:Rule val compose = createComposeRule()

    private val set = StemSet(File("boys"), "Boys", 200.0, 0L, SongInfo(bpm = 113.0, firstBeat = 0.2, root = 9, minor = true))

    @After fun french() { I18n.lang = Lang.FR }

    private fun show(project: Project, big: Float = 1f, put: (SongImport) -> Unit = {}) {
        RuntimeEnvironment.setFontScale(big)
        compose.setContent {
            PocketStudioTheme {
                SongImportSheet(set, project, sections = { listOf(SongSection("Intro", 0, 8), SongSection("Couplet", 8, 16)) }, put = { c, _ -> put(c) }, cancel = {})
            }
        }
        compose.waitForIdle()
    }

    private fun notes(): String = if (compose.onAllNodesWithTag("import_notes").fetchSemanticsNodes().isEmpty()) "" else
        compose.onNodeWithTag("import_notes").fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }

    /** C18-remix-187: the sheet asks for 8 bars as they are read on it; the import alone counts them in the song's bars. */
    @Test
    fun theSheetAsksForTheBarsItShows() {
        var asked: SongImport? = null
        show(Project(beatsPerBar = 3, song = listOf(SongPart(scene = 0, bars = 8)))) { asked = it }
        compose.onNodeWithTag("import_passage").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("import_go").performClick()
        compose.waitForIdle()
        assertEquals("the bars asked, as shown", 8, asked!!.bars)
    }

    /** V1-225: « Je touche « Mettre dans mon projet » : un message dit combien de pistes vides sont retirées. » */
    @Test
    fun theEmptyTracksThatGoAreCounted() {
        show(Project(song = listOf(SongPart(scene = 0, bars = 8))))
        assertTrue("nothing says the two empty tracks leave the list: « ${notes()} »", "2 pistes vides" in notes())
    }

    /** V1-225: with a beat written, only the instrument still empty goes. */
    @Test
    fun aTrackWithNotesIsNotCounted() {
        val p = Project(song = listOf(SongPart(scene = 0, bars = 8)))
        val drums = p.drums.toggle(0, 0)
        show(p.copy(drums = drums, scenes = p.scenes.map { it.copy(drums = drums) }))
        assertTrue("« ${notes()} »", "1 piste vide" in notes())
    }

    /** V1-225: a song is there already: its empty tracks went with the first one. */
    @Test
    fun aProjectThatHasASongSaysNothingOfThem() {
        val p = Project(song = listOf(SongPart(scene = 0, bars = 8)))
        show(p.copy(remix = p.remix.copy(setId = "before", name = "Avant")))
        assertFalse("« ${notes()} »", "vide" in notes())
    }

    private fun bounds(tag: String): Rect = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun wordsWhole(tag: String): Boolean {
        val nodes = compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).fetchSemanticsNodes()
        return nodes.filter { it.config.getOrNull(SemanticsProperties.Text) != null }.all { n ->
            val out = ArrayList<TextLayoutResult>()
            n.config[SemanticsActions.GetTextLayoutResult].action!!(out)
            val l = out.single()
            val text = l.layoutInput.text.text
            !l.didOverflowHeight && (1 until l.lineCount).all { text[l.getLineStart(it) - 1].let { c -> c.isWhitespace() || c == '-' } }
        }
    }

    private fun twoButtonsApart(what: String) {
        val go = bounds("import_go"); val no = bounds("import_cancel")
        assertTrue("$what: « Annuler » ($no) lies on « Mettre dans mon projet » ($go)", !go.overlaps(no))
        val px = compose.density.density
        assertTrue("$what: « Annuler » is cut: $no", no.height >= 40 * px && no.width >= 48 * px)
        assertTrue("$what: words cut inside a button", wordsWhole("import_go") && wordsWhole("import_cancel"))
    }

    /** V2-244: « Je lis « Annuler » en entier à côté de « Mettre dans mon projet ». » */
    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun cancelIsWholeOnASmallScreen() {
        show(Project(song = listOf(SongPart(scene = 0, bars = 8))))
        twoButtonsApart("small screen")
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun cancelIsWholeWithLargeLetters() {
        show(Project(song = listOf(SongPart(scene = 0, bars = 8))), big = 2f)
        twoButtonsApart("large letters")
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun cancelIsWholeInEveryLanguage() {
        var lang by mutableStateOf(Lang.FR)
        RuntimeEnvironment.setFontScale(1.3f)
        compose.setContent {
            I18n.lang = lang
            key(lang) { PocketStudioTheme { SongImportSheet(set, Project(song = listOf(SongPart(scene = 0, bars = 8))), sections = { emptyList() }, put = { _, _ -> }, cancel = {}) } }
        }
        Lang.entries.forEach {
            lang = it
            compose.waitForIdle()
            twoButtonsApart("$it")
        }
    }
}
