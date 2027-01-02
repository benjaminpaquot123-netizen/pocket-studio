package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Lot TUTO-RESTES, S-g18: after « Y aller » the panel folds and the page moves; the piano roll was not placed again
 * and the notes to write stayed out of sight. Acceptance: « En arrivant dans le rouleau par le tuto, je vois les
 * notes à poser. »
 */
@RunWith(RobolectricTestRunner::class)
class TutoRestesRollRefocusTest {
    @get:Rule
    val compose = createComposeRule()

    private val scope = MainScope()

    @After
    fun end() { scope.cancel(); TutoHints.reset() }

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

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    @Test
    fun goingToTheRollArmsARefocus() {
        val target = TutoTarget.of("techno")!!
        val flow = MutableStateFlow(target.song)
        val goes = ArrayList<TutoGo>()
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
        ).also { c -> scope.launch { c.goes.collect { goes += it } }; idle() }
        c.start("techno", TutoLevel.Pro)
        idle()
        val chapters = c.ui.value!!.chapters
        val ch = chapters.indexOfFirst { ch -> ch.steps.any { it.id == "bass_do" } }
        c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == "bass_do" })
        idle()
        assertFalse(TutoHints.refocusAfterFold)
        // The panel is at the bottom of the screen, open (in landscape, beside the screen, nothing folds over the roll).
        TutoHints.panelTop = 900f
        c.doIt()
        idle(300)
        assertNotNull("« Y aller » goes to the roll", goes.lastOrNull()?.notes)
        assertTrue("« Y aller » to the roll asks it again once the panel has folded", TutoHints.refocusAfterFold)
    }

    private fun move(top: Float, ms: Long) {
        compose.runOnUiThread { TutoHints.panelTop = top; androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications() }
        compose.mainClock.advanceTimeBy(ms)
    }

    @Test
    fun theFoldSettledAsksTheRollForTheNotesOnce() {
        TutoHints.panelTop = 900f
        compose.mainClock.autoAdvance = false
        compose.setContent { TutoRefocusAfterFold() }
        compose.mainClock.advanceTimeBy(500)
        val before = TutoHints.focus
        TutoHints.refocusAfterFold = true
        // The panel folds over a few frames: the asking waits for it to settle.
        move(1200f, 100)
        move(1500f, 100)
        assertEquals("not while the panel still moves", before, TutoHints.focus)
        compose.mainClock.advanceTimeBy(600)
        assertEquals("the settled fold asks the roll once", before + 1, TutoHints.focus)
        assertFalse(TutoHints.refocusAfterFold)
        // Unarmed, a later move of the panel asks nothing.
        move(1000f, 800)
        assertEquals(before + 1, TutoHints.focus)
    }
}
