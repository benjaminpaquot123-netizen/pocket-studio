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
 * L29-TUTO-1, TUTOA-34 (tour 9, seats t9-12, t9-23, t9-33): « Exemple passé sans l'écouter. », said of the step skipped,
 * stayed on the next step while its own example was listened to the end. Acceptance: « Quand j'ai écouté l'exemple
 * jusqu'au bout, l'appli ne me dit jamais que je l'ai sauté. »
 */
@RunWith(RobolectricTestRunner::class)
class L29Tuto1SkipLineTest {
    private class MemoryStore : TutoStore {
        val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) {
            if (progress == null) saved.remove(projectId) else saved[projectId] = progress
        }
    }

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
    fun theNextExampleHeardWholeDoesNotSayItWasSkipped() {
        val skipped = tr("Exemple passé sans l'écouter.")
        val bad = ArrayList<String>()
        var met = 0
        for (style in listOf("techno", "jump_up", "house")) for (level in TutoLevel.entries) {
            val flow = MutableStateFlow<Project>(TutoTarget.of(style)!!.blank())
            val player = Player()
            val c = TutoController(
                scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
                render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = player, debounceMs = 10,
            )
            idle()
            c.start(style, level)
            idle()
            val flat = c.ui.value!!.chapters.flatMap { it.steps }
            val k = (0 until flat.lastIndex).firstOrNull { flat[it].listening && flat[it + 1].listen.isNotEmpty() } ?: continue
            val (ch, i) = c.ui.value!!.placeOf(flat[k])
            c.goTo(ch, i); idle()
            c.next(); idle()
            val u = c.ui.value!!
            // The skip is said right after it (tour 7, D7): kept.
            if (u.made != skipped) { bad += "$style ${level.name} ${flat[k].id}: skip not said (« ${u.made} »)"; continue }
            if (u.current.id != flat[k + 1].id) continue
            met++
            c.listen()
            await("$style ${level.name}: the example plays") { player.plays > 0 && c.ui.value!!.playing }
            player.heardFrames = OfflineExport.SAMPLE_RATE * 2L
            // Its poll sees it heard (a listening step is ticked then; another one plays on).
            repeat(20) { idle(100); Thread.sleep(5) }
            val said = c.ui.value!!.made
            if (said == skipped) bad += "$style ${level.name} ${flat[k + 1].id}: example heard to its end, still « $said »"
        }
        assertTrue("no step met", met > 0)
        assertTrue("${bad.size}:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
