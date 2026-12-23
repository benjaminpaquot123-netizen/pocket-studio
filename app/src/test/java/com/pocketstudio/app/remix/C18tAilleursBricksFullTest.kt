package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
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

/** C18T-AILLEURS, point 11c: a song imported « avec ses parties » when the bricks left are too few. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18tAilleursBricksFullTest {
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
    }
}
