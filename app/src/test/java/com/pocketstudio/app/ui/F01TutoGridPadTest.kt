package com.pocketstudio.app.ui

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.tuto.TutoController
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.app.tuto.TutoStore
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.tuto.TutoChecks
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

/** F01, GRILLE-PAD: when a drum step's card names a pad, the grid turns to that pad (where its dotted cells are). */
@RunWith(RobolectricTestRunner::class)
class F01TutoGridPadTest {
    private class MemoryStore : TutoStore {
        override fun load(projectId: String): TutoProgress? = null
        override fun save(projectId: String, progress: TutoProgress?) {}
    }

    private class Player : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean = true
        override fun stop() {}
        override fun heard(): Long = 0L
    }

    private val scope = MainScope()

    @After
    fun end() {
        scope.cancel()
        TutoHints.reset()
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    @Test(timeout = 60_000)
    fun gridTurnsToThePadTheStepNames() {
        val wrong = ArrayList<String>()
        var seen = 0
        for (style in StarterWizard.STYLES.map { it.id }) {
            val target = TutoTarget.of(style) ?: continue
            val flow = MutableStateFlow<Project>(target.song)
            val c = TutoController(
                scope, "p-$style", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
                render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Player(), debounceMs = 10,
            )
            idle()
            c.start(style, TutoLevel.Pro)
            idle()
            val chapters = c.ui.value?.chapters ?: continue
            for ((ci, ch) in chapters.withIndex()) for ((si, s) in ch.steps.withIndex()) {
                if (s.check != "fill" && !s.check.startsWith("lane:")) continue
                c.goTo(ci, si)
                idle()
                val u = c.ui.value ?: continue
                if (u.current.id != s.id) continue
                // The pad the card names: the dotted cells' pad, else the roll's own role.
                val named = c.hint(flow.value.drums.steps)?.first ?: if (s.check == "fill") TutoChecks.laneOf(TutoChecks.fillRole(s)) else continue
                seen++
                val shown = tutoGridPad(c.place(), u.pad)
                if (shown != named) wrong += "$style/${s.id} (${s.check}, ${s.target}): grid $shown, card $named"
            }
        }
        assertTrue("no drum step checked", seen > 5)
        assertTrue("grid on another pad than the card's: $wrong", wrong.isEmpty())
    }
}
