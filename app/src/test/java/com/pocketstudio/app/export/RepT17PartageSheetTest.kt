package com.pocketstudio.app.export

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot REP-T17-PARTAGE: « Prêt à partager ? » and the export's report say what is missing, and what a figure measures. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepT17PartageSheetTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun french() { I18n.lang = Lang.FR }

    @After
    fun back() { I18n.lang = Lang.FR }

    private val song = ShareSheetUi("Mon tube", 180, parts = 1, checks = emptyList(), lufs = -14.4, truePeakDb = -1.2)

    private fun show(ui: ShareSheetUi, page: Boolean = false) {
        compose.setContent { PocketStudioTheme { Box(Modifier.fillMaxSize()) { ShareSheetContent(ui, ShareSheetActions(), page = page) } } }
        compose.waitForIdle()
    }

    private fun texts(): String = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().flatMap { root ->
        val all = ArrayList<String>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { all += it.text }
            n.children.forEach(::walk)
        }
        walk(root)
        all
    }.joinToString("\n")

    // T17-48: « Partager » grey because the name is empty says so.
    @Test
    fun anEmptyNameIsAskedForOverTheGreyButton() {
        show(song.copy(name = "  ", projectName = "Mon tube"))
        compose.onNodeWithTag("share_go").assertIsNotEnabled()
        assertTrue(texts(), "Donne un nom à ton morceau" in texts())
    }

    // T17-48: a name typed asks for nothing.
    @Test
    fun aNamedSongIsNotAskedForAName() {
        show(song)
        assertFalse(texts(), "Donne un nom à ton morceau" in texts())
    }

    // T17-48: no sentence renames the song « » (nothing), whether it still has its default name or not.
    @Test
    fun anEmptyNameRenamesNothing() {
        show(song.copy(name = "", projectName = "Mon projet 1", renameProject = true), page = true)
        assertFalse(texts(), "renomme" in texts())
    }

    // T17-82, T17-83: without a target, the figure is what was heard so far, and says so.
    @Test
    fun withoutATargetTheLevelIsSaidAsHeardSoFar() {
        show(song)
        assertTrue(texts(), "Entendu jusqu'ici" in texts())
    }

    // T17-82: with a target, the figure is the file's.
    @Test
    fun withATargetTheLevelIsTheFiles() {
        show(song.copy(exportLufs = -8.0))
        assertFalse(texts(), "Entendu jusqu'ici" in texts())
    }

    private fun bilan(peak: Double?, lufs: Double? = -70.0) =
        ExportBilan(lufs, peak, "WAV", 12.0, TargetChoice.OFF, null)

    // PARTAGE-SILENCE: a silent file is said silent; a peak never measured stays « non mesurée ».
    @Test
    fun aSilentFileIsSaidSilent() {
        val said = bilan(-120.0).levelLine()
        assertTrue(said, "silencieux" in said && "non mesurée" !in said)
        assertTrue(bilan(-100.0).levelLine(), "silencieux" in bilan(-100.0).levelLine())
    }

    @Test
    fun aPeakNeverMeasuredIsNotASilence() {
        assertEquals("-14,0 LUFS intégrés · crête non mesurée dans ce fichier", bilan(null, -14.0).levelLine().replace('−', '-'))
    }
}
