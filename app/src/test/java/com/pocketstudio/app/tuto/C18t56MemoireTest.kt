package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoStep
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
 * Lot C18T-56, what the lot N11 left: the tutorial closed and opened again still knows which share was of an empty song
 * (V1-115) and whose hits are on a pad two lines share; its crosses follow what it has just understood (V1-117).
 */
@RunWith(RobolectricTestRunner::class)
class C18t56MemoireTest {
    private class MemoryStore : TutoStore {
        private val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) { if (progress == null) saved.remove(projectId) else saved[projectId] = progress }
    }

    private object Quiet : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit) = true
        override fun stop() {}
        override fun heard() = 0L
    }

    private val scope = MainScope()
    private val store = MemoryStore()

    @After
    fun end() {
        scope.cancel()
        I18n.lang = Lang.FR
        TutoHints.reset()
    }

    private fun idle(ms: Long = 100) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            idle(50)
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    private fun steps(style: String, level: TutoLevel) = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }

    private fun course(style: String, level: TutoLevel, id: String, flow: MutableStateFlow<Project>): TutoController {
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Quiet, debounceMs = 10,
            frameMs = 20, holdMs = 100, fadeMs = 50,
        )
        idle()
        c.start(style, level)
        idle()
        val u = c.ui.value!!
        val (ch, i) = u.placeOf(u.chapters.flatMap { it.steps }.first { it.id == id })
        c.goTo(ch, i)
        idle()
        assertEquals(id, c.ui.value!!.current.id)
        return c
    }

    private val house = TutoTarget.of("afro_house")!!
    private fun cells(role: String) = StarterWizard.hits(house.line(role)!!, 32)
    private fun Project.on(pad: Int, hits: Map<Int, Hit>) = copy(drums = drums.copy(steps = 32, lanes = drums.lanes.mapIndexed { i, l -> if (i == pad) l.copy(hits = hits) else l }))

    /** One bar of the congas, and that bar played twice: the wood's very cells. */
    private val bar = cells("perc").filterKeys { it < 16 }
    private val doubled = bar + bar.mapKeys { it.key + 16 }

    private fun TutoController.to(id: String) {
        val u = ui.value!!
        val (ch, i) = u.placeOf(u.chapters.flatMap { it.steps }.first { it.id == id })
        goTo(ch, i)
        settle()
        assertEquals(id, ui.value!!.current.id)
    }

    /** Long enough for a look and what it asks for (made on another thread). */
    private fun settle() = repeat(30) { idle(50); Thread.sleep(5) }

    private fun TutoController.ticked(id: String) = id in ui.value!!.progress.done

    private fun Project.shared(at: Long) = copy(guide = guide.withStatus(TutoChecks.SHARED_CARD, GuideStatus.DONE, at, "keep"))

    /** The project closed, then opened again: another studio, the same saved entry. */
    private fun TutoController.reopened(flow: MutableStateFlow<Project>): TutoController {
        close()
        return TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Quiet, debounceMs = 10,
            frameMs = 20, holdMs = 100, fadeMs = 50,
        ).also { settle() }
    }

    /** V1-115: « Avec un morceau vide, le chapitre du partage reste à faire », the tutorial closed meanwhile or not. */
    @Test
    fun lePartageVideResteVideTutoFermePuisRouvert() {
        val flow = MutableStateFlow(house.blank())
        val c = course("afro_house", TutoLevel.Facile, "share", flow)
        flow.value = flow.value.shared(1_000)
        settle()
        assertFalse(c.ticked("share"))
        flow.value = flow.value.on(0, mapOf(0 to Hit()))
        settle()
        assertFalse(c.ticked("share"))
        val again = c.reopened(flow)
        assertFalse("one hit is not a share", again.ticked("share"))
        flow.value = flow.value.shared(2_000)
        await("the song shared for good") { again.ticked("share") }
    }

    /** Control: a song with something in it, shared, stays shared once the tutorial is opened again. */
    @Test
    fun control_unVraiPartageCompteApresReouverture() {
        val flow = MutableStateFlow(house.blank().on(0, mapOf(0 to Hit())))
        val c = course("afro_house", TutoLevel.Facile, "share", flow)
        flow.value = flow.value.shared(1_000)
        await("shared") { c.ticked("share") }
        assertTrue(c.reopened(flow).ticked("share"))
    }

    /** « Des congas laissées en plan, le tuto fermé puis rouvert : une fois doublées, elles restent des congas. » */
    @Test
    fun lesCongasRestentDesCongasTutoFermePuisRouvert() {
        val flow = MutableStateFlow(house.blank())
        val c = course("afro_house", TutoLevel.Facile, "perc_do", flow)
        flow.value = flow.value.on(10, bar)
        settle()
        c.to("hat_do")
        val again = c.reopened(flow)
        flow.value = flow.value.on(10, doubled)
        settle()
        assertFalse("the wood was never written", again.ticked("wood_do"))
        again.to("wood_do")
        assertFalse("nor once its step is shown", again.ticked("wood_do"))
        assertTrue("the wood is dotted on another pad", again.hint(32)!!.first != 10)
    }

    /**
     * V1-117: the wood erased by mistake and taken back at once (« Annuler ») while the congas are asked. The screen reads
     * the crosses as the song changes, before the tutorial has looked (the wood read as congas too many): once it has
     * looked, they are read again.
     */
    @Test
    fun lesCroixSuiventCeQueLeTutoVientDeComprendre() {
        val flow = MutableStateFlow(house.blank())
        val c = course("afro_house", TutoLevel.Facile, "wood_do", flow)
        // As the screen does when the song changes.
        fun change(p: Project) {
            flow.value = p
            TutoHints.erase = c.toErase(p)
        }
        change(flow.value.on(10, cells("perc2")))
        await("the wood") { c.ticked("wood_do") }
        c.to("perc_do")
        change(flow.value.on(10, emptyMap()))
        settle()
        change(flow.value.on(10, cells("perc2")))
        assertTrue("witness: read too soon, the wood is crossed out", !TutoHints.erase?.get(10).isNullOrEmpty())
        settle()
        assertTrue("witness: the tutorial knows better", c.toErase(flow.value)?.get(10).isNullOrEmpty())
        assertTrue("the wood is crossed out no more: ${TutoHints.erase}", TutoHints.erase?.get(10).isNullOrEmpty())
    }
}
