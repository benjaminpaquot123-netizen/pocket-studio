package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Lot L01, SONS-05: the 303 line written, its accents not the ones asked: nothing ticked, not a word (and « Suivant »
 * said « Sans 303… » over a line that plays). Acceptance: « Quand j'écris la ligne de 303 demandée par le tuto, l'étape
 * se coche, ou un message me dit ce qui ne va pas. »
 */
@RunWith(RobolectricTestRunner::class)
class L01AcidLineSaysWhatIsWrongTest {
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
    fun aWrongAcidLineSaysWhatToFix() {
        val target = TutoTarget.of("acid_house")!!
        val flow = MutableStateFlow<Project>(target.blank())
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
        )
        idle()
        c.start("acid_house", TutoLevel.Pro)
        idle()
        val chapters = c.ui.value!!.chapters
        val ch = chapters.indexOfFirst { chapter -> chapter.steps.any { it.id == "acid_do" } }
        val step = chapters[ch].steps.first { it.id == "acid_do" }
        c.goTo(ch, chapters[ch].steps.indexOf(step))
        idle(300)
        assertEquals("acid_do", c.ui.value!!.current.id)
        // The line asked, written, then every accent turned the other way.
        val right = TutoChecks.show(step, flow.value, target)!!
        assertTrue("the line shown ticks the step", TutoChecks.done(step, right, target))
        val wrong = right.copy(acid = right.acid.copy(steps = right.acid.steps.map { if (it.gate) it.copy(accent = !it.accent) else it }))
        assertFalse(TutoChecks.done(step, wrong, target))
        flow.value = wrong
        val end = System.currentTimeMillis() + 10_000
        while (c.ui.value?.made == null && System.currentTimeMillis() < end) { idle(100); Thread.sleep(20) }
        val said = TutoController.shownMade(c.ui.value!!)
        assertNotNull("a line written but not the one asked: a word says what to fix", said)
        assertTrue("it names the accents to fix: $said", said!!.contains("accent", ignoreCase = true))
        // « Suivant » over that line does not say « Sans 303 ».
        c.next()
        idle(300)
        val next = TutoController.shownMade(c.ui.value!!).orEmpty()
        assertFalse("« Suivant » over a written line: $next", next.contains("Sans 303"))
    }
}
