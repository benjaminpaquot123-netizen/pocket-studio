package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.Project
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Tour 9, lot « tuto-fix-0.22.1 » (T31, seat lotT/b, Simple, English): « Je le fais » on the last step (« Partager »)
 * folded the panel; the share ticked the step and the course ended folded, one line « Tuto fini : bravo ! » and no way
 * on (ni « Écouter », ni « Recommencer », ni « Fermer »). The step that finishes the course opens the end's card
 * (atEnd), folded or not, in Simple and in Pro.
 */
@RunWith(RobolectricTestRunner::class)
class Tour9TutoFinishedOpensTest {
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

    private fun idle(ms: Long = 50) = repeat((ms / 25).toInt().coerceAtLeast(2)) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(25)); Thread.sleep(5) }

    @Test
    fun theShareThatFinishesTheCourseOpensTheEndCard() {
        for (style in listOf("techno", "jump_up")) for (level in listOf(TutoLevel.Facile, TutoLevel.Pro)) {
            val target = TutoTarget.of(style)!!
            val all = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
            val last = all.last()
            assertEquals("$style $level: the course ends on the share", "shared", last.check)
            val store = MemoryStore()
            store.save("p1", TutoProgress(style, level, current = last.id, done = all.map { it.id }.toSet() - last.id))
            val flow = MutableStateFlow<Project>(target.blank())
            val c = TutoController(
                scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
                render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
            )
            idle()
            c.resume()
            idle(200)
            assertEquals(last.id, c.ui.value!!.current.id)
            c.doIt()
            assertFalse("$style $level: « Je le fais » folds", c.ui.value!!.open)
            flow.value = flow.value.copy(guide = flow.value.guide.withStatus(TutoChecks.SHARED_CARD, GuideStatus.DONE, 0L, "keep"))
            idle(300)
            val u = c.ui.value!!
            assertTrue("$style $level: the share ticked the last step", u.finished)
            assertTrue("$style $level: finished, the panel stays folded on « Tuto fini : bravo ! » with no way on", u.open && u.atEnd)
        }
    }
}
