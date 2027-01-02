package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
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

/** C18T-56, V1-022: a chapter opened again from the list shows the step it still misses. */
@RunWith(RobolectricTestRunner::class)
class C18t56ChapitreTest {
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

    /** The course with chapter 2's step [missing] left aside, shown on the last chapter. */
    private fun course(missing: Int?): TutoController {
        val all = TutoCourse.of("trap")!!.chaptersFor(TutoLevel.Pro)
        val aside = missing?.let { all[1].steps[it].id }
        store.saved["p1"] = TutoProgress("trap", TutoLevel.Pro, done = all.flatMap { it.steps }.map { it.id }.toSet() - setOfNotNull(aside), current = all.last().steps.last().id)
        val c = controller(MutableStateFlow(TutoTarget.of("trap")!!.blank()))
        c.resume(); settle()
        return c
    }

    @Test
    fun unChapitreRouvertSOuvreSurLEtapeQuiManque() {
        val last = TutoCourse.of("trap")!!.chaptersFor(TutoLevel.Pro)[1].steps.lastIndex
        assertTrue("control: a chapter of several steps", last > 0)
        val c = course(last)
        c.goTo(1); settle()
        assertEquals(1 to last, c.ui.value!!.chapter to c.ui.value!!.step)
    }

    @Test
    fun unChapitreFiniSOuvreASonDebut() {
        val c = course(null)
        c.goTo(1); settle()
        assertEquals(1 to 0, c.ui.value!!.chapter to c.ui.value!!.step)
    }

    @Test
    fun uneEtapeDemandeeEstCelleMontree() {
        val c = course(1)
        c.goTo(1, 0); settle()
        assertEquals(1 to 0, c.ui.value!!.chapter to c.ui.value!!.step)
    }

    /** In Pro an example not heard holds nothing back: a chapter never begun still opens on its example, not after it. */
    @Test
    fun unChapitreJamaisCommenceSOuvreSurSonExemple() {
        val all = TutoCourse.of("trap")!!.chaptersFor(TutoLevel.Pro)
        val at = all.indices.first { it > 0 && all[it].steps.size > 1 && all[it].steps[0].listening }
        store.saved["p1"] = TutoProgress("trap", TutoLevel.Pro, done = emptySet(), current = all[0].steps[0].id)
        val c = controller(MutableStateFlow(TutoTarget.of("trap")!!.blank()))
        c.resume(); settle()
        assertTrue("witness: the example counts as settled", c.ui.value!!.settled(all[at].steps[0]))
        c.goTo(at); settle()
        assertEquals(at to 0, c.ui.value!!.chapter to c.ui.value!!.step)
    }
}
