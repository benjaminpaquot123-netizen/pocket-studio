package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
import com.pocketstudio.model.tuto.TutoPlay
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * REP-TUTO-4: « Je le fais » on another part's gesture says which part (DIALOG-61), chapter 5's screen is its own in
 * Chinese (T12-64), no dotted cell before « Passer à 2 mesures » (TUTOB-48), the tempo is back after « Montre-moi » (DIALOG-91).
 */
@RunWith(RobolectricTestRunner::class)
class RepTuto4TutoTest {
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
    fun end() {
        scope.cancel()
        I18n.lang = Lang.FR
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            idle(50)
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    private fun controller(
        flow: MutableStateFlow<Project>, goes: MutableList<TutoGo> = ArrayList(), store: TutoStore = MemoryStore(), demoShow: (Project?) -> Unit = {},
    ) = TutoController(
        scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
        render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10, demoShow = demoShow,
    ).also { c -> scope.launch { c.goes.collect { goes += it } }; idle() }

    /** The whole example song with no send and no curve: what a user has before the effects chapter. */
    private fun bare(target: TutoTarget): Project {
        val s = target.song
        return s.copy(automation = emptyList(), mixer = s.mixer.copy(channels = s.mixer.channels.map { ch -> ch.copy(sends = ch.sends.map { 0f }) }))
    }

    private fun stepOf(c: TutoController, id: String) {
        val chapters = c.ui.value!!.chapters
        val ch = chapters.indexOfFirst { ch -> ch.steps.any { it.id == id } }
        c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == id })
        idle()
        assertEquals(id, c.ui.value!!.current.id)
    }

    private fun sceneOf(p: Project, label: String) = p.allScenes.indexOfFirst { it.label.equals(label, ignoreCase = true) }

    /** DIALOG-61: « Fais-le pour moi » sur un geste d'une autre partie dit où il agit, sans changer la partie choisie. */
    @Test
    fun doItSaysThePartItWorksInAndLeavesTheOneShown() {
        val target = TutoTarget.of("techno")!!
        val p = bare(target)
        val drop = sceneOf(p, "Drop")
        val other = p.allScenes.indices.first { i -> !p.allScenes[i].label.startsWith("Drop", ignoreCase = true) }
        val flow = MutableStateFlow(p.switchScene(other))
        val c = controller(flow)
        c.start("techno", TutoLevel.Pro)
        idle()
        stepOf(c, "filter")
        val before = flow.value
        assertFalse("the step is of another part", TutoPlay.inItsPart(c.ui.value!!.current, before))
        c.doIt()
        idle(300)
        assertEquals("the part shown changed on the sly", before, flow.value)
        assertTrue("nothing names the Drop: « ${c.ui.value!!.made} »", "Drop" in c.ui.value!!.made.orEmpty())
        // The Drop shown: nothing more to say.
        flow.value = flow.value.switchScene(drop)
        await("the line is still there with the Drop shown") { "Drop" !in c.ui.value!!.made.orEmpty() }
        stepOf(c, "reverb")
        stepOf(c, "filter")
        c.doIt()
        idle(300)
        assertFalse("the Drop is shown: « ${c.ui.value!!.made} »", "Drop" in c.ui.value!!.made.orEmpty())
    }

    /** T12-64: au chapitre 5 (zh-CN), l'écran derrière le panneau est celui dont la consigne parle. */
    @Test
    fun chapterFiveBringsItsOwnScreenInChinese() {
        I18n.lang = Lang.ZH_CN
        var seen = 0
        for (style in listOf("techno", "detroit", "house")) for (level in listOf(TutoLevel.Facile, TutoLevel.Pro)) {
            val target = TutoTarget.of(style)!!
            val chapters = TutoCourse.of(style)!!.chaptersFor(level)
            if (chapters.size < 5) continue
            val last4 = chapters[3].steps.last()
            val store = MemoryStore()
            store.save("p1", TutoProgress(style, level, current = last4.id, done = chapters.take(4).flatMap { it.steps }.map { it.id }.toSet() - last4.id))
            val c = controller(MutableStateFlow(target.blank()), store = store)
            c.resume()
            idle(200)
            c.markDone()
            idle(200)
            // « Suivant » as a user does: the blank song does not hold the step ticked, so the first touch may say what is missed.
            repeat(2) { if (c.ui.value!!.chapter == 3) { c.next(); idle(200) } }
            idle(200)
            val step = c.ui.value!!.current
            assertEquals("$style $level", chapters[4].steps.first().id, step.id)
            val go = c.place()
            if (step.spot.isEmpty()) { assertNull(go); continue }
            assertNotNull("$style $level ${step.id}: no screen brought", go)
            val own = go!!.open?.let { it.spot == step.spot && it.target == step.target } ?: (go.notes ?: go.settings ?: go.effects ?: go.strip) != null || go.keySheet
            assertTrue("$style $level ${step.id} (${step.spot}): $go", own)
            seen++
        }
        assertTrue("no chapter 5 with a screen", seen > 0)
    }

    /** TUTOB-48: quand l'étape dit de passer à 2 mesures, la grille d'une mesure ne demande pas d'abord des cases. */
    @Test
    fun noDottedCellBeforeTheTwoBars() {
        var seen = 0
        for (style in listOf("techno", "house", "dnb", "boom_bap", "jungle", "trap")) {
            val target = TutoTarget.of(style) ?: continue
            for (level in listOf(TutoLevel.Facile, TutoLevel.Pro)) {
                val blank = target.blank()
                val flow = MutableStateFlow(blank.copy(drums = blank.drums.copy(steps = blank.stepsPerBar)).sanitized())
                val c = controller(flow)
                c.start(style, level)
                idle()
                for (step in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.filter { it.check.startsWith("lane:") }) {
                    stepOf(c, step.id)
                    if (c.ui.value!!.need !is TutoNeed.Bars) continue
                    assertNull("$style $level ${step.id}: cells asked before the 2 bars", c.hint(flow.value.drums.steps))
                    val was = flow.value
                    c.fulfilNeed()
                    idle(300)
                    assertTrue("$style ${step.id}: still one bar", flow.value.drums.steps > blank.stepsPerBar)
                    assertNotNull("$style $level ${step.id}: no cell once the 2 bars are there (need ${c.ui.value!!.need}, ${c.ui.value!!.current.id})", c.hint(flow.value.drums.steps))
                    seen++
                    flow.value = was
                    idle(300)
                    break
                }
                c.quit()
                idle()
            }
        }
        assertTrue("no step asks for 2 bars", seen > 0)
    }

    /** DIALOG-91: quand la démo du tempo finit, le tempo revient à 120 pour que je le fasse moi-même. */
    @Test
    fun theTempoIsBackAfterItsDemonstration() {
        val style = "acid_techno"
        val target = TutoTarget.of(style)!!
        val level = listOf(TutoLevel.Facile, TutoLevel.Pro).first { l -> TutoCourse.of(style)!!.chaptersFor(l).any { ch -> ch.steps.any { it.check == "tempo" } } }
        val step = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.first { it.check == "tempo" }
        val flow = MutableStateFlow(target.blank().copy(tempoBpm = 120.0))
        val shown = ArrayList<Project?>()
        val c = controller(flow, demoShow = { shown += it })
        c.start(style, level)
        idle()
        stepOf(c, step.id)
        assertTrue("« Montre-moi » offered", c.showMe())
        await("the demonstration ends") { shown.isNotEmpty() && c.ui.value!!.demo == null }
        assertTrue("no other tempo was shown", shown.filterNotNull().any { it.tempoBpm != 120.0 })
        assertNull("the demonstration's project stays on the screen", shown.last())
        assertEquals(120.0, flow.value.tempoBpm, 0.0)
        assertFalse("ticked by the demonstration", step.id in c.ui.value!!.progress.done)
    }
}
