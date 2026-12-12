package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Tour 11 (seat Cc, screens 106-107, « Passo 1/3 » kept): « Le compteur d'étapes avance avec la consigne. » A step
 * whose button comes first (« Créer la piste Mélodie ») then asks its notes: the words changed, the counter did not.
 */
@RunWith(RobolectricTestRunner::class)
class T11StepCountTest {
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
    fun theCounterMovesWhenTheWordsDo() {
        val target = TutoTarget.of("house")!!
        val steps = TutoCourse.of("house")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }
        val bass = steps.first { it.id == "bass_do" }
        var p: Project = target.blank()
        for (s in steps) {
            if (s === bass) break
            if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
        }
        val flow = MutableStateFlow(p)
        val c = TutoController(
            scope, "p-house", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
        )
        idle()
        c.start("house", TutoLevel.Facile)
        idle()
        val chapters = c.ui.value!!.chapters
        val ch = chapters.indexOfFirst { x -> x.steps.any { it.id == bass.id } }
        c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == bass.id }); idle(200)
        val first = c.ui.value!!
        assertEquals(bass.id, first.current.id)
        assertNotNull("the bass step asks its track first", first.need)
        val before = first.stepCount()
        c.fulfilNeed()
        // The looks are made on a worker thread: waited for until the button is gone.
        for (i in 0 until 200) { idle(50); if (c.ui.value!!.need == null) break; Thread.sleep(20) }
        val after = c.ui.value!!
        assertEquals(bass.id, after.current.id)
        assertEquals(null, after.need)
        assertNotEquals("the words went on to the notes, the counter stayed", before, after.stepCount())
    }
}
