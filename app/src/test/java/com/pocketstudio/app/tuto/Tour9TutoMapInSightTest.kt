package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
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
 * Tour 9, T9 (chapter « Comprendre les parties », step map_phrases): « Regarde la carte » and the map was cut under
 * « Pourquoi ? » (it was the last of the scrolling words, under the panel's 60 % cap). Acceptance: « l'étape me dit de
 * regarder la carte : la carte et toutes ses parties sont en entier dans le panneau », on a 360 x 640 phone, at 100 %,
 * 130 % and 200 %, in four languages, on every step of the map's chapter, at both levels.
 * Tour 9, series 3, T34 (« La carte des parties est entière ou absente, et elle revient dès qu'il y a la place »): at 200 %
 * on that phone the panel's room for its words (188 px) is smaller than the map's parts alone (208 px): the map was drawn
 * there cut, over « Pourquoi ? » and the words. It is left out there; wherever it is shown, it is whole.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp")
class Tour9TutoMapInSightTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
        TutoHints.reset()
    }

    @Test
    fun theMapIsWholeInThePanel() = played()

    @Test
    @Config(qualifiers = "w360dp-h640dp", fontScale = 1.3f)
    fun theMapIsWholeInThePanelAt130() = played()

    @Test
    @Config(qualifiers = "w360dp-h640dp", fontScale = 2f)
    fun theMapIsWholeInThePanelAt200() = played(absentOk = true)

    @Test
    @Config(qualifiers = "w800dp-h1280dp")
    fun theMapIsWholeInThePanelOnATablet() = played()

    private fun played(absentOk: Boolean = false) {
        var at by mutableStateOf(Triple("techno", TutoLevel.Facile, "map_phrases"))
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            key(at, lang) {
                val (style, level, id) = at
                val chapters = TutoCourse.of(style)!!.chaptersFor(level)
                val c = chapters.indexOfFirst { ch -> ch.steps.any { it.id == id } }
                val shown = TutoUi(TutoProgress(style, level, current = id), chapters, c, chapters[c].steps.indexOfFirst { it.id == id }, open = true)
                PocketStudioTheme {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                        TutoPanel(shown, canShow = true, actions = TutoActions(), map = tutoMap(style), reducedMotion = true)
                    }
                }
            }
        }
        fun nodes(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()
        val cut = ArrayList<String>()
        var maps = 0
        for (style in listOf("techno", "jump_up")) for (level in TutoLevel.entries) {
            val chapter = TutoCourse.of(style)!!.chaptersFor(level).firstOrNull { it.map } ?: continue
            for (step in chapter.steps) for (l in listOf(Lang.FR, Lang.EN, Lang.ES, Lang.DE)) {
                I18n.lang = l
                lang = l
                at = Triple(style, level, step.id)
                compose.waitForIdle()
                val where = "$style ${level.name} ${step.id} ${l.code}"
                val panel = nodes("tuto_panel").firstOrNull()?.boundsInRoot ?: run { cut += "$where: no panel"; null } ?: continue
                val map = nodes("tuto_map").firstOrNull()?.takeIf { !absentOk || it.size.height > 0 } ?: run { if (!absentOk) cut += "$where: no map"; null } ?: continue
                maps++
                val blocks = tutoMap(style).indices.mapNotNull { i -> // The part the step is about carries « tuto_map_lit_$i » in place of its block's tag.
                (nodes("tuto_map_block_$i").firstOrNull() ?: nodes("tuto_map_lit_$i").firstOrNull())?.let { "block $i" to it } }
                for ((name, n) in listOf("map" to map) + blocks) {
                    val b = n.boundsInRoot
                    if (b.height < n.size.height - 1f || b.width < n.size.width - 1f) cut += "$where: $name ${b.height.toInt()} of ${n.size.height} px seen"
                    else if (b.top < panel.top - 1f || b.bottom > panel.bottom + 1f) cut += "$where: $name out of the panel"
                }
                if (blocks.size != tutoMap(style).size) cut += "$where: ${blocks.size} of ${tutoMap(style).size} parts"
            }
        }
        assertTrue("too few maps met: $maps", absentOk || maps >= 16)
        assertTrue("${cut.size} cut:\n" + cut.take(40).joinToString("\n"), cut.isEmpty())
    }
}
