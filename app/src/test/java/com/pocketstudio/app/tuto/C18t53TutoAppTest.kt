package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot C18T-53, on the whole app: the kick step's words over its cells, and what « Suivant » says when it is touched too soon. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class C18t53TutoAppTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        org.robolectric.RuntimeEnvironment.setFontScale(1f)
        TutoTestHooks.kitOffer = true
        TutoHints.reset()
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
    private fun has(tag: String) = nodes(tag).isNotEmpty()
    private fun settle() = repeat(20) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }
    private fun click(tag: String) { compose.onAllNodesWithTag(tag).onFirst().performClick(); settle() }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    /** The techno course on step [current], its cells brought into sight by its own buttons, the panel unfolded. */
    private fun open(current: String, font: Float, lang: Lang, level: TutoLevel) {
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        TutoTestHooks.kitOffer = false
        val target = TutoTarget.of("techno")!!
        val done = TutoCourse.of("techno")!!.chaptersFor(level).flatMap { it.steps }.takeWhile { it.id != current }.map { it.id }.toSet()
        h.start(simple = level == TutoLevel.Facile, lang = lang, build = {
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("techno", level, done = done, current = current))
        })
        await("the panel") { has("tuto_panel") }
        if (has("tuto_need")) click("tuto_need")
        if (has("tuto_do")) click("tuto_do")
        await("the dotted cells") { has("tuto_hint") }
        settle()
        if (!has("tuto_text")) { click("tuto_fold") }
        settle()
    }

    private fun whole(n: SemanticsNode) = Rect(n.positionInRoot.x, n.positionInRoot.y, n.positionInRoot.x + n.size.width, n.positionInRoot.y + n.size.height)

    /** What of [n]'s words is not in sight: cut by « … », or out of what shows. */
    private fun cut(n: SemanticsNode): String? {
        val t = mutableListOf<TextLayoutResult>().also { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) }.firstOrNull()
        val said = n.config.getOrNull(SemanticsProperties.Text)?.joinToString().orEmpty()
        val seen = n.boundsInRoot
        return when {
            t != null && (t.hasVisualOverflow || t.isLineEllipsized(t.lineCount - 1)) -> "« $said » ends in « … »"
            seen.height < n.size.height - 1f -> "« $said » shows ${seen.height} of ${n.size.height} px"
            else -> null
        }
    }

    private fun tooSoon(font: Float, lang: Lang, level: TutoLevel) {
        open("kick_do", font, lang, level)
        click("tuto_next")
        val word = tr("Touche encore « Suivant » pour la passer quand même.")
        val said = nodes("tuto_made").ifEmpty { nodes("tuto_folded_text") }.firstOrNull()
        assertTrue("the warning shows", said != null)
        val texts = (listOf(said!!) + said.children).filter { it.config.getOrNull(SemanticsProperties.Text) != null }
        val at = "$lang ${(font * 100).toInt()} % $level"
        assertTrue("$at: up to « Suivant »: ${texts.map { it.config[SemanticsProperties.Text] }}", texts.any { n -> n.config[SemanticsProperties.Text].joinToString { it.text }.endsWith(word) })
        val faults = ArrayList<String>()
        texts.mapNotNull(::cut).forEach { faults += it }
        for (tag in listOf("tuto_chapter_title", "tuto_fold")) {
            val n = nodes(tag).firstOrNull()
            if (n == null) faults += "no $tag" else if (n.boundsInRoot.height < n.size.height - 1f) faults += "$tag shows ${n.boundsInRoot.height} of ${n.size.height} px"
        }
        assertEquals("$at", emptyList<String>(), faults)
    }

    /**
     * V1-255 « Je touche « Suivant » trop tôt : l'avertissement se lit en entier, jusqu'à « Suivant ». » and
     * V1-262 « L'avertissement s'affiche : le titre de l'étape et la flèche pour replier restent visibles. »
     */
    @Test fun nextTooSoonIsReadWholeUnderTheTitle() = tooSoon(1f, Lang.FR, TutoLevel.Facile)
    @Test fun nextTooSoonIsReadWholeUnderTheTitleAt130() = tooSoon(1.3f, Lang.FR, TutoLevel.Facile)
    @Test fun nextTooSoonIsReadWholeUnderTheTitleInGermanAt130() = tooSoon(1.3f, Lang.DE, TutoLevel.Pro)
    @Test fun nextTooSoonIsReadWholeUnderTheTitleAt200() = tooSoon(2f, Lang.FR, TutoLevel.Facile)

    private fun kick(font: Float, lang: Lang) {
        open("kick_do", font, lang, TutoLevel.Facile)
        val at = "$lang ${(font * 100).toInt()} %"
        val said = nodes("tuto_text").ifEmpty { nodes("tuto_folded_text") }.first()
        val faults = ArrayList<String>()
        (listOf(said) + said.children).filter { it.config.getOrNull(SemanticsProperties.Text) != null }.mapNotNull(::cut).forEach { faults += it }
        val top = nodes("tuto_panel").first().boundsInRoot.top
        val rows = nodes("tuto_hint").map(::whole).groupBy { it.top.toInt() }
        if (rows.size != 2) faults += "${rows.size} rows of dotted cells"
        nodes("tuto_hint").forEach { n -> if (n.boundsInRoot.height < n.size.height - 1f) faults += "a cell shows ${n.boundsInRoot.height} of ${n.size.height} px" }
        rows.values.flatten().filter { it.bottom > top + 1f }.forEach { faults += "a cell under the panel: $it, panel at $top" }
        assertEquals(at, emptyList<String>(), faults)
    }

    /** V1-129 « La consigne du kick se lit en entier et les deux rangées de cases restent visibles. » */
    @Test fun theKicksWordsAndItsTwoRowsAreInSight() = kick(1f, Lang.FR)
    @Test fun theKicksWordsAndItsTwoRowsAreInSightAt130() = kick(1.3f, Lang.FR)
    @Test fun theKicksWordsAndItsTwoRowsAreInSightInGerman() = kick(1f, Lang.DE)
}
