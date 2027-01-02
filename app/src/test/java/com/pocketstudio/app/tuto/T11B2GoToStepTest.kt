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
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Tour 11, B2 (seat Bd, « ir até lá »): « Toucher une étape non faite (liste des étapes restantes, « aller là »)
 * m'emmène sur sa piste, sa partie et sa mesure (Partager se ferme). » The step was made current and the screen stayed
 * where it was (on Partager, then on the Mélodie's notes): going to a step takes the screen to its place.
 */
@RunWith(RobolectricTestRunner::class)
class T11B2GoToStepTest {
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
    fun goingToAStepLeftTakesTheScreenToItsTrack() {
        val target = TutoTarget.of("house")!!
        val steps = TutoCourse.of("house")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }
        val bass = steps.first { it.id == "bass_do" }
        // The song made past the bass step, the bass left undone (its track there, no notes): the end lists it.
        var p: Project = target.blank()
        for (s in steps) {
            if (s === bass) { p = TutoChecks.need(s, p, target)?.let { TutoChecks.fulfil(it, s, p, target)?.first } ?: p; continue }
            if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
        }
        val flow = MutableStateFlow(p)
        val goes = ArrayList<TutoGo>()
        val c = TutoController(
            scope, "p-house", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
        )
        scope.launch { c.goes.collect { goes += it } }
        idle()
        c.start("house", TutoLevel.Facile)
        idle()
        val chapters = c.ui.value!!.chapters
        val ch = chapters.indexOfFirst { x -> x.steps.any { it.id == bass.id } }
        val n = goes.size
        c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == bass.id }); idle(200)
        assertEquals(bass.id, c.ui.value!!.current.id)
        val go = goes.drop(n).lastOrNull()
        assertNotNull("« aller là »: the screen stayed where it was", go)
        assertEquals("« aller là »: not the bass's notes", TutoChecks.trackFor(flow.value, "bass"), go!!.notes)
    }
}
