package com.pocketstudio.app.tuto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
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

/** V1-008: the chapters' list of a course just begun has no tick. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h2400dp")
class C18t29ListeTest {
    @get:Rule
    val compose = createComposeRule()

    private fun begun(style: String, level: TutoLevel): TutoUi {
        val chapters = TutoCourse.of(style)!!.chaptersFor(level)
        return TutoUi(TutoProgress(style, level, current = chapters[0].steps[0].id), chapters, 0, 0)
    }

    @Test
    fun unTutoNeufNaAucunChapitreCoche() {
        var ui by mutableStateOf(begun(TutoCourse.STYLES.first(), TutoLevel.Pro))
        compose.setContent { PocketStudioTheme { TutoChapterList(ui, goTo = {}, setLevel = {}, quit = {}, close = {}) } }
        val wrong = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            ui = begun(style, level)
            compose.waitForIdle()
            ui.chapters.forEachIndexed { i, c ->
                val row = hasAnyAncestor(hasTestTag("tuto_chapter_$i"))
                if (compose.onAllNodes(hasContentDescription("Fait") and row, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) wrong += "$style/$level ch.${i + 1} ticked"
                else if (compose.onAllNodes(hasText("0/${c.steps.size}") and row, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) wrong += "$style/$level ch.${i + 1} count"
            }
            if (compose.onAllNodes(hasText("l'étape 0", substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) wrong += "$style/$level step 0"
        }
        assertEquals(emptyList<String>(), wrong)
        assertTrue(TutoCourse.STYLES.isNotEmpty())
    }
}
