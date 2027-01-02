package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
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
 * Lot L30-TUTO-2, TUTOB-53 (tour 9, seat t9-02, acid house Facile, « make_intro »): « Montre-moi » folded the card,
 * the finger went for « Arrêter » at the end of the line; the demonstration ended under it, the card unfolded and the
 * touch landed on « Suivant »: « Cette étape n'est pas encore faite… touche encore « Suivant » ». The rule: a touch on
 * « Suivant » right as the demonstration hands over stops it and does not go on (nor count as a first « Suivant »).
 */
@RunWith(RobolectricTestRunner::class)
class L30Tuto2DemoEndTest {
    private class MemoryStore : TutoStore {
        val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) {
            if (progress == null) saved.remove(projectId) else saved[projectId] = progress
        }
    }

    private object Quiet : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean = true
        override fun stop() {}
        override fun heard(): Long = 0L
    }

    private val scope = MainScope()

    @After
    fun end() = scope.cancel()

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 10_000
        while (!ok()) {
            idle(10)
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    private fun upTo(style: String, level: TutoLevel, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { ch -> ch.steps }) {
            if (s.id == id) break
            if (s.listening) continue
            var tries = 0
            while (!TutoChecks.done(s, p, target, null) && tries++ < 8) {
                val q = TutoChecks.need(s, p, target, null)?.let { n -> TutoChecks.fulfil(n, s, p, target)?.first } ?: TutoChecks.show(s, p, target) ?: break
                if (q == p) break
                p = q
            }
        }
        return p
    }

    @Test
    fun nextTouchedAsTheDemoHandsOverDoesNotGoOn() {
        val flow = MutableStateFlow(upTo("acid_house", TutoLevel.Facile, "make_intro"))
        var before: Project? = null
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Quiet, debounceMs = 10,
            demoShow = { frame -> if (frame != null) { if (before == null) before = flow.value; flow.value = frame } else { before?.let { flow.value = it }; before = null } },
            frameMs = 20, holdMs = 100, fadeMs = 50,
        )
        idle()
        c.start("acid_house", TutoLevel.Facile)
        val ch = c.ui.value!!.chapters.indexOfFirst { it.steps.any { s -> s.id == "make_intro" } }
        c.goTo(ch, c.ui.value!!.chapters[ch].steps.indexOfFirst { it.id == "make_intro" })
        idle(100)
        assertEquals("make_intro", c.ui.value!!.current.id)
        assertTrue(c.showMe())
        assertFalse("folded while it shows", c.ui.value!!.open)
        await("the demonstration over") { c.ui.value!!.demo == null }
        // The touch meant for « Arrêter », landing on « Suivant » as the card unfolds.
        c.next()
        idle(50)
        assertEquals("still on the step", "make_intro", c.ui.value!!.current.id)
        val said = c.ui.value!!.made.orEmpty()
        assertFalse("no « touche encore Suivant » for a touch meant to stop the demonstration: $said", said.contains("Suivant"))
        // Later, « Suivant » works as ever: first what the song will miss, then on.
        idle(3_000)
        c.next()
        idle(50)
        assertTrue("then « Suivant » says what is left: ${c.ui.value!!.made}", c.ui.value!!.made.orEmpty().contains("Suivant"))
    }

    /**
     * TUTOB-56 (tour 6, seat D b, techno Facile « drums_hear », ko): « Écouter ton résultat » heard, stopped, and nothing
     * said the step waits for the example too: « Suivant » guessed. The rule: my result heard, the step says what is
     * left (the example); both heard, it is ticked.
     */
    @Test
    fun myResultHeardSaysTheExampleIsLeftThenTicks() {
        val flow = MutableStateFlow(upTo("techno", TutoLevel.Facile, "drums_hear"))
        val c = TutoController(
            scope, "p3", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Quiet, debounceMs = 10,
        )
        idle()
        c.start("techno", TutoLevel.Facile)
        val ch = c.ui.value!!.chapters.indexOfFirst { it.steps.any { s -> s.id == "drums_hear" } }
        c.goTo(ch, c.ui.value!!.chapters[ch].steps.indexOfFirst { it.id == "drums_hear" })
        idle(100)
        assertEquals("drums_hear", c.ui.value!!.current.id)
        assertTrue("my drums to hear", c.mineToHear())
        c.heardMine()
        idle(50)
        val u = c.ui.value!!
        assertFalse("not ticked on mine alone", "drums_hear" in u.progress.done)
        assertTrue("it says the example is left: ${u.made}", u.made.orEmpty().contains("exemple"))
    }
}
