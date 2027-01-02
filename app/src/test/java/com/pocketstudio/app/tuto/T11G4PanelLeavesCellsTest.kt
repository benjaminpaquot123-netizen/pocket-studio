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
 * Tour 11, TUTO-G4 / G5 / V4 / D06b: on the clap step (techno ch. 3), cells to touch on the grid, the panel open on
 * arrival leaves the screen [TUTO_SCREEN_LEAST] (a row of cells in sight) or folds to its one compact row; after
 * « Lire la suite » too. fr, ja, hi at 100, 130 and 200 %, rooms of a 360 dp phone and of a foldable, kit offer pinned.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T11G4PanelLeavesCellsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() { TutoHints.reset(); I18n.lang = Lang.FR }

    private fun nodes(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()

    private data class Look(val lang: Lang, val scale: Float, val room: Int, val level: TutoLevel)

    @Test
    fun clapPanelLeavesARowOfCells() {
        val faults = ArrayList<String>()
        val looks = listOf(Lang.FR, Lang.JA, Lang.HI).flatMap { l ->
            listOf(1f, 1.3f, 2f).flatMap { sc -> listOf(464, 520).flatMap { r -> TutoLevel.entries.map { Look(l, sc, r, it) } } }
        }
        var look by mutableStateOf(looks.first())
        compose.setContent {
            val d = LocalDensity.current
            key(look) {
                I18n.lang = look.lang
                TutoHints.gridInSight = true
                TutoHints.cells = 0 to setOf(0, 4)
                CompositionLocalProvider(LocalDensity provides Density(d.density, look.scale)) {
                    val chapters = TutoCourse.of("techno")!!.chaptersFor(look.level)
                    val c = chapters.indexOfFirst { ch -> ch.steps.any { it.id == "clap_do" || it.id == "clap_2" } }
                    val i = chapters[c].steps.indexOfFirst { it.id == "clap_do" || it.id == "clap_2" }
                    PocketStudioTheme {
                        TutoPanel(TutoUi(TutoProgress("techno", look.level, current = chapters[c].steps[i].id), chapters, c, i, open = true),
                            canShow = true, actions = TutoActions(), reducedMotion = true,
                            kit = { TutoKitCard("Techno", "4 Mo", progress = null, error = null, download = {}, later = {}) },
                            ceiling = look.room.dp - TUTO_SCREEN_LEAST * look.scale.coerceIn(1f, 2f), room = look.room.dp)
                    }
                }
            }
        }
        for (lk in looks) {
            look = lk
            compose.waitForIdle()
            val where = "${lk.lang.code} ${(lk.scale * 100).toInt()}% room=${lk.room} ${lk.level.code}"
            val px = compose.density.density
            // The screen keeps [TUTO_SCREEN_LEAST] (unscaled: the grid's cells keep their size at any font scale).
            val most = (lk.room - TUTO_SCREEN_LEAST.value) * px + 1f
            fun check(moment: String) {
                val h = compose.onNode(hasTestTag("tuto_panel"), useUnmergedTree = true).fetchSemanticsNode().size.height
                if (h > most && nodes("tuto_compact").isEmpty()) faults += "$where $moment: panel ${(h / px).toInt()} dp > ${(most / px).toInt()} dp, no cell in sight"
            }
            check("arrival")
            val more = nodes("tuto_text_more")
            if (more.isNotEmpty()) {
                compose.onNode(hasTestTag("tuto_text_more"), useUnmergedTree = true).performClick()
                compose.waitForIdle()
                check("after « Lire la suite »")
            }
        }
        assertTrue("${faults.size} faults:\n" + faults.joinToString("\n"), faults.isEmpty())
    }

    /** Squeezed to its compact row, « Déplier » gives the panel whole: its head (the chapter's title) and the kit offer. */
    @Test
    fun squeezedPanelUnfoldsWhole() {
        var squeezedSeen = 0
        val faults = ArrayList<String>()
        val looks = listOf(Lang.FR, Lang.JA).flatMap { l -> listOf(1.3f, 2f).map { Look(l, it, 464, TutoLevel.entries.first()) } }
        var look by mutableStateOf(looks.first())
        compose.setContent {
            val d = LocalDensity.current
            key(look) {
                I18n.lang = look.lang
                TutoHints.gridInSight = true
                TutoHints.cells = 0 to setOf(0, 4)
                CompositionLocalProvider(LocalDensity provides Density(d.density, look.scale)) {
                    val chapters = TutoCourse.of("techno")!!.chaptersFor(look.level)
                    val c = chapters.indexOfFirst { ch -> ch.steps.any { it.id == "clap_do" || it.id == "clap_2" } }
                    val i = chapters[c].steps.indexOfFirst { it.id == "clap_do" || it.id == "clap_2" }
                    PocketStudioTheme {
                        TutoPanel(TutoUi(TutoProgress("techno", look.level, current = chapters[c].steps[i].id), chapters, c, i, open = true),
                            canShow = true, actions = TutoActions(), reducedMotion = true,
                            kit = { TutoKitCard("Techno", "4 Mo", progress = null, error = null, download = {}, later = {}) },
                            ceiling = look.room.dp - TUTO_SCREEN_LEAST * look.scale.coerceIn(1f, 2f), room = look.room.dp)
                    }
                }
            }
        }
        for (lk in looks) {
            look = lk
            compose.waitForIdle()
            if (nodes("tuto_compact").isEmpty()) continue
            squeezedSeen++
            compose.onAllNodes(hasTestTag("tuto_fold"), useUnmergedTree = true)[0].performClick()
            compose.waitForIdle()
            val where = "${lk.lang.code} ${(lk.scale * 100).toInt()}%"
            if (nodes("tuto_compact").isNotEmpty()) faults += "$where: still the compact row"
            if (nodes("tuto_kit").isEmpty()) faults += "$where: no kit offer"
            if (nodes("tuto_chapter_title").isEmpty()) faults += "$where: no head (chapter's title)"
        }
        assertTrue("no squeezed panel met", squeezedSeen > 0)
        assertTrue("${faults.size} faults:\n" + faults.joinToString("\n"), faults.isEmpty())
    }
}
