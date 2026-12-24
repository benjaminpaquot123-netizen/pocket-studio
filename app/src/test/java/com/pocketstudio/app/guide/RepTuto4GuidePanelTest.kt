package com.pocketstudio.app.guide

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.learn.SoundGlossary
import com.pocketstudio.model.guide.GuideStages
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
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
 * REP-TUTO-4, DIALOG-72. Acceptance: « Le panneau Guide montre chaque phrase en entier, ni sous la barre du bas ni
 * rognée au bord (japonais, turc, 360 dp, 130 %). »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class RepTuto4GuidePanelTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
    }

    private fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap { all(it) }

    private fun cutTexts(): List<String> = compose.onAllNodesWithTag("guide_panel", useUnmergedTree = true).fetchSemanticsNodes().flatMap { all(it) }.mapNotNull { n ->
        val text = n.config.getOrNull(SemanticsProperties.Text)?.joinToString("") ?: return@mapNotNull null
        val layouts = mutableListOf<TextLayoutResult>()
        n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        val r = layouts.firstOrNull() ?: return@mapNotNull null
        val clipped = r.didOverflowHeight || (0 until r.lineCount).any { r.isLineEllipsized(it) } ||
            r.lineCount == 1 && r.multiParagraph.maxIntrinsicWidth > r.size.width + 0.5f
        if (clipped && text.isNotBlank()) "« $text »" else null
    }

    /** The longest of the glossary in [lang]: the card's word line at its worst. */
    private fun whole(lang: Lang) {
        I18n.lang = lang
        val word = SoundGlossary.ALL.maxBy { it.text.length }
        val why = word.text
        val names = SoundGlossary.ALL.map { it.term }.sortedByDescending { it.length }.take(3)
        val card = GuideCardUi(
            "start.beat", GuideStages.START, "song", "decide", why, why,
            options = listOf(GuideOptionUi("a", tr("Pose un rythme"), why, value = null, opens = null, refused = false, edits = true, listen = "a")),
            elsewhere = emptyList(), lexicon = word.key, status = GuideStatus.TODO, alert = false, undoable = false,
            effects = names.mapIndexed { i, n -> GuideFxUi(if (i < 2) "bass" else "drums", if (i < 2) tr("Basse") else tr("Batterie"), n, why, false, "fx$i") },
        )
        val ui = GuideUi(
            loading = false, percent = 0, done = 1, total = 30, next = card, step = 1, cards = mapOf(card.id to card),
            plan = listOf(GuideStageUi(GuideStages.START, tr("Pose un rythme"), listOf(GuidePlanItem(card.id, why, GuideStatus.TODO, false)))),
        )
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, 1.3f)) {
                PocketStudioTheme { GuidePanel(ui, selected = null, listen = null, notice = null, actions = GuidePanelActions(), height = 420.dp, reducedMotion = true) }
            }
        }
        compose.waitForIdle()
        val cut = LinkedHashSet(cutTexts())
        for (tag in listOf("guide_fx_track_bass", "guide_where_toggle", "guide_stage_${GuideStages.START}")) {
            if (compose.onAllNodesWithTag("guide_item_${card.id}", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) break
            compose.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo().performClick()
            compose.waitForIdle()
            cut += cutTexts()
        }
        // The last line comes into view, above the panel's lower edge.
        val last = compose.onNodeWithTag("guide_item_${card.id}", useUnmergedTree = true).performScrollTo().fetchSemanticsNode()
        val panel = compose.onNodeWithTag("guide_panel", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue("${lang.code}: the plan's line ends under the bar", last.boundsInRoot.bottom <= panel.boundsInRoot.bottom && last.boundsInRoot.height >= last.size.height - 1f)
        assertTrue("${lang.code}: ${cut.joinToString()}", cut.isEmpty())
    }

    @Test
    fun japaneseWhole() = whole(Lang.JA)

    @Test
    fun turkishWhole() = whole(Lang.TR)
}
