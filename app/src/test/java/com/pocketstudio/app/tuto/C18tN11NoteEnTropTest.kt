package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.acid.AcidActions
import com.pocketstudio.app.acid.AcidScreen
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Lot C18T-N11, point 8: « Un débutant qui a une note de trop sur la 303 voit, dans le tuto, quoi toucher pour vider la
 * case, le fait, et l'étape se termine. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class C18tN11NoteEnTropTest {
    @get:Rule
    val compose = createComposeRule()

    private class MemoryStore : TutoStore {
        val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) {
            if (progress == null) saved.remove(projectId) else saved[projectId] = progress
        }
    }

    private object Quiet : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean = true
        override fun stop() {}
        override fun heard(): Long = 0L
    }

    private val scope = MainScope()
    private lateinit var flow: MutableStateFlow<Project>
    private var before: Project? = null
    private var edits = 0

    @After
    fun end() {
        scope.cancel()
        TutoHints.reset()
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            idle(10)
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    /** The course of [style] opened on its first 303 step of [level], nothing written yet. */
    private fun at303(style: String, level: TutoLevel): TutoController {
        flow = MutableStateFlow(TutoTarget.of(style)!!.blank())
        before = null
        edits = 0
        val c = TutoController(
            scope, "p-$style-$level", flow, edit = { f -> edits++; flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Quiet, debounceMs = 10,
            demoShow = { frame -> if (frame != null) { if (before == null) before = flow.value; flow.value = frame } else { before?.let { flow.value = it }; before = null } },
            frameMs = 20, holdMs = 100, fadeMs = 50,
        )
        idle()
        c.start(style, level)
        val ch = c.ui.value!!.chapters.indexOfFirst { it.steps.any { s -> s.check == "notes:acid" } }
        c.goTo(ch, c.ui.value!!.chapters[ch].steps.indexOfFirst { it.check == "notes:acid" })
        idle(100)
        assertEquals("notes:acid", c.ui.value!!.current.check)
        return c
    }

    /** The course's line written, and a note too many on its [n] first silent cells (from [from]). */
    private fun tooMany(c: TutoController, style: String, n: Int, from: Int = 0): List<Int> {
        val line = TutoTarget.of(style)!!.acid!!
        val extra = (from until line.length).filter { !line.steps[it].gate }.take(n)
        assertEquals(n, extra.size)
        flow.value = flow.value.copy(acid = extra.fold(line) { a, i -> a.withStep(i, AcidStep(gate = true)) })
        await("the notes too many said") { c.ui.value?.made != null }
        return extra
    }

    private fun open(c: TutoController, simple: Boolean = true, tuto: Boolean = true) {
        TutoHints.active = tuto
        compose.setContent {
            val p by flow.collectAsState()
            val u by c.ui.collectAsState()
            LaunchedEffect(p, u?.current?.id) { TutoHints.acid = c.acidHints(p) }
            PocketStudioTheme {
                AcidScreen(acid = p.acid, playing = false, currentStep = -1, selected = 0, simple = simple,
                    actions = AcidActions(editStep = { f -> flow.value = flow.value.copy(acid = flow.value.acid.withStep(touched, f(flow.value.acid.steps[touched]))) }, selectStep = { touched = it }))
            }
        }
        compose.waitForIdle()
    }

    private var touched = 0

    private fun touch(i: Int) {
        compose.onNodeWithTag("acid_step_$i").performScrollTo().performClick()
        compose.waitForIdle()
        idle(300)
        compose.waitForIdle()
    }

    private fun crosses() = compose.onAllNodesWithTag("tuto_erase", useUnmergedTree = true).fetchSemanticsNodes().size

    @Test
    fun laCaseEnTropEstBarreeUnToucherLaVideEtLEtapeSeTermine() {
        val c = at303("acid_house", TutoLevel.Facile)
        val step = c.ui.value!!.current
        val extra = tooMany(c, "acid_house", 2)
        open(c)
        assertFalse(step.id in c.ui.value!!.progress.done)
        assertEquals("the cells to empty are crossed out", 2, crosses())
        val said = c.ui.value!!.made!!
        assertTrue(said, said.endsWith("Touche une case barrée pour la vider."))
        touch(extra[0])
        assertFalse("one touch empties it", flow.value.acid.steps[extra[0]].gate)
        assertEquals(1, crosses())
        touch(extra[1])
        assertFalse(flow.value.acid.steps[extra[1]].gate)
        assertEquals(0, crosses())
        await("the step ticked") { step.id in c.ui.value!!.progress.done }
        assertTrue(TutoChecks.done(step, flow.value, TutoTarget.of("acid_house")!!))
    }

    /** The cell to empty is in the line's second bar (« Case 32 »): that bar is shown, its cross with it. */
    @Test
    fun laCaseEnTropDUneAutreMesureEstMontree() {
        val style = TutoCourse.STYLES.first { (TutoTarget.of(it)?.acid?.length ?: 0) > 16 && TutoCourse.of(it)!!.chaptersFor(TutoLevel.Facile).any { ch -> ch.steps.any { s -> s.check == "notes:acid" } } }
        val c = at303(style, TutoLevel.Facile)
        val step = c.ui.value!!.current
        val extra = tooMany(c, style, 1, from = 16).single()
        open(c)
        idle(300)
        compose.waitForIdle()
        assertEquals("$style, cell ${extra + 1}: crossed out in sight", 1, crosses())
        touch(extra)
        await("the step ticked") { step.id in c.ui.value!!.progress.done }
    }

    /** Control: no word of crossed cells when only a note is wrong; no cross. */
    @Test
    fun control_uneNoteFausseNeBarreRien() {
        val c = at303("acid_house", TutoLevel.Facile)
        val line = TutoTarget.of("acid_house")!!.acid!!
        val i = line.steps.indexOfFirst { it.gate }
        flow.value = flow.value.copy(acid = line.withStep(i, line.steps[i].copy(accent = !line.steps[i].accent)))
        await("said") { c.ui.value?.made != null }
        open(c)
        assertFalse(c.ui.value!!.made!!.contains("barrée"))
        assertEquals(0, crosses())
    }

    /** Control: no tutorial, a touch on a note goes to the next one, as everywhere. */
    @Test
    fun control_sansTutoLeToucherChangeLaNote() {
        val c = at303("acid_house", TutoLevel.Facile)
        val extra = tooMany(c, "acid_house", 1)
        open(c, tuto = false)
        assertEquals(0, crosses())
        touch(extra[0])
        assertTrue(flow.value.acid.steps[extra[0]].gate)
        assertEquals(1, flow.value.acid.steps[extra[0]].note)
    }
}
