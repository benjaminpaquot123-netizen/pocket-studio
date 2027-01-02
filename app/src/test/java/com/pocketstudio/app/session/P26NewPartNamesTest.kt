package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-26, V2-238: « Ma structure est vide : je peux ajouter une intro, un couplet ou un refrain par leur nom. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class P26NewPartNamesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().performClick()
        compose.waitForIdle()
    }

    private fun theSongTakes(tag: String, name: String) {
        h.start(simple = true) {}
        assertTrue(h.vm.project.value.song.isEmpty())
        compose.onNodeWithTag("tab_simple_Morceau").performClick()
        compose.waitForIdle()
        tap(tag)
        val p = h.vm.project.value
        // What the song already played comes first (U28), the part asked for follows under its name; an intro goes before all.
        val names = p.song.map { p.allScenes[it.scene].label }
        assertEquals(names.toString(), name, if (name == "Intro") names.first() else names.last())
    }

    @Test
    fun anEmptySongTakesAnIntro() = theSongTakes("add_part_new_intro", "Intro")

    @Test
    fun anEmptySongTakesAVerse() = theSongTakes("add_part_new_couplet", "Couplet")

    @Test
    fun anEmptySongTakesAChorus() = theSongTakes("add_part_new_refrain", "Refrain")

    /** The name asked for is for that part alone: the next empty part takes a free name, as before. */
    @Test
    fun theNextEmptyPartTakesAFreeName() {
        theSongTakes("add_part_new_couplet", "Couplet")
        tap("add_part_new_empty")
        val p = h.vm.project.value
        assertEquals(listOf("Couplet", "Refrain"), p.song.map { p.allScenes[it.scene].label }.takeLast(2))
    }

    /** A song whose part is « Couplet » already, with no structure yet: the verse added is the second. */
    @Test
    fun aNameTheSongHasIsNumbered() {
        h.start(simple = true) { renameScene(0, "Couplet") }
        assertTrue(h.vm.project.value.song.isEmpty())
        compose.onNodeWithTag("tab_simple_Morceau").performClick()
        compose.waitForIdle()
        tap("add_part_new_couplet")
        val p = h.vm.project.value
        assertEquals(listOf("Couplet", "Couplet 2"), p.song.map { p.allScenes[it.scene].label })
    }

    /** A song that opens on an « Intro » already: the second one never goes before it. */
    @Test
    fun aSecondIntroFollowsTheFirst() {
        h.start(simple = true) { renameScene(0, "Intro") }
        assertTrue(h.vm.project.value.song.isEmpty())
        compose.onNodeWithTag("tab_simple_Morceau").performClick()
        compose.waitForIdle()
        tap("add_part_new_intro")
        val p = h.vm.project.value
        assertEquals(listOf("Intro", "Intro 2"), p.song.map { p.allScenes[it.scene].label })
    }
}
