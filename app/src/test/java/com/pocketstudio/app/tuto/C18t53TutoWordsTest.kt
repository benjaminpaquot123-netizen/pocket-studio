package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.allScenes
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/** Lot C18T-53: what the tutorial says of a part too many, a strip out of two, a step skipped, the tempo and the « Fin ». */
@RunWith(RobolectricTestRunner::class)
class C18t53TutoWordsTest {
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
    fun end() = scope.cancel()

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

    /** V1-263: « J'ai une partie en trop au début : le tuto la nomme et propose de la retirer. » */
    @Test
    fun aPartTooManyAtTheStartIsNamedWithTheWayToRemoveIt() {
        val target = TutoTarget.of("techno")!!
        val s = orderStep("techno", TutoLevel.Pro)
        val right = TutoChecks.show(s, upTo("techno", TutoLevel.Pro, s.id), target)!!
        val groove = right.allScenes.indexOfFirst { it.label == "Groove" }
        assertTrue("the course's song has its Groove", groove >= 0)
        val extra = right.song[0].copy(scene = groove)
        val flow = MutableStateFlow(right.copy(song = listOf(extra) + right.song))
        val c = course("techno", TutoLevel.Pro, s.id, flow)
        val said = { listOfNotNull(c.ui.value!!.made, c.ui.value!!.note).joinToString("\n") }
        await("the look") { s.id in c.ui.value!!.progress.done || said().isNotEmpty() }
        idle(300)
        assertTrue("the part is named: ${said()}", Scene.shownLabel("Groove") in said())
        assertTrue("and the way to take it off: ${said()}", tr("Retirer la partie du morceau") in said())
        // Taken off, it is said no more; in between, a part of the user's own stays allowed.
        flow.value = right
        await("the look again") { said().isEmpty() }
        flow.value = right.copy(song = right.song.take(1) + extra + right.song.drop(1))
        idle(500)
        assertFalse("a Groove in between is the user's choice: ${said()}", tr("Retirer la partie du morceau") in said())
    }

