package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.unit.Density
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot L32 (LOT-TUTO-ECRANS-4): at 200 %, the step's two arrows beside the main button showed their icons only. Seen by
 * the user: « Précédent » and « Suivant » keep their words there, the arrows still beside « Y aller ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h740dp")
class L32ArrowsWordsTest {
    @get:Rule
    val compose = createComposeRule()

    private val chapters = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Facile)

    private fun texts(n: SemanticsNode): List<String> =
        (n.config.getOrNull(SemanticsProperties.Text)?.map { it.text }.orEmpty()) + n.children.flatMap { texts(it) }

    @Test
    fun arrowsBesideKeepTheirWordsAt200() {
        val (ch, at) = chapters.withIndex().firstNotNullOf { (c, chapter) ->
            chapter.steps.indexOfFirst { it.spot.isNotEmpty() && it.spot != TutoController.KEY_SPOT && !it.manual && it.listen.isEmpty() }.takeIf { it > 0 }?.let { c to it }
        }
        val ui = TutoUi(TutoProgress("techno", TutoLevel.Facile, current = chapters[ch].steps[at].id), chapters, ch, at)
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, 2f)) {
                PocketStudioTheme { TutoPanel(ui, canShow = false, actions = TutoActions(), reducedMotion = true) }
            }
        }
        compose.waitForIdle()
        val main = compose.onAllNodesWithTag("tuto_do", useUnmergedTree = true).fetchSemanticsNodes().single().boundsInRoot
        for ((tag, word) in listOf("tuto_prev" to "Précédent", "tuto_next" to "Suivant")) {
            val n = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().single()
            val b = n.boundsInRoot
            assertTrue("$tag stands beside « Y aller » ($b vs $main)", b.center.y in main.top..main.bottom)
            assertTrue("$tag shows its word « $word » at 200 %: ${texts(n)}", texts(n).any { it.contains(word) })
        }
    }
}
