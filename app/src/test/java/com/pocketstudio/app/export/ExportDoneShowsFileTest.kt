package com.pocketstudio.app.export

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * C9 (tri COMPO): « Après l'export, je vois sans chercher que mon fichier est prêt, son nom et le dossier où il est. »
 */
@RunWith(RobolectricTestRunner::class)
class ExportDoneShowsFileTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theTextSaysTheNameAndTheFolder() {
        val music = exportDoneText(listOf("Mon tube.m4a"), inMusic = true)
        assertTrue(music, "Mon tube.m4a" in music && "Musique › BenStudio" in music)
        val app = exportDoneText(listOf("Mon tube.wav"), inMusic = false)
        // C18T-27, C18-fichiers-38 replaces « Mes fichiers » here: « si la copie a échoué, l'appli ne dit jamais « Mes fichiers » ;
        // elle dit de garder le fichier par le menu de partage ».
        assertTrue(app, "Mon tube.wav" in app && "menu de partage" in app && "Mes fichiers" !in app)
    }

    @Test
    fun theShareSheetShowsTheFileJustMadeAtTheTop() {
        val done = exportDoneText(listOf("Mon tube.m4a"), inMusic = true)
        compose.setContent {
            PocketStudioTheme { ShareSheetContent(ShareSheetUi("Mon tube", seconds = 180, parts = 3, checks = emptyList(), done = done), ShareSheetActions()) }
        }
        compose.onNodeWithTag("share_done").assertIsDisplayed()
        compose.onNodeWithText(done).assertIsDisplayed()
    }

    @Test
    fun nothingIsSaidBeforeAnyExport() {
        compose.setContent {
            PocketStudioTheme { ShareSheetContent(ShareSheetUi("Mon tube", seconds = 180, parts = 3, checks = emptyList()), ShareSheetActions()) }
        }
        compose.onAllNodesWithTag("share_done").assertCountEquals(0)
    }
}
