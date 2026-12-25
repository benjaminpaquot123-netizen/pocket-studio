package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.export.ShareSent
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.rhythm.RhythmViewModel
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

/** Lot C18T-N11: the tutorial remembers whose hits are on a pad two lines share, and which share was of an empty song. */
@RunWith(RobolectricTestRunner::class)
class C18tN11PadsPartagesTest {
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

    /** The song with every step before [id] made. */
    private fun upTo(style: String, level: TutoLevel, id: String): Project {
        val t = TutoTarget.of(style)!!
        return steps(style, level).takeWhile { it.id != id }.fold(t.blank()) { p, s -> if (TutoChecks.done(s, p, t)) p else TutoChecks.show(s, p, t) ?: p }
    }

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

    /** « Des congas laissées en plan puis doublées ne cochent pas l'étape du bois. » */
    @Test
    fun lesCongasPasseesPuisDoubleesNeSontPasLeBois() {
        assertEquals("witness: the wood's cells", cells("perc2").keys, doubled.keys)
        val flow = MutableStateFlow(house.blank())
        val c = course("afro_house", TutoLevel.Facile, "perc_do", flow)
        flow.value = flow.value.on(10, bar)
        settle()
        assertFalse(c.ticked("perc_do"))
        c.to("hat_do")
        flow.value = flow.value.on(10, doubled)
        settle()
        assertFalse("the wood was never written", c.ticked("wood_do"))
        c.to("wood_do")
        assertFalse("nor once its step is shown", c.ticked("wood_do"))
        val (pad, dots) = c.hint(32)!!
        assertTrue("the wood is dotted on another pad", pad != 10)
        flow.value = flow.value.on(pad, cells("perc2").filterKeys { it in dots })
        await("the wood by its dots") { c.ticked("wood_do") }
        assertEquals("the congas are left alone", doubled.keys, flow.value.drums.lanes[10].hits.keys)
    }

    /** « Je passe en Pro en chemin : les congas laissées en plan restent des congas. » */
    @Test
    fun changerDeNiveauGardeLesCongasALeurPlace() {
        val flow = MutableStateFlow(house.blank())
        val c = course("afro_house", TutoLevel.Facile, "perc_do", flow)
        flow.value = flow.value.on(10, bar)
        settle()
        c.to("hat_do")
        c.setLevel(TutoLevel.Pro)
        settle()
        flow.value = flow.value.on(10, doubled)
        settle()
        val wood = c.ui.value!!.chapters.flatMap { it.steps }.first { it.check == "lane:perc2" }.id
        c.to(wood)
        assertFalse("the wood was never written", c.ticked(wood))
        assertTrue("the wood is dotted on another pad", c.hint(32)!!.first != 10)
    }

    /** « Le bois effacé, les congas écrites à sa place puis doublées : les pointillés restent sur leur pad. » */
    @Test
    fun leBoisEffaceLaisseSonPadAuxCongas() {
        val flow = MutableStateFlow(house.blank())
        val c = course("afro_house", TutoLevel.Facile, "wood_do", flow)
        flow.value = flow.value.on(10, cells("perc2"))
        await("the wood") { c.ticked("wood_do") }
        c.to("perc_do")
        flow.value = flow.value.on(10, emptyMap())
        settle()
        flow.value = flow.value.on(10, bar)
        settle()
        assertEquals("one bar", 10, c.hint(32)?.first)
        flow.value = flow.value.on(10, doubled)
        settle()
        assertEquals("two bars", 10, c.hint(32)?.first)
        flow.value = flow.value.on(10, cells("perc"))
        await("the congas") { c.ticked("perc_do") }
    }

    /** The wood erased by mistake and taken back at once (« Annuler ») is the wood: the congas go elsewhere. */
    @Test
    fun control_leBoisRemisParAnnulerResteLeBois() {
        val flow = MutableStateFlow(house.blank())
        val c = course("afro_house", TutoLevel.Facile, "wood_do", flow)
        flow.value = flow.value.on(10, cells("perc2"))
        await("the wood") { c.ticked("wood_do") }
        c.to("perc_do")
        assertTrue(c.hint(32)!!.first != 10)
        flow.value = flow.value.on(10, emptyMap())
        settle()
        flow.value = flow.value.on(10, cells("perc2"))
        settle()
        assertTrue("the wood is not crossed out", c.hint(32)!!.first != 10)
        assertTrue(c.toErase(flow.value)?.get(10).isNullOrEmpty())
    }

    /** The wood written by hand on the pad its words name, the congas passed without a hit: it counts. */
    @Test
    fun control_leBoisSansCongasCompte() {
        val flow = MutableStateFlow(house.blank())
        val c = course("afro_house", TutoLevel.Facile, "perc_do", flow)
        c.to("wood_do")
        flow.value = flow.value.on(10, cells("perc2"))
        await("the wood") { c.ticked("wood_do") }
    }

    private fun Project.shared(at: Long) = copy(guide = guide.withStatus(TutoChecks.SHARED_CARD, GuideStatus.DONE, at, "keep"))

    /** « Un morceau vide partagé ne coche rien, même après un premier coup ; il faut partager ce qu'on a fait. » */
    @Test
    fun lePartageDUnMorceauVideNeCompteJamais() {
        val flow = MutableStateFlow(house.blank())
        val c = course("afro_house", TutoLevel.Facile, "share", flow)
        flow.value = flow.value.shared(1_000)
        settle()
        assertFalse(c.ticked("share"))
        flow.value = flow.value.on(0, mapOf(0 to Hit()))
        settle()
        assertFalse("one hit is not a share", c.ticked("share"))
        flow.value = flow.value.shared(2_000)
        await("the song shared for good") { c.ticked("share") }
    }

    /**
     * The app's own way (review of ebb618a3): the Guide's card, already done, is not dated again by the next share. Only
     * Android's word that an app was picked tells the new share.
     */
    @Test
    fun unVraiPartageApresUnPartageVideCocheParLeCheminDeLAppli() {
        val vm = RhythmViewModel(ApplicationProvider.getApplicationContext()).also { it.session.edit { house.blank() } }
        val c = TutoController(
            scope, "p1", vm.project, edit = { f -> vm.tutoEdit(f) }, store = store,
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Quiet, debounceMs = 10,
            frameMs = 20, holdMs = 100, fadeMs = 50,
        )
        idle()
        c.start("afro_house", TutoLevel.Facile)
        c.to("share")
        fun share() {
            ShareSent.opening()
            settle()
            ShareSent.picked()
            vm.guide.markDone(TutoChecks.SHARED_CARD, "keep")
            settle()
        }
        try {
            share()
            assertFalse("the empty song shared", c.ticked("share"))
            vm.session.edit { it.on(0, mapOf(0 to Hit())) }
            settle()
            assertFalse("one hit is not a share", c.ticked("share"))
            ShareSent.opening()
            settle()
            assertFalse("the share menu open, no app picked", c.ticked("share"))
            share()
            assertTrue("the song shared for good", c.ticked("share"))
        } finally {
            ShareSent.opening()
        }
    }

    /** The empty song shared before the tutorial was opened. */
    @Test
    fun lePartageDAvantLeTutoNeComptePasNonPlus() {
        val flow = MutableStateFlow(house.blank().shared(1_000))
        val c = course("afro_house", TutoLevel.Facile, "share", flow)
        settle()
        flow.value = flow.value.on(0, mapOf(0 to Hit()))
        settle()
        assertFalse("one hit is not a share", c.ticked("share"))
    }
}
