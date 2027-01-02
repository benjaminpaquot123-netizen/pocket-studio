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

/**
 * L29-TUTO-2, TUTOA-60 (tour 6, Bb-4 #191: step 3/3 already done, « C'est fait » on 2/3 went straight to « Bravo,
 * chapitre fini ! », step 3 seen only by going back). Acceptance: « Quand une étape est déjà faite, je la vois cochée
 * avant le « Bravo » du chapitre. » The chapter's « Bravo » is shown on its last step, said done.
 */
@RunWith(RobolectricTestRunner::class)
class L29Tuto2LastStepSeenTest {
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
    fun theLastStepDoneBeforeIsShownTickedWithTheChaptersBravo() {
        val style = "techno"
        val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile)
        // A chapter (not the last) of three steps or more whose last one only the user ticks (it stays done once ticked).
        val ch = chapters.dropLast(1).indexOfFirst { c -> c.steps.size >= 2 && c.steps.last().manual }
        assertTrue("a chapter ending on a step ticked by hand", ch >= 0)
        val steps = chapters[ch].steps
        val store = MemoryStore()
        val before = chapters.take(ch).flatMap { it.steps }.map { it.id }.toSet()
        // Every step of the chapter but the one before the last done; the last one done before.
        val done = before + steps.dropLast(2).map { it.id } + steps.last().id
        store.saved["p1"] = TutoProgress(style, TutoLevel.Facile, done = done, current = steps[steps.size - 2].id)
        val flow = MutableStateFlow<Project>(TutoTarget.of(style)!!.blank())
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
            render = { FloatArray(OfflineExport.SAMPLE_RATE) }, player = Player(), debounceMs = 10,
        )
        idle()
        assertEquals(steps[steps.size - 2].id, c.ui.value!!.current.id)
        c.markDone(); idle(200)
        val u = c.ui.value!!
        assertEquals("the chapter's « Bravo » on its last step, seen done", steps.last().id, u.current.id)
        assertTrue("the last step said done", u.current.id in u.progress.done && u.already)
        assertTrue("« Bravo » for the chapter", u.bravo)
        c.next(); idle()
        assertEquals("then the next chapter", ch + 1, c.ui.value!!.chapter)
    }
}
