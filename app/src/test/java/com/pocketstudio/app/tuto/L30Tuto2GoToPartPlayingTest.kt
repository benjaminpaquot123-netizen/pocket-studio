package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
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
 * Lot L30-TUTO-2, TUTOB-46 (tour 6, seat B b, de: « Zum Teil „F · Build-up“ gehen » while the song played stayed on
 * « Teil: A · Groove », the song followed; stop it and touch again): « Quand le morceau joue et que je touche Aller à
 * la partie, la partie s'ouvre. » The music stops first (the screen no longer follows the playhead), then the part.
 */
@RunWith(RobolectricTestRunner::class)
class L30Tuto2GoToPartPlayingTest {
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
    fun goingToThePartWhileTheSongPlaysStopsItFirst() {
        var checked = 0
        for (style in TutoCourse.STYLES) {
            if (checked >= 2) break
            val target = TutoTarget.of(style)!!
            val level = TutoLevel.Facile
            var p: Project = target.blank()
            var ask: Pair<String, Project>? = null
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                if (TutoChecks.need(s, p, target) is TutoNeed.Scene) { ask = s.id to p; break }
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
            val (id, at) = ask ?: continue
            val flow = MutableStateFlow(at)
            var playing = true
            val order = ArrayList<String>()
            val c = TutoController(
                scope, "p-$style", flow, edit = { f -> order += "edit:$playing"; flow.value = flow.value.f() }, store = MemoryStore(),
                render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(),
                pauseMusic = { playing = false }, debounceMs = 10,
            )
            idle()
            c.start(style, level)
            idle()
            val chapters = c.ui.value!!.chapters
            val ch = chapters.indexOfFirst { x -> x.steps.any { it.id == id } }
            c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == id }); idle(200)
            playing = true
            order.clear()
            assertTrue("$style/$id: « Aller dans la partie » offered", c.ui.value!!.need is TutoNeed.Scene)
            c.fulfilNeed(); idle(200)
            assertFalse("$style/$id: the song still plays, the screen follows it", playing)
            assertEquals("$style/$id: the music stopped before the part was chosen", listOf("edit:false"), order.take(1))
            checked++
        }
        assertTrue("checked $checked", checked >= 1)
    }
}
