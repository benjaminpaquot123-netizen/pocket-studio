package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongImport
import com.pocketstudio.model.SongSection
import com.pocketstudio.model.withSongSections
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** C18T-N2, point 11c: a song imported « avec ses parties » when the bricks left are too few. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18tN2BricksFullTest {
    @get:Rule val compose = createComposeRule()

    private val set = StemSet(File("boys"), "Boys", 200.0, 0L, SongInfo(bpm = 113.0, firstBeat = 0.2, root = 9, minor = true))
    private val parts = listOf(SongSection("Intro", 0, 8), SongSection("Couplet", 8, 16), SongSection("Refrain", 24, 16))
    private val roomy = Project(tempoBpm = 113.0)

    /** Every brick already named by the user. */
    private val full = Project(tempoBpm = 113.0, scenes = List(Scene.MAX) { Scene(name = Scene.NAMES[it], label = "Idée ${it + 1}") })

    private fun words(p: Project): List<String> {
        compose.setContent { PocketStudioTheme { SongImportSheet(set, p, sections = { parts }, put = { _, _ -> }, cancel = {}) } }
        compose.waitForIdle()
        return compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }
    }

    private val seenWithRoom = "Intro · Couplet · Refrain"

    @Test
    fun controlWithRoomThePartsAreAnnouncedAndMade() {
        assertNotNull(roomy.withSongSections(parts))
        assertEquals(1, words(roomy).count { it == seenWithRoom })
    }

    @Test
    fun withoutRoomForThePartsTheSheetSaysSo() {
        assertNull("no brick is made: too few are free", full.withSongSections(parts))
        val said = words(full)
        assertNotEquals("the parts are still announced as if they would be made, with no word about the bricks: $said",
            1, said.count { it == seenWithRoom })
        assertEquals("the user reads why, and what to do: $said",
            1, said.count { it == "Les ${Scene.MAX} parties sont déjà prises : vide-en une pour recommencer." })
    }

    private var given: Pair<SongImport, List<SongSection>>? = null

    private fun sheet(p: Project, read: suspend () -> List<SongSection> = { parts }) = compose.setContent {
        PocketStudioTheme { SongImportSheet(set, p, sections = read, put = { choice, found -> given = choice to found }, cancel = {}) }
    }

    /** Two bricks left for three parts: how many have none is said, and nothing is asked that will not be done. */
    @Test
    fun withTooFewBricksTheSheetSaysHowManyPartsHaveNone() {
        val two = full.copy(scenes = full.scenes.dropLast(2))
        assertNull(two.withSongSections(parts))
        sheet(two)
        compose.onNodeWithTag("import_parts", useUnmergedTree = true).assertTextEquals("Plus de brique libre pour le dernier bout.")
        compose.onNodeWithTag("import_bricks").assertIsOff().assertIsNotEnabled()
        compose.onNodeWithTag("import_go").performClick()
        compose.waitForIdle()
        assertEquals(false, given?.first?.bricks)
    }

    /** « Mettre dans mon projet » touched while the parts are still read: no bricks promised either. */
    @Test
    fun withoutRoomAndInAHurryNoBricksAreAskedFor() {
        val gate = kotlinx.coroutines.CompletableDeferred<List<SongSection>>()
        sheet(full) { gate.await() }
        compose.onNodeWithTag("import_parts", useUnmergedTree = true).assertTextEquals("Les ${Scene.MAX} parties sont déjà prises : vide-en une pour recommencer.")
        compose.onNodeWithTag("import_bricks").assertIsOff().assertIsNotEnabled()
        compose.onNodeWithTag("import_go").performClick()
        gate.complete(parts)
        compose.waitForIdle()
        assertEquals(false, given?.first?.bricks)
    }

    @Test
    fun controlWithRoomTheBricksAreAskedFor() {
        sheet(roomy)
        compose.onNodeWithTag("import_bricks").assertIsOn().assertIsEnabled()
        compose.onNodeWithTag("import_go").performClick()
        compose.waitForIdle()
        assertEquals(true to parts, given?.let { it.first.bricks to it.second })
    }
}
