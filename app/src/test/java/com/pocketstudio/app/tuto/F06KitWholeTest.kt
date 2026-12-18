package com.pocketstudio.app.tuto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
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
 * Lot F06, TUTOA-16 (tour 6, B/b #8, German): at each step of the first chapter, the kit's download button was cut
 * and covered by « Weiterlesen ⌄ ». On a 360 dp phone, in German and the other long languages, at every step of
 * chapter 1 and at each chapter's start: « Télécharger » and « Plus tard » are whole in sight and no « Lire la suite »
 * lies over them, with the step's « Bravo » banner shown or not.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class F06KitWholeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
        TutoHints.reset()
    }

    private fun bounds(tag: String): List<Rect> =
        compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot }

    @Test
    fun theKitButtonsAreWholeAndUncoveredInLongLanguages() {
        val hidden = ArrayList<String>()
        var met = 0
        var banners = 0
        run {
            val style = "house"
            val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile)
            val at = (chapters[0].steps.indices.map { 0 to it } + chapters.indices.map { it to 0 }).distinct()
                .filter { (c, i) -> chapters[c].steps[i].id != "ready" }
            var lang by mutableStateOf(Lang.FR)
            var p by mutableStateOf(at.first())
            var banner by mutableStateOf(false)
            compose.setContent {
                key(lang, p, banner) {
                    val (c, i) = p
                    val id = chapters[c].steps[i].id
                    val done = if (banner) setOf(id) else emptySet()
                    val shown = TutoUi(TutoProgress(style, TutoLevel.Facile, done = done, current = id), chapters, c, i, open = true, bravo = banner)
                    PocketStudioTheme {
                        TutoPanel(shown, canShow = true, actions = TutoActions(), reducedMotion = true,
                            kit = { TutoKitCard("House", "4 Mo", progress = null, error = null, download = {}, later = {}) })
                    }
                }
            }
            for (l in listOf(Lang.DE, Lang.NL, Lang.PT_BR, Lang.PL, Lang.ES, Lang.IT, Lang.TR, Lang.ID, Lang.HI, Lang.AR)) for (q in at) for (bn in listOf(false, true)) {
                I18n.lang = l
                lang = l
                p = q
                banner = bn
                compose.waitForIdle()
                val where = "$style ${l.code} ${chapters[q.first].steps[q.second].id}${if (bn) " banner" else ""}"
                if (bn) {
                    // The banner takes the words' place and the kit offer waits for the next step: the banner whole.
                    val b = compose.onAllNodes(hasTestTag("tuto_bravo"), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
                    if (b == null) { hidden += "$where: no banner"; continue }
                    banners++
                    if (b.boundsInRoot.height < b.size.height - 1f) hidden += "$where: banner ${b.boundsInRoot.height.toInt()} of ${b.size.height} px seen"
                    if (bounds("tuto_kit_download").isEmpty()) continue
                }
                val more = bounds("tuto_text_more")
                for (tag in listOf("tuto_kit_download", "tuto_kit_later")) {
                    val b = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
                    if (b == null) { hidden += "$where: no $tag"; continue }
                    met++
                    if (b.boundsInRoot.height < b.size.height - 1f) hidden += "$where: $tag ${b.boundsInRoot.height.toInt()} of ${b.size.height} px seen"
                    if (more.any { it.overlaps(b.boundsInRoot) }) hidden += "$where: $tag under « Lire la suite »"
                }
            }
        }
        assertTrue("no kit offer met", met > 0)
        assertTrue("no banner met", banners > 0)
        assertTrue("${hidden.size} hidden:\n" + hidden.take(40).joinToString("\n"), hidden.isEmpty())
    }
}
