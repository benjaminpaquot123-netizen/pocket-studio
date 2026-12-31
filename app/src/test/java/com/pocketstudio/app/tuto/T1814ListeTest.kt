package com.pocketstudio.app.tuto

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * T18-14, seat a (screen 154): on its side, « Chapitres » showed two chapters of sixteen, from the first one, its three
 * buttons on the rest. It opens on the chapter being played, the buttons at the end of the list.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h360dp-land-xhdpi")
class T1814ListeTest {
    @get:Rule
    val compose = createComposeRule()
    private var quit = 0

    private fun list(chapter: Int) {
        val chapters = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Pro)
        val done = chapters.take(chapter).flatMap { it.steps }.map { it.id }.toSet()
        val ui = TutoUi(TutoProgress("techno", TutoLevel.Pro, done = done, current = chapters[chapter].steps.first().id), chapters, chapter, 0)
        compose.setContent { PocketStudioTheme { TutoChapterList(ui, goTo = {}, setLevel = {}, quit = { quit++ }, close = {}) } }
        compose.waitForIdle()
    }

    private fun whole(): List<Int> = (0..20).filter { i ->
        compose.onAllNodesWithTag("tuto_chapter_$i").fetchSemanticsNodes().any { it.boundsInRoot.height >= it.size.height - 1 && it.size.height > 0 }
    }

    @Test fun theChapterBeingPlayedIsInSight() {
        list(8)
        assertTrue("the ninth chapter in sight, the one before it too: ${whole()}", whole().containsAll(listOf(7, 8)))
    }

    @Test fun theChaptersHaveTheRoomOnAPhoneOnItsSide() {
        list(0)
        assertTrue("four chapters at least: ${whole()}", whole().size >= 4 && 0 in whole())
        compose.onNodeWithTag("tuto_quit").performScrollTo().performClick()
        assertEquals("« Quitter le tuto » at the end of the list", 1, quit)
    }

    @Config(qualifiers = "w392dp-h852dp-xhdpi")
    @Test fun theLastChapterIsInSightUpright() {
        list(15)
        assertTrue("the sixteenth chapter in sight: ${whole()}", 15 in whole())
        assertTrue("« Quitter le tuto » under the list", compose.onNodeWithTag("tuto_quit").fetchSemanticsNode().boundsInRoot.height > 0f)
    }
}
