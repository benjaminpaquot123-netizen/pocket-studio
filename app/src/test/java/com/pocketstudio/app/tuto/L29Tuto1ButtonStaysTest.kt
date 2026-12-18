package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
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
 * L29, TUTOA-32 (seats t9-06, t9-12): « Quand un exemple finit ou que mon morceau joue, le bouton sous mon doigt garde sa
 * place et son rôle. » The step got done under the finger (the example ended, or the user's song played): the big
 * button went away and « Écouter l'exemple » slid into its place; a touch meant to stop started the example.
 * On every listening step, a finger on the big button (or on « Suivant → ») finds the same role there once the step is done.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class L29Tuto1ButtonStaysTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() { I18n.lang = Lang.FR }

    private var scale by mutableStateOf(1f)
    private var shown by mutableStateOf<TutoUi?>(null)
    private var minePlaying by mutableStateOf(false)
    private var mineFirst by mutableStateOf(false)

    private fun node(tag: String): SemanticsNode? = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()

    private val buttons = listOf("tuto_next_big", "tuto_next", "tuto_prev", "tuto_listen", "tuto_play_mine", "tuto_mark", "tuto_show", "tuto_do", "tuto_need", "tuto_chapters")
    private val nexts = setOf("tuto_next_big", "tuto_next")

    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun theButtonUnderTheFingerKeepsItsRole() {
        compose.setContent {
            val d = LocalDensity.current
            val u = shown ?: return@setContent
            key(scale, u.current.id) {
                CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                    PocketStudioTheme {
                        TutoPanel(u, canShow = true, actions = TutoActions(), reducedMotion = true, mine = true, minePlaying = minePlaying, mineFirst = mineFirst)
                    }
                }
            }
        }
        val wrong = ArrayList<String>()
        var cases = 0
        for (style in listOf("techno", "jump_up", "house")) for (level in TutoLevel.entries) {
            val chapters = TutoCourse.of(style)!!.chaptersFor(level)
            val places = chapters.flatMapIndexed { c, ch -> ch.steps.indices.map { c to it } }
            fun ui(p: Pair<Int, Int>, done: Boolean, playing: Boolean): TutoUi {
                val id = chapters[p.first].steps[p.second].id
                val before = places.takeWhile { it != p }.map { chapters[it.first].steps[it.second].id }.toSet()
                return TutoUi(TutoProgress(style, level, current = id, done = if (done) before + id else before), chapters, p.first, p.second, open = true, playing = playing)
            }
            for (p in places.filter { chapters[it.first].steps[it.second].listening }) for (s in listOf(1f, 2f)) for (mineCase in listOf(false, true)) {
                val step = chapters[p.first].steps[p.second]
                val where = "$style ${level.code} ${(s * 100).toInt()} % ${step.id}${if (mineCase) " (my song plays)" else " (the example ends)"}"
                scale = s
                mineFirst = mineCase
                minePlaying = mineCase
                shown = ui(p, done = false, playing = !mineCase)
                compose.waitForIdle()
                val panel = node("tuto_panel")?.boundsInRoot ?: continue
                val aims = listOf(if (mineCase) "tuto_play_mine" else "tuto_listen", "tuto_next").mapNotNull { t ->
                    node(t)?.let { t to Offset(it.boundsInRoot.center.x, panel.bottom - it.boundsInRoot.center.y) }
                }
                if (aims.isEmpty()) continue
                shown = ui(p, done = true, playing = false)
                compose.waitForIdle()
                cases++
                val after = node("tuto_panel")!!.boundsInRoot
                for ((tag, finger) in aims) {
                    val at = Offset(finger.x, after.bottom - finger.y)
                    val under = buttons.filter { t -> compose.onAllNodes(hasTestTag(t), useUnmergedTree = true).fetchSemanticsNodes().any { it.boundsInRoot.contains(at) } }
                    val ok = if (tag == "tuto_next") under.any { it in nexts } else tag in under
                    if (!ok) wrong += "$where: finger on $tag, now under it ${under.ifEmpty { listOf("nothing") }}"
                }
            }
        }
        assertTrue("nothing tested", cases > 0)
        assertTrue("$cases cases, ${wrong.size} wrong:\n" + wrong.take(40).joinToString("\n"), wrong.isEmpty())
    }
}
