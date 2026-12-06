package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Lot L01, TUTOA-26 (t9-08 #34, t9-14 #55: « Je le fais » on « ajoute quelques coups de congas … dans le Drop 2 » opened
 * the rim's row; t9-13 #64: the hat's on « la caisse claire en retard »). Acceptance: « Quand je touche « Je le fais »,
 * la grille du pad et de la mesure nommés dans la carte s'ouvre, titre visible. » Every drum step naming a pad (its
 * target), at each level: « Je le fais » opens one of that sound's pads, on the bar the card names (« mesure 1 »).
 */
@RunWith(RobolectricTestRunner::class)
class L01DoItOpensTheNamedPadTest {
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

    private val barNamed = Regex("""mesure (\d)\b""")

    @Test
    fun doItOpensTheNamedPadAndBar() {
        val bad = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val course = TutoCourse.of(style)!!
            val wanted = course.chaptersFor(level).flatMap { it.steps }
                .filter { (it.check.startsWith("changed:drums:") || it.check.startsWith("offset:")) && it.target.isNotBlank() }
            if (wanted.isEmpty()) continue
            val target = TutoTarget.of(style)!!
            val flow = MutableStateFlow(target.blank())
            val goes = ArrayList<TutoGo>()
            val c = TutoController(
                scope, "p-$style-${level.code}", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
                render = { FloatArray(OfflineExport.SAMPLE_RATE / 10) { 0.1f } }, player = Player(), debounceMs = 10,
            )
            val job = scope.launch { c.goes.collect { goes += it } }
            idle()
            c.start(style, level)
            idle()
            val chapters = c.ui.value!!.chapters
            for (s in wanted) {
                val ch = chapters.indexOfFirst { it.steps.any { x -> x.id == s.id } }
                c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == s.id })
                idle(60)
                val n = goes.size
                c.doIt()
                idle(60)
                val go = goes.drop(n).lastOrNull()
                val role = if (s.check.startsWith("offset:")) s.check.removePrefix("offset:").substringBefore(':') else s.target.substringBefore(',').trim()
                val pads = TutoChecks.lanesOf(role, target)
                val text = s.textFor(level)
                val bar = barNamed.find(text)?.groupValues?.get(1)?.toInt()?.minus(1)
                when {
                    go == null -> bad += "$style/${level.code}/${s.id}: nothing opened"
                    go.pad !in pads -> bad += "$style/${level.code}/${s.id}: pad ${go.pad}, the card names $role ($pads)"
                    bar != null && go.bar != bar -> bad += "$style/${level.code}/${s.id}: bar ${go.bar}, the card names ${bar + 1}"
                }
            }
            job.cancel()
            c.quit()
        }
        assertTrue("${bad.size} « Je le fais » on drum steps:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
