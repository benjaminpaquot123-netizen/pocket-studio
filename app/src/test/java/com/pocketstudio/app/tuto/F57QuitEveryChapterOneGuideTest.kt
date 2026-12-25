package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.tuto.TutoCourse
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
 * F57, TUTOB-37 (guard): « Quand je quitte le tuto, je ne vois pas un deuxième guide s'ouvrir. » Not reproduced again
 * (L30Tuto3QuitKeepsOneGuideTest green on the replay); this widens that guard to every course, both levels and every
 * chapter: a course quit anywhere before its end stays resumable, so the Guide's bar keeps away (AppRoot, Tour 6 T13).
 */
@RunWith(RobolectricTestRunner::class)
class F57QuitEveryChapterOneGuideTest {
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
    fun quittingAnyChapterOfAnyCourseKeepsOneGuide() {
        val misses = mutableListOf<String>()
        var tried = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style) ?: continue
            for (level in TutoLevel.values()) {
                val flow = MutableStateFlow(target.blank())
                val c = TutoController(
                    scope, "p-$style-${level.code}", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
                    render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
                )
                idle()
                c.start(style, level); idle()
                val count = c.ui.value?.chapters?.size ?: 0
                for (ch in 0 until count) {
                    if (c.ui.value == null) { c.start(style, level); idle() }
                    c.goTo(ch, 0); idle()
                    c.quit(); idle()
                    tried++
                    if (c.ui.value != null) misses += "$style/${level.code} ch${ch + 1}: panel still shown"
                    else if (!c.resumable) misses += "$style/${level.code} ch${ch + 1}: not resumable, a second guide opens"
                }
            }
        }
        assertTrue("no course was tried", tried > 0)
        assertTrue("quit then a second guide (${misses.size}):\n" + misses.joinToString("\n"), misses.isEmpty())
    }
}
