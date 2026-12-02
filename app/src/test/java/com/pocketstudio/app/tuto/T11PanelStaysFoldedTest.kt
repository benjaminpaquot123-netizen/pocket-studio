package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Tour 11, G2 (seat Bd, chap. 6): « La grille et les boutons ne bougent pas pendant que je touche. » After « Je le fais »
 * folded the panel, the step done and « Étape suivante » touched, the next step opened the panel again over the grid
 * (+134 px, the cells moved under the finger): the fold « Je le fais » made holds for the next steps, like the user's.
 */
@RunWith(RobolectricTestRunner::class)
class T11PanelStaysFoldedTest {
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

    @After
    fun end() = scope.cancel()

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    @Test
    fun theFoldOfJeLeFaisHoldsOnTheNextStep() {
        val target = TutoTarget.of("house")!!
        val flow = MutableStateFlow<Project>(target.blank())
        val c = TutoController(
            scope, "p-house", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
        )
        idle()
        c.start("house", TutoLevel.Facile)
        idle()
        // The first step the user makes with a gesture (not an example, not one only they tick), « Montre-moi »'s result ticks.
        var guard = 0
        fun makes(s: com.pocketstudio.model.tuto.TutoStep) = !s.listening && !s.manual &&
            TutoChecks.show(s, flow.value, target)?.let { TutoChecks.done(s, it, target) } == true
        while (!makes(c.ui.value!!.current) && guard++ < 30) { c.next(); idle(); c.next(); idle() }
        val step = c.ui.value!!.current
        assertTrue("the panel opens on the first step", c.ui.value!!.open)
        c.doIt(); idle()
        assertFalse("« Je le fais » folds the panel", c.ui.value!!.open)
        // The user does the step (the gesture's result), then « Étape suivante ».
        flow.value = TutoChecks.show(step, flow.value, target) ?: flow.value
        idle(300)
        c.next(); idle(300)
        val now = c.ui.value!!
        assertTrue("still on « ${step.id} », done ${now.progress.done}, bravo ${now.bravo}", now.current.id != step.id)
        assertEquals("the next step « ${now.current.id} » opened the panel again over the grid", false, now.open)
    }
}
