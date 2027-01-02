package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * L30-TUTO-3, TUTOB-37 (tour 4 and tour 6 seat D a #99, ja: « Quitter le tuto » from the chapter list in chapter 7, then a
 * second guide « 2つ目のパートを作ろう 42 % » showed up). Acceptance: « Quand je quitte le tuto, je ne vois pas un deuxième
 * guide s'ouvrir ». The Guide's bar keeps away while [TutoController.resumable] holds (AppRoot, Tour 6 T13): a course quit
 * half-way through must stay resumable, whatever chapter it was quit in.
 */
@RunWith(RobolectricTestRunner::class)
class L30Tuto3QuitKeepsOneGuideTest {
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
    fun quittingHalfWayKeepsTheGuideAway() {
        for (style in listOf("techno", "house")) {
            val target = TutoTarget.of(style) ?: continue
            val flow = MutableStateFlow(target.blank())
            val c = TutoController(
                scope, "p-$style", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
                render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
            )
            idle()
            c.start(style, TutoLevel.Facile)
            idle()
            val chapters = c.ui.value!!.chapters
            // Chapter 7 (or the last one but one), as in the seat's run.
            val ch = minOf(6, chapters.size - 2)
            c.goTo(ch, 0); idle()
            c.quit(); idle()
            assertNull("$style: the tuto panel is still shown after « Quitter le tuto »", c.ui.value)
            assertTrue("$style: quit in chapter ${ch + 1}, the tuto is not resumable, so the Guide opens as a second guide", c.resumable)
        }
    }
}
