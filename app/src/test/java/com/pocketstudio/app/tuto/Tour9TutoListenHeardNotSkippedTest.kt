package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Tour 9, T1: « Suivant » touched while the example plays (or after part of it was heard) said « Exemple passé sans
 * l'écouter. », though the user was listening to it. Acceptance: « j'écoute l'exemple, je touche Suivant : on ne me
 * dit pas que je l'ai passé sans l'écouter » ; skipped unheard, it is still said (tour 7, D7).
 */
@RunWith(RobolectricTestRunner::class)
class Tour9TutoListenHeardNotSkippedTest {
    private class MemoryStore : TutoStore {
        val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) {
            if (progress == null) saved.remove(projectId) else saved[projectId] = progress
        }
    }

    /** Plays until stopped; [heardFrames] what went out so far (back to 0 once stopped, as a real player may). */
    private class Player : GuideListenPlayer {
        var heardFrames = 0L
        var plays = 0
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean { plays++; return true }
        override fun stop() { heardFrames = 0L }
        override fun heard(): Long = heardFrames
    }

    private val scope = MainScope()

    @After
    fun end() = scope.cancel()

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            idle(50)
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    @Test
    fun suivantWhileTheExamplePlaysDoesNotSayItWasSkipped() {
        val skipped = tr("Exemple passé sans l'écouter.")
        val bad = ArrayList<String>()
        for (style in listOf("techno", "jump_up")) for (level in TutoLevel.entries) {
            for (case in listOf("playing", "heard", "unheard")) {
                val flow = MutableStateFlow<Project>(TutoTarget.of(style)!!.blank())
                val player = Player()
                val c = TutoController(
                    scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
                    render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = player, debounceMs = 10,
                )
                idle()
                c.start(style, level)
                idle()
                val s = c.ui.value!!.chapters.flatMap { it.steps }.first { it.listening }
                val (ch, i) = c.ui.value!!.placeOf(s)
                c.goTo(ch, i); idle()
                if (case != "unheard") {
                    c.listen()
                    await("$style ${level.name}: the example plays") { player.plays > 0 && c.ui.value!!.playing }
                    // A little went out, not enough to tick the example.
                    player.heardFrames = 1_000L
                    if (case == "heard") { c.listen(); idle() }
                }
                c.next(); idle()
                val said = c.ui.value!!.made
                val ok = if (case == "unheard") said == skipped else said != skipped
                if (!ok) bad += "$style ${level.name} ${s.id} ($case): « $said »"
            }
        }
        assertTrue("${bad.size}:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
