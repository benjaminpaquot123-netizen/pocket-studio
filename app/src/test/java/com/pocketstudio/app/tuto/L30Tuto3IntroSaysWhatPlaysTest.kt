package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * L30-TUTO-3, TUTOB-33 rest B (tour 9 seat t9-30 #20, hi): « पार्ट “इंट्रो” बन गया (“मुखड़ा” की कॉपी): Grime · बड़ा ढोल 1, …
 * मेलोडी के बिना। » read as a list with no telling whether those play or were taken out. Acceptance: the message at the
 * end of the Intro names the instruments that really play in it, not only the ones left out.
 */
@RunWith(RobolectricTestRunner::class)
class L30Tuto3IntroSaysWhatPlaysTest {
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
    fun theIntroMessageNamesWhatPlaysInIt() {
        val style = "techno"
        val target = TutoTarget.of(style)!!
        val all = TutoCourse.of(style)!!.chapters.flatMap { it.steps }
        // Every step before the Intro done: a full Groove the Intro is a lighter copy of.
        var p = target.blank()
        for (s in all.takeWhile { it.id != "make_intro" }) if (!TutoChecks.done(s, p, target)) TutoChecks.show(s, p, target)?.let { p = it }
        val flow = MutableStateFlow(p)
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
        )
        idle()
        c.start(style, TutoLevel.Facile)
        idle()
        val chapters = c.ui.value!!.chapters
        val ch = chapters.indexOfFirst { x -> x.steps.any { it.id == "make_intro" } }
        c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == "make_intro" }); idle()
        assertEquals(TutoNeed.Part("Intro"), c.ui.value!!.need)
        c.fulfilNeed(); idle(100)
        val made = c.ui.value!!.made.orEmpty()
        assertTrue("« $made » does not say what the Intro leaves out", "sans " in made)
        assertTrue("« $made » does not say what plays in the Intro", "Dedans : " in made)
        assertTrue("« $made » does not name the Intro's kick", Regex("""Dedans : [^.]*Kick""").containsMatchIn(made))
        val held = TutoChecks.bricks(TutoChecks.partContent(flow.value, "Intro")!!)
        assertTrue("« $made » names a clap the Intro does not hold: $held", !Regex("""Dedans : [^.]*Clap""").containsMatchIn(made) || "pad:4" in held)
    }
}
