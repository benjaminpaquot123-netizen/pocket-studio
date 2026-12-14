package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.instrumentTracks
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
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Lot L01, TUTOA-29 (t9-14 #73, chapter 12, « Ik doe het »): the Mix moved a little and nothing changed, the user never
 * told which fader to drag. Acceptance: « Quand je touche « Je le fais » à l'étape du Mix, les deux pistes baissent ou on
 * me montre où toucher. » (F033 keeps the gesture to the user: it is shown, named, on the folded line.)
 */
@RunWith(RobolectricTestRunner::class)
class L01MixDoItShowsWhereTest {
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
    fun doItOnTheVolumesStepNamesTheFaderToDrag() {
        val target = TutoTarget.of("techno")!!
        val flow = MutableStateFlow<Project>(target.song)
        val goes = ArrayList<TutoGo>()
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
        )
        scope.launch { c.goes.collect { goes += it } }
        idle()
        c.start("techno", TutoLevel.Pro)
        idle()
        val chapters = c.ui.value!!.chapters
        val ch = chapters.indexOfFirst { chapter -> chapter.steps.any { it.id == "levels" } }
        c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == "levels" })
        idle()
        assertEquals("levels", c.ui.value!!.current.id)
        val before = flow.value
        c.doIt()
        idle(300)
        val go = goes.lastOrNull()
        assertNotNull("« Je le fais » goes to a strip", go?.strip)
        assertEquals("the gesture stays the user's (F033)", before, flow.value)
        val said = TutoController.shownMade(c.ui.value!!)
        assertNotNull("« Je le fais » says which fader to drag", said)
        val name = before.instrumentTracks.first { com.pocketstudio.model.InstrumentTrack.mixerChannel(it.id) == go!!.strip }.name
        assertTrue("it names the strip « $name »: $said", said!!.contains(com.pocketstudio.model.DefaultNames.shown(name)))
    }
}
