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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * REMIX-FABLE-V376, D1 (BenStudio Test v37.5: after « Quitter », the kick's tutorial came back on its own). The studio
 * makes a new [TutoController] each time it comes back on screen, and the one before kept listening to the project in the
 * view model's scope: the tutorial quit in the new one, the old one saw the next edit, ticked its step and saved the
 * course as open again; the next studio then showed it. Acceptance: « une fois quitté, aucun panneau de tuto ne
 * réapparaît ».
 */
@RunWith(RobolectricTestRunner::class)
class TutoQuitStaysQuitTest {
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

    private fun idle(ms: Long = 200) {
        // The looks at the project run on a worker: let them come back to the main thread.
        repeat(5) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms / 5)); Thread.sleep(20) }
        shadowOf(Looper.getMainLooper()).idle()
    }

    private val target = TutoTarget.of("techno")!!
    private val flow = MutableStateFlow(target.blank())
    private val store = MemoryStore().apply { saved["p"] = TutoProgress("techno", TutoLevel.Facile, active = true) }

    private fun controller() = TutoController(
        scope, "p", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
        render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
    )

    @Test
    fun anEarlierStudiosTutorialDoesNotOpenTheCourseAgainAfterQuit() {
        val before = controller(); idle()
        // The studio left the screen and came back: a second controller on the same project, the first one never told.
        val now = controller(); idle()
        now.quit(); idle()
        assertEquals("« Quitter le tuto » is not kept", false, store.saved["p"]!!.active)
        // The whole song of the course arrives (a kick put down, a song loaded): every step is fulfilled.
        flow.value = target.song; idle(600)
        assertEquals("after « Quitter », an edit opened the course again in the store (the earlier studio's tutorial ticked a step)", false, store.saved["p"]!!.active)
        assertNull("after « Quitter », the next studio shows the tutorial panel again", controller().also { idle() }.ui.value)
        assertNull("the earlier studio's tutorial is still shown after « Quitter »", before.ui.value)
    }

    @Test
    fun aClosedTutorialNoLongerListensToTheProject() {
        val before = controller(); idle()
        before.close()
        store.saved["p"] = TutoProgress("techno", TutoLevel.Facile, active = true)
        val at = store.saved["p"]
        flow.value = target.song; idle(600)
        assertEquals("a tutorial closed with its studio still ticks steps", at, store.saved["p"])
    }
}
