package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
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
 * L29, SONS-78 (seat t9-39): in a style with a 303 line, « Créer la piste Basse » made a « Basse » track next to the « Acid 303 »
 * already there, and nothing said why two basses. Acceptance: « Quand le tuto me fait créer la piste Basse, je n'ai pas
 * deux basses sans savoir pourquoi. » Once the track is made, the panel says what the 303 is beside it.
 */
@RunWith(RobolectricTestRunner::class)
class L29Tuto1TwoBassesTest {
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
    fun theBassTrackMadeSaysWhatThe303Is() {
        val bad = ArrayList<String>()
        var met = 0
        for (style in com.pocketstudio.model.tuto.TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style) ?: continue
            if (target.acid == null) continue
            val flow = MutableStateFlow<Project>(target.blank())
            val c = TutoController(
                scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
                render = { FloatArray(OfflineExport.SAMPLE_RATE) }, player = Player(), debounceMs = 10,
            )
            idle()
            c.start(style, level)
            idle()
            val places = c.ui.value!!.chapters.flatMapIndexed { ch, chapter -> chapter.steps.indices.map { ch to it } }
            for ((ch, i) in places) {
                c.goTo(ch, i); idle()
                val u = c.ui.value!!
                if (u.need != TutoNeed.Track("bass")) continue
                met++
                c.fulfilNeed(); idle()
                val said = c.ui.value!!.made.orEmpty()
                if ("303" !in said) bad += "$style ${level.name} ${u.current.id}: after « Créer la piste Basse », « $said »"
                break
            }
        }
        assertTrue("no « Créer la piste Basse » met in a 303 style", met > 0)
        assertTrue("${bad.size}:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
