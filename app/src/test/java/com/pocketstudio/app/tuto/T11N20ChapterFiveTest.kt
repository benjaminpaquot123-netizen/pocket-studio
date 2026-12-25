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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Tour 11, T1 (N20, series « tuto 4 »): arriving at chapter 5, the panel still showed chapter 4 (its « Bravo »)
 * or came folded. « Chapitre suivant » on chapter 4's « Bravo » shows chapter 5's first step, open, with no
 * « Bravo » nor end card carried over; in Simple and in Pro.
 */
@RunWith(RobolectricTestRunner::class)
class T11N20ChapterFiveTest {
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
    fun chapterFiveArrivesOpenOnItsOwnFirstStep() {
        for (style in listOf("techno", "detroit", "house")) for (level in listOf(TutoLevel.Facile, TutoLevel.Pro)) {
            val target = TutoTarget.of(style)!!
            val chapters = TutoCourse.of(style)!!.chaptersFor(level)
            if (chapters.size < 5) continue
            val upTo4 = chapters.take(4).flatMap { it.steps }
            val last4 = chapters[3].steps.last()
            val store = MemoryStore()
            store.save("p1", TutoProgress(style, level, current = last4.id, done = upTo4.map { it.id }.toSet() - last4.id))
            val flow = MutableStateFlow<Project>(target.blank())
            val c = TutoController(
                scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
                render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
            )
            idle()
            c.resume()
            idle(200)
            assertEquals("$style $level", 3, c.ui.value!!.chapter)
            // Chapter 4 finished the way the user would: its last step ticked (« C'est fait » or the project).
            c.markDone()
            idle(200)
            if (c.ui.value!!.chapter == 3) c.next()
            idle(200)
            val u = c.ui.value!!
            val where = "$style $level"
            assertEquals("$where: chapter 5 shown", 4, u.chapter)
            assertEquals("$where: chapter 5's first step", chapters[4].steps.first().id, u.current.id)
            assertTrue("$where: chapter 5 arrives open", u.open)
            assertFalse("$where: chapter 4's « Bravo » not carried into chapter 5", u.bravo)
            assertFalse("$where: no end card in chapter 5", u.atEnd)
        }
    }
}