    /** No course's own song has a part too many at its start. */
    @Test
    fun noCourseSongIsSaidToHaveAPartTooMany() {
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style) ?: continue
            for (level in TutoLevel.entries) {
                val s = steps(style, level).firstOrNull { it.check.startsWith("song:") } ?: continue
                val p = TutoChecks.show(s, upTo(style, level, s.id), target) ?: continue
                assertEquals("$style $level", emptyList<String>(), TutoChecks.extraFirstParts(s, p))
            }
        }
    }

    /** V1-267: « Je finis la première piste : la leçon écrit « 1 piste sur 2 ». » */
    @Test
    fun theFirstStripSentIsCountedInTheLesson() {
        val song = TutoTarget.of("house")!!.song.let { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.map { it.copy(sends = it.sends.map { 0f }) })) }
        val flow = MutableStateFlow<Project>(song)
        val c = course("house", TutoLevel.Pro, "reverb", flow)
        val step = c.ui.value!!.current
        val bus = step.check.substringAfter(':').toInt()
        val chans = TutoChecks.sendChannels(flow.value, bus, step)
        assertEquals("a step on two strips", 2, chans.size)
        idle(300)
        assertFalse("nothing done, nothing counted", c.ui.value!!.note.orEmpty().contains("sur 2"))
        fun send(ch: Int) { flow.value = flow.value.let { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, x -> if (i == ch) x.copy(sends = x.sends.mapIndexed { b, v -> if (b == bus) 0.5f else v }) else x })) } }
        send(chans[0])
        await("the look") { c.ui.value!!.note != null }
        assertEquals("1 piste sur 2", c.ui.value!!.note)
        send(chans[1])
        await("the step ticks") { step.id in c.ui.value!!.progress.done }
        idle(300)
        assertNull("both done: no count under « Bravo »", c.ui.value!!.note)
    }

    /** V1-130: « Je réussis une étape : sous « Bravo », le texte parle de cette étape seulement. » */
    @Test
    fun theStepSkippedBeforeIsSaidNoMoreUnderBravo() {
        val target = TutoTarget.of("techno")!!
        val lanes = steps("techno", TutoLevel.Facile)
        val at = lanes.indices.first { lanes[it].check.startsWith("lane:") && lanes[it + 1].check.startsWith("lane:") }
        val flow = MutableStateFlow(upTo("techno", TutoLevel.Facile, lanes[at].id))
        val c = course("techno", TutoLevel.Facile, lanes[at].id, flow)
        c.next(); idle()
        assertEquals("warned first", lanes[at].id, c.ui.value!!.current.id)
        c.next(); idle()
        assertEquals(lanes[at + 1].id, c.ui.value!!.current.id)
        val passed = c.ui.value!!.made
        assertTrue("the step left is said: $passed", passed != null && passed.startsWith("Étape passée"))
        flow.value = TutoChecks.show(lanes[at + 1], flow.value, target)!!
        await("« Bravo »") { c.ui.value!!.bravo }
        idle(300)
        assertFalse("under « Bravo »: ${c.ui.value!!.made}", c.ui.value!!.made == passed)
    }

    /** V1-199: « « Montre-moi » finit sur le tempo : un message dit « À toi : règle-le maintenant ». » */
    @Test
    fun theTempoShownIsHandedOverAsTheTempo() {
        val target = TutoTarget.of("house")!!
        val step = steps("house", TutoLevel.Facile).first { it.check == "tempo" }
        val flow = MutableStateFlow(target.blank())
        val c = course("house", TutoLevel.Facile, step.id, flow)
        c.showMe()
        await("the demonstration") { c.ui.value!!.demo != null }
        await("its end") { c.ui.value!!.demo == null }
        idle()
        assertTrue("the tempo is handed over", c.ui.value!!.tempoLeft)
        flow.value = TutoChecks.show(step, flow.value, target)!!
        await("the step ticks") { step.id in c.ui.value!!.progress.done }
        idle(300)
        assertFalse("set: said no more", c.ui.value!!.tempoLeft)
    }

    /** V1-259: « Le tuto demande une partie : un bouton porte exactement ce nom. » */
    @Test
    fun theEndingAskedForIsTheIntroButtonWhenNoEndPartExists() {
        var seen = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style) ?: continue
            for (level in TutoLevel.entries) {
                val s = steps(style, level).firstOrNull { it.check.startsWith("song:") } ?: continue
                val full = TutoChecks.show(s, upTo(style, level, s.id), target) ?: continue
                if (TutoChecks.orderOf(s, full).first.lastOrNull() != "Fin" || full.allScenes.any { it.label.trim() in TutoTarget.ENDINGS }) continue
                seen++
                val c = course(style, level, s.id, MutableStateFlow(full.copy(song = full.song.dropLast(1))))
                await("$style $level: what is left") { c.ui.value!!.made != null }
                val said = c.ui.value!!.made!!
                assertFalse("$style $level names a part no button bears: $said", Scene.shownLabel("Fin") in said)
                assertTrue("$style $level names the Intro: $said", Scene.shownLabel("Intro") in said)
                c.quit()
                idle()
            }
        }
        assertTrue("a course ends on a « Fin » no part bears ($seen)", seen > 0)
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

    /** V1-255: « Je touche « Suivant » trop tôt : l'avertissement se lit en entier » ; back to the step, its instruction is there again. */
    @Test
    fun theWarningGoesOnceTheUserIsBackOnTheStep() {
        val flow = MutableStateFlow(TutoTarget.of("techno")!!.blank())
        val faults = ArrayList<String>()
        fun back(what: String, act: (TutoController) -> Unit) {
            val c = warned(flow)
            val step = c.ui.value!!.current.id
            act(c)
            idle(300)
            assertEquals("$what: still on the step", step, c.ui.value!!.current.id)
            if (c.ui.value!!.tooSoon) faults += what
            c.quit()
            idle()
        }
        back("folded, unfolded") { it.toggleOpen(); idle(); it.toggleOpen() }
        back("« Je le fais »") { it.doIt() }
        back("« Montre-moi »") { c -> c.showMe(); await("the demonstration") { c.ui.value!!.demo != null }; await("its end") { c.ui.value!!.demo == null } }
        // P-11, S-n11-7 (« Je renomme mon morceau : « Suivant » ne me redonne pas un avertissement déjà lu. »): a name is no change any more, a tempo is.
        back("the project changed") { c -> flow.value = flow.value.copy(tempoBpm = flow.value.tempoBpm + 1); await("the look after the change") { !c.ui.value!!.tooSoon } }
        assertEquals("the warning stays over the instruction", emptyList<String>(), faults)
    }

    /** V1-199: the tempo handed over stays said when the panel is made again on the same step (the level changed). */
    @Test
    fun theTempoHandedOverIsStillSaidAfterTheLevelChanges() {
        val step = steps("house", TutoLevel.Facile).first { it.check == "tempo" }
        val c = course("house", TutoLevel.Facile, step.id, MutableStateFlow(TutoTarget.of("house")!!.blank()))
        c.showMe()
        await("the demonstration") { c.ui.value!!.demo != null }
        await("its end") { c.ui.value!!.demo == null }
        idle()
        c.setLevel(TutoLevel.Pro); idle()
        assertEquals(step.id, c.ui.value!!.current.id)
        assertTrue("still to set, still said", c.ui.value!!.tempoLeft)
    }

    /** V1-259, V1-263: what the panel needs to name the ending and the part too many comes with the project. */
    @Test
    fun theSongStepSaysWhetherAnEndPartExistsAndWhichPartIsTooMany() {
        val target = TutoTarget.of("techno")!!
        val s = orderStep("techno", TutoLevel.Pro)
        val right = TutoChecks.show(s, upTo("techno", TutoLevel.Pro, s.id), target)!!
        val groove = right.allScenes.indexOfFirst { it.label == "Groove" }
        assertTrue("the course made its « Fin »", right.scenes.any { it?.label == "Fin" })
        val flow = MutableStateFlow(right.copy(song = listOf(right.song[0].copy(scene = groove)) + right.song))
        val c = course("techno", TutoLevel.Pro, s.id, flow)
        await("the look") { s.id in c.ui.value!!.progress.done }
        idle(300)
        assertEquals("Groove", c.ui.value!!.tooMany)
        assertFalse("a « Fin » is there", c.ui.value!!.noEnding)
        // Taken off the start, and the « Fin » no longer named so.
        flow.value = right.copy(scenes = right.scenes.map { if (it?.label == "Fin") it.copy(label = "Pont") else it })
        await("no « Fin » left") { c.ui.value!!.noEnding }
        idle(300)
        assertNull(c.ui.value!!.tooMany)
    }
}
