package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 14, T14-TUTO-3 (N30, seat lotA/d #137, Spanish at 130 %): the panel shed over the cells to touch (its head gone,
 * the words to two lines) kept that once the step was done: « Bravo » was cut and the chapter's title hidden.
 * Acceptance: « À 130 %, le message de fin de chapitre se lit en entier. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T14Tuto3BravoWholeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() { TutoHints.reset(); I18n.lang = Lang.FR }

    private fun nodes(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()

    @Test
    fun bravoAfterShedPanelIsWhole() {
        val faults = ArrayList<String>()
        var shedSeen = 0
        val langs = listOf(Lang.ES, Lang.FR, Lang.JA)
        var lang by mutableStateOf(langs.first())
        var done by mutableStateOf(false)
        compose.setContent {
            val d = LocalDensity.current
            key(lang) {
                I18n.lang = lang
                TutoHints.gridInSight = true
                TutoHints.cells = 0 to setOf(0, 4)
                CompositionLocalProvider(LocalDensity provides Density(d.density, 1.3f)) {
                    val level = TutoLevel.entries.first()
                    val chapters = TutoCourse.of("techno")!!.chaptersFor(level)
                    val c = chapters.indexOfFirst { ch -> ch.steps.any { it.id == "clap_do" || it.id == "clap_2" } }
                    val i = chapters[c].steps.indexOfFirst { it.id == "clap_do" || it.id == "clap_2" }
                    val id = chapters[c].steps[i].id
                    PocketStudioTheme {
                        TutoPanel(TutoUi(TutoProgress("techno", level, done = if (done) setOf(id) else emptySet(), current = id), chapters, c, i, open = true, bravo = done),
                            canShow = true, actions = TutoActions(), reducedMotion = true,
                            ceiling = 464.dp - TUTO_SCREEN_LEAST * 1.3f, room = 464.dp)
                    }
                }
            }
        }
        for (l in langs) {
            done = false
            lang = l
            compose.waitForIdle()
            if (nodes("tuto_chapter_title").isEmpty()) shedSeen++
            done = true
            compose.waitForIdle()
            if (nodes("tuto_bravo").isEmpty()) faults += "${l.code}: no « Bravo »"
            if (nodes("tuto_chapter_title").isEmpty()) faults += "${l.code}: head (chapter's title) hidden at « Bravo »"
            if (nodes("tuto_text_more").isNotEmpty()) faults += "${l.code}: « Bravo » cut (« Lire la suite » shown)"
        }
        assertTrue("no shed panel met before « Bravo »", shedSeen > 0)
        assertTrue("${faults.size} faults:\n" + faults.joinToString("\n"), faults.isEmpty())
    }
}
