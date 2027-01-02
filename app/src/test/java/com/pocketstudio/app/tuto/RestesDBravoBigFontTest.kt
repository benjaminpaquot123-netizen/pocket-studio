package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * RESTES-D 5 (L34 reste 12, T14-N30's other half): « Bravo, chapitre fini ! » (`TutoPanel.kt`, the chapter's end) is
 * read whole at 130 % (and 200 %) on a 360 dp phone, in every language: the banner wholly in sight, its title neither
 * cut nor « … ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h740dp")
class RestesDBravoBigFontTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
        TutoHints.gridInSight = false
        TutoHints.cells = null
    }

    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()

    @Test
    fun chapterDoneBravoReadsWholeAtBigFont() {
        val chapters = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Facile)
        val first = chapters[0]
        val last = first.steps.lastIndex
        val done = TutoUi(
            TutoProgress("techno", TutoLevel.Facile, current = first.steps[last].id, done = first.steps.map { it.id }.toSet()),
            chapters, 0, last,
        ).copy(bravo = true)
        var scale by mutableStateOf(1f)
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                val local = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(local.density, scale), LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    PocketStudioTheme { TutoPanel(done, canShow = true, actions = TutoActions(), reducedMotion = true, mine = true) }
                }
            }
        }
        val faults = mutableListOf<String>()
        for (grid in listOf(false, true)) for (s in listOf(1.3f, 2f)) for (l in Lang.entries) {
            TutoHints.gridInSight = grid
            TutoHints.cells = if (grid) 0 to setOf(0, 4, 8, 12) else null
            scale = s; lang = l; I18n.lang = l
            compose.waitForIdle()
            val id = "${l.name} ${(s * 100).toInt()} %${if (grid) " (grid)" else ""}"
            val banner = nodes("tuto_bravo").firstOrNull()
            if (banner == null) { faults += "$id: no « Bravo »"; continue }
            if (banner.boundsInRoot.height < banner.size.height - 1f) faults += "$id: « Bravo » seen ${banner.boundsInRoot.height.toInt()} of ${banner.size.height} px"
            val title = nodes("tuto_chapter_done").firstOrNull()
            if (title == null) { faults += "$id: no « chapitre fini »"; continue }
            if (title.boundsInRoot.height < title.size.height - 1f) faults += "$id: « chapitre fini » seen ${title.boundsInRoot.height.toInt()} of ${title.size.height} px"
            val layouts = mutableListOf<TextLayoutResult>()
            title.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
            val t = layouts.firstOrNull()
            // Not hasVisualOverflow: under Robolectric a short text laid out narrower than its box says it overflows its width
            // (PadLiveSceneTest). Cut means lines lost at the bottom or a « … ».
            if (t != null && (t.didOverflowHeight || (0 until t.lineCount).any { t.isLineEllipsized(it) })) faults += "$id: « chapitre fini » cut"
        }
        assertTrue(faults.joinToString("\n"), faults.isEmpty())
    }
}
