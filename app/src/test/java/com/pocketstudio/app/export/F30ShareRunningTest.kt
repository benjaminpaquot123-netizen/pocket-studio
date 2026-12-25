package com.pocketstudio.app.export

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F30, DIALOG-66: « Partager » opened while an export runs only greyed its button, nothing said why. « Quand j'ouvre
 * Partager pendant qu'un export tourne, l'appli me dit qu'il est en cours et ne lance pas un second export. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class F30ShareRunningTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun idle() { ExportRun.end(null); I18n.lang = Lang.FR }

    private fun said(): List<String> = compose.onAllNodesWithTag("share_running").fetchSemanticsNodes()
        .map { n -> n.config.getOrNull(SemanticsProperties.Text)!!.joinToString(" ") { it.text } }

    @Test
    fun theSheetSaysAnExportIsRunningAndSharesNothing() {
        I18n.lang = Lang.FR
        var shared = 0
        val ui = ShareSheetUi(name = "Nuit", seconds = 120, parts = 3, checks = emptyList(), running = true)
        compose.setContent { PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions(share = { shared++ })) } }
        val lines = said()
        assertEquals(1, lines.size)
        assertTrue(lines[0], lines[0].contains("en cours"))
        compose.onNodeWithTag("share_go").assertIsNotEnabled()
        assertEquals(0, shared)
    }

    @Test
    fun anotherExportRunningElsewhereIsSaidToo() {
        I18n.lang = Lang.FR
        ExportRun.begin(androidx.test.core.app.ApplicationProvider.getApplicationContext(), "Vidéo", cancel = {})
        ExportRun.progress(0.42f, null)
        val ui = ShareSheetUi(name = "Nuit", seconds = 120, parts = 3, checks = emptyList())
        compose.setContent { PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions()) } }
        val lines = said()
        assertEquals(1, lines.size)
        assertTrue(lines[0], lines[0].contains("42 %"))
        compose.onNodeWithTag("share_go").assertIsNotEnabled()
    }

    @Test
    fun nothingRunningNothingSaid() {
        val ui = ShareSheetUi(name = "Nuit", seconds = 120, parts = 3, checks = emptyList())
        compose.setContent { PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions()) } }
        assertEquals(0, said().size)
    }
}
