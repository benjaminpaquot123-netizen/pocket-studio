package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Tour 14, N11 (boom_bap Pro, « snare_late », seat lotA/c #96-#97): « Take me there » on the card « la caisse claire en
 * retard » left the grid on the pad the user was on (Hi-hat). Acceptance: « Y aller ouvre la piste nommée dans la carte. »
 */
@RunWith(RobolectricTestRunner::class)
class T14N11GoToTheNamedPadTest {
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
    fun goOpensTheSnareOfTheLateSnareStep() {
        val target = TutoTarget.of("boom_bap")!!
        val flow = MutableStateFlow(target.blank())
        val goes = ArrayList<TutoGo>()
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
        ).also { k -> scope.launch { k.goes.collect { goes += it } }; idle() }
        c.start("boom_bap", TutoLevel.Pro)
        idle()
        val chapters = c.ui.value!!.chapters
        val ch = chapters.indexOfFirst { it.steps.any { s -> s.id == "snare_late" } }
        c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == "snare_late" })
        idle(100)
        assertEquals("snare_late", c.ui.value!!.current.id)
        val n = goes.size
        c.doIt()
        idle(100)
        assertTrue("« Y aller » went", goes.size > n)
        assertEquals("the snare's pad", TutoChecks.laneOf("snare"), goes.last().pad)
    }
}
