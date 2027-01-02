package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/** V1-118: a step called back from the end of the course opens the part to correct. */
@RunWith(RobolectricTestRunner::class)
class C18t29RetourTest {
    private class MemoryStore : TutoStore {
        val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) {
            if (progress == null) saved.remove(projectId) else saved[projectId] = progress
        }
    }

    private class Player : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean = true
        override fun stop() {}
        override fun heard(): Long = 0L
    }

    private val scope = MainScope()
    private val store = MemoryStore()

    @After
    fun end() = scope.cancel()

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun settle() = repeat(40) { idle(50); Thread.sleep(5) }

    private fun controller(flow: MutableStateFlow<Project>) = TutoController(
        scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
        render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
    ).also { idle() }

    /** The parts « Groove » and « Drop », the kick in both; [shown] on the screen. */
    private fun song(style: String, shown: Int): Project {
        val target = TutoTarget.of(style)!!
        val kick = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.first { it.check == "lane:kick" }
        val loop = TutoChecks.show(kick, target.blank(), target)!!
        return loop.renameScene(0, "Groove").switchScene(1).copy(drums = loop.drums).renameScene(1, "Drop").switchScene(shown).sanitized()
    }

    /** The course over but [left]; « Suivant » on its last step, then [left] touched in the end's list. */
    private fun calledBack(style: String, left: String, flow: MutableStateFlow<Project>, atEnd: Boolean = true, level: TutoLevel = TutoLevel.Facile) {
        val all = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
        store.saved["p1"] = TutoProgress(style, level, done = all.map { it.id }.toSet() - left, current = all.last().id, active = true)
        val c = controller(flow)
        c.resume(); settle()
        if (atEnd) { c.next(); settle(); assertTrue("witness: the end shows what is left", c.ui.value!!.atEnd) }
        val (ch, st) = c.ui.value!!.placeOf(c.ui.value!!.chapters.flatMap { it.steps }.first { it.id == left })
        c.goTo(ch, st); settle()
        assertEquals("witness: the step is the current one", left, c.ui.value!!.current.id)
        c.close()
    }

    private fun shown(p: Project) = p.allScenes[p.scene].label

    /** The hats of the loop, not right: the main loop (« Groove ») opens, not the « Drop » shown. */
    @Test
    fun lEtapeRappeleeOuvreLaBoucleACorriger() {
        val flow = MutableStateFlow(song("house", shown = 1))
        calledBack("house", "hat_do", flow)
        assertEquals("Groove", shown(flow.value))
    }

    /** A step that names its part: that part opens. */
    @Test
    fun lEtapeRappeleeOuvreSaPartie() {
        val flow = MutableStateFlow(song("afro_house", shown = 1))
        calledBack("afro_house", "filter", flow, level = TutoLevel.Pro)
        assertEquals("Groove", shown(flow.value))
    }

    /** Control: a step chosen in « Chapitres » on the way leaves the part the user shows. */
    @Test
    fun control_unChapitreChoisiEnCheminLaisseLaPartie() {
        val flow = MutableStateFlow(song("house", shown = 1))
        calledBack("house", "hat_do", flow, atEnd = false)
        assertEquals("Drop", shown(flow.value))
    }
}
