package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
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

/** Lot C18T-N11: « Suivant » too soon after a fix or a language change, and a part too many that bears no name. */
@RunWith(RobolectricTestRunner::class)
class C18tN11MotsTest {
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
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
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

    private fun orderStep(style: String, level: TutoLevel): TutoStep = steps(style, level).first { it.check.startsWith("song:") }

    /** « Je touche « Suivant » trop tôt, je corrige un peu, je retouche « Suivant » : le tuto me prévient encore, puis me laisse passer. » */
    @Test
    fun unPasRetoucheEstAnnonceUneSecondeFois() {
        val flow = MutableStateFlow(TutoTarget.of("techno")!!.blank())
        val c = warned(flow)
        val step = c.ui.value!!.current.id
        // P-11, S-n11-7 (« Je renomme mon morceau : « Suivant » ne me redonne pas un avertissement déjà lu. »): a name is no change any more, a tempo is.
        flow.value = flow.value.copy(tempoBpm = flow.value.tempoBpm + 1)
        await("the look after the change") { !c.ui.value!!.tooSoon }
        c.next(); idle()
        assertEquals("still on the step", step, c.ui.value!!.current.id)
        assertTrue("warned again: ${c.ui.value!!.made}", c.ui.value!!.tooSoon)
        c.next(); idle()
        assertFalse("the second touch in a row goes on", c.ui.value!!.current.id == step)
    }

    /** The same with the warning folded away before the change (« Je le fais », the panel folded): it is said again too. */
    @Test
    fun unPasRetoucheApresAvoirPlieLePanneauEstAnnonceEncore() {
        val flow = MutableStateFlow(TutoTarget.of("techno")!!.blank())
        val c = warned(flow)
        val step = c.ui.value!!.current.id
        c.toggleOpen(); idle()
        assertFalse("witness: the warning is off", c.ui.value!!.tooSoon)
        flow.value = flow.value.copy(tempoBpm = flow.value.tempoBpm + 1)
        repeat(30) { idle(50); Thread.sleep(5) }
        c.next(); idle()
        assertEquals("still on the step", step, c.ui.value!!.current.id)
        assertTrue("warned again: ${c.ui.value!!.made}", c.ui.value!!.tooSoon)
    }

    /** « Je change la langue pendant l'avertissement : il se lit dans la nouvelle langue. » */
    @Test
    fun lAvertissementSuitLaLangue() {
        val c = warned(MutableStateFlow(TutoTarget.of("techno")!!.blank()))
        val fr = TutoController.shownMade(c.ui.value!!)
        for (lang in listOf(Lang.EN, Lang.JA, Lang.AR)) {
            I18n.lang = lang
            assertTrue("$lang: still the warning", c.ui.value!!.tooSoon)
            val said = TutoController.shownMade(c.ui.value!!)!!
            assertTrue("$lang: $said", said != fr && said.endsWith(tr("Touche encore « Suivant » pour la passer quand même.")))
        }
    }

    /** « Une partie sans nom est en trop au début : le tuto la montre par la lettre que je vois. » */
    @Test
    fun unePartieEnTropSansNomEstAnnoncee() {
        val target = TutoTarget.of("techno")!!
        val s = orderStep("techno", TutoLevel.Pro)
        val right = TutoChecks.show(s, upTo("techno", TutoLevel.Pro, s.id), target)!!
        val at = right.allScenes.size
        val bare = right.copy(scenes = right.allScenes + right.allScenes.first { it.label == "Groove" }.copy(label = ""))
        val shown = bare.sceneTitle(at)
        assertTrue("the part has a letter to show: « $shown »", shown.isNotBlank())
        val flow = MutableStateFlow(bare.copy(song = listOf(right.song[0].copy(scene = at)) + right.song))
        assertEquals(listOf(shown), TutoChecks.extraFirstParts(s, flow.value))
        val c = course("techno", TutoLevel.Pro, s.id, flow)
        await("the part is said") { shown in c.ui.value!!.note.orEmpty() }
        assertEquals(shown, c.ui.value!!.tooMany)
        assertTrue(tr("Retirer la partie du morceau") in c.ui.value!!.note.orEmpty())
    }

    /** The kick step of the techno course, « Suivant » touched once too soon: its warning is said. */
    private fun warned(flow: MutableStateFlow<Project>): TutoController {
        val id = steps("techno", TutoLevel.Facile).first { it.check.startsWith("lane:") }.id
        flow.value = upTo("techno", TutoLevel.Facile, id)
        val c = course("techno", TutoLevel.Facile, id, flow)
        c.next(); idle()
        assertTrue("warned: ${c.ui.value!!.made}", c.ui.value!!.tooSoon)
        return c
    }
}
