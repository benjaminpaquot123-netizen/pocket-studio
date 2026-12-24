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
 * Lot C18T-N11, the 303's chapter: « Ce que Montre-moi pose reste posé et valide l'étape. » and « La ligne écrite par
 * le bouton que le tuto entoure valide l'étape. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class C18tN11AcidTest {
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

    private val courses = TutoCourse.STYLES.flatMap { st ->
        TutoLevel.entries.filter { l -> TutoCourse.of(st)!!.chaptersFor(l).any { ch -> ch.steps.any { it.check == "notes:acid" } } }.map { st to it }
    }

    @Test
    fun ceQueMontreMoiPoseRestePoseEtValideLEtape() {
        assertTrue("$courses", courses.any { it.first == "acid_house" })
        for ((style, level) in courses) {
            val c = at303(style, level)
            val step = c.ui.value!!.current
            assertTrue(c.showMe())
            await("$style $level: the demonstration over") { c.ui.value?.demo == null }
            idle(500)
            assertTrue("$style $level: the notes shown stay", TutoChecks.done(step, flow.value, TutoTarget.of(style)!!))
            assertTrue("$style $level: the step is ticked", step.id in c.ui.value!!.progress.done)
            assertEquals("$style $level: one « Annuler »", 1, edits)
        }
    }

    /** Control: « Arrêter » on the way keeps nothing. */
    @Test
    fun control_arreterEnRouteRemetCommeAvant() {
        val c = at303("acid_house", TutoLevel.Facile)
        val was = flow.value
        assertTrue(c.showMe())
        await("a few notes in") { flow.value.acid.steps.count { it.gate } >= 3 }
        c.stopDemo()
        await("stopped") { c.ui.value?.demo == null }
        idle(500)
        assertEquals(was, flow.value)
        assertEquals(0, edits)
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
        idle(500)
        compose.waitForIdle()
    }

    private fun writes(style: String, level: TutoLevel) {
        val c = at303(style, level)
        val step = c.ui.value!!.current
        open(c)
        touchWrite()
        assertTrue("$style $level: the line written is the one asked", TutoChecks.done(step, flow.value, TutoTarget.of(style)!!))
        assertTrue("$style $level: the step is ticked", step.id in c.ui.value!!.progress.done)
        assertEquals("$style $level: one « Annuler »", 1, edits)
        // Done: the button is the generator again, as everywhere.
        touchWrite()
        assertEquals("the generator again", 1, random)
    }

    @Test
    fun leBoutonEntoureEcritLaLigneDemandee() = writes("acid_house", TutoLevel.Facile)

    @Test
    fun leBoutonEntoureEcritLaLigneDemandeeEnPro() = writes("acidcore", TutoLevel.Pro)

    /** Control: no tutorial, the button invents a line. */
    @Test
    fun control_sansTutoLeBoutonInvente() {
        flow = MutableStateFlow(TutoTarget.of("acid_house")!!.blank())
        open(null)
        touchWrite()
        assertEquals(1, random)
        assertFalse(flow.value.acid.steps.none { it.gate })
    }
}
