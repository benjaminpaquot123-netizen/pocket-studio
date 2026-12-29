package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.acid.AcidActions
import com.pocketstudio.app.acid.AcidScreen
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.WizardAcid
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** Lot C18T-56: « Le chapitre de la 303 fini, un second « Écris-moi une ligne » ne le défait pas. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class C18t56AcidTest {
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
    private var random = 0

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

    private var shown: TutoController? = null

    private fun open(c: TutoController?) {
        shown = c
        TutoHints.active = c != null
        compose.setContent {
            val p by flow.collectAsState()
            val u = c?.ui?.collectAsState()?.value
            LaunchedEffect(p, u?.current?.id) { TutoHints.acid = c?.acidHints(p) }
            PocketStudioTheme {
                AcidScreen(acid = p.acid, playing = false, currentStep = -1, selected = 0,
                    actions = AcidActions(generate = { random++; flow.value = flow.value.copy(acid = WizardAcid.generateFor(flow.value)) }))
            }
        }
        compose.waitForIdle()
    }

    private fun touchWrite() {
        compose.onNodeWithTag("acid_generate").performClick()
        compose.waitForIdle()
        // The look at the song is made on another thread.
        repeat(20) { idle(50); Thread.sleep(5) }
        compose.waitForIdle()
    }

    private fun finished(style: String, level: TutoLevel): TutoController {
        val c = at303(style, level)
        open(c)
        touchWrite()
        assertTrue("$style $level: the step is ticked", c.ui.value!!.current.id in c.ui.value!!.progress.done)
        return c
    }

    @Test
    fun uneAutreLigneNeDefaitPasLeChapitre() {
        val c = finished("acid_house", TutoLevel.Facile)
        val step = c.ui.value!!.current
        val asked = flow.value.acid
        repeat(2) {
            touchWrite()
            assertEquals("the button invents again", it + 1, random)
            assertTrue("witness: another line", flow.value.acid != asked)
            assertTrue("touch ${it + 2}: the step stays done", step.id in c.ui.value!!.progress.done)
            assertNull("nothing to fix is said", c.ui.value!!.made)
            assertTrue("no dotted cell, no cross: nothing is asked", TutoHints.acid.isNullOrEmpty() && TutoAcidLine.erase.isEmpty())
        }
    }

    /** Control: the notes taken back (« Annuler ») are to write again. */
    @Test
    fun control_laLigneEffaceeEstARefaire() {
        val c = finished("acid_house", TutoLevel.Facile)
        val step = c.ui.value!!.current
        touchWrite()
        flow.value = flow.value.copy(acid = TutoTarget.of("acid_house")!!.blank().acid)
        await("to do again") { step.id !in c.ui.value!!.progress.done }
    }

    /** Control: one note of the line asked taken away by hand: to do again, as before. */
    @Test
    fun control_uneNoteEnleveeEstARefaire() {
        val c = finished("acid_house", TutoLevel.Facile)
        val step = c.ui.value!!.current
        val a = flow.value.acid
        val i = a.steps.indexOfFirst { it.gate }
        flow.value = flow.value.copy(acid = a.copy(steps = a.steps.mapIndexed { k, s -> if (k == i) s.copy(gate = false) else s }))
        await("to do again") { step.id !in c.ui.value!!.progress.done }
    }
}
