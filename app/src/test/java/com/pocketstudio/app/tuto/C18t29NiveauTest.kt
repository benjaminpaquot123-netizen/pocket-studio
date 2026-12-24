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
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/** CHERCHE-18, zone « tuto »: the level changed on the way, and the course the panel says over. */
@RunWith(RobolectricTestRunner::class)
class C18t29NiveauTest {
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
    private val store = MemoryStore()

    @After
    fun end() = scope.cancel()

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun settle() = repeat(40) { idle(50); Thread.sleep(5) }

    private fun controller(flow: MutableStateFlow<Project>) = TutoController(
        scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
        render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
    ).also { idle() }


    /** The song shared first, « formats » never touched: the panel says « Bravo »; no screen may say the course goes on. */
    @Test
    fun coursFiniSelonLePanneauNestPlusEnCoursAilleurs() {
        val course = TutoCourse.of("trap")!!
        val all = course.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
        assertTrue("formats" in all.map { it.id })
        val share = all.first { it.check == "shared" }
        store.saved["p1"] = TutoProgress("trap", TutoLevel.Pro, done = all.map { it.id }.toSet() - "formats", current = share.id, active = true)
        val c = controller(MutableStateFlow(TutoTarget.of("trap")!!.blank()))
        c.resume(); settle()
        assertTrue("the panel says the course over", c.ui.value!!.finished)
        val saved = store.saved["p1"]!!
        assertTrue("« J'apprends », « Mes projets », l'accueil: over too", TutoResume.finished(saved))
    }

    @Test
    fun coursFiniNeSeReprendPlus() {
        val all = TutoCourse.of("trap")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
        store.saved["p1"] = TutoProgress("trap", TutoLevel.Pro, done = all.map { it.id }.toSet() - "formats", current = all.last().id, active = true)
        val c = controller(MutableStateFlow(TutoTarget.of("trap")!!.blank()))
        c.resume(); settle()
        assertTrue(c.ui.value!!.finished)
        c.quit(); settle()
        assertEquals("« Reprendre le tuto » no more offered on a course over", false, c.resumable)
    }

    /** « Passer en Pro » on the 2nd piece of the bass: the course stays at the bass, not back at the tempo left aside. */
    @Test
    fun passerEnProGardeLaPlace() {
        val lost = ArrayList<String>()
        for (style in TutoCourse.STYLES) {
            val course = TutoCourse.of(style)!!
            val facile = course.chaptersFor(TutoLevel.Facile)
            val pro = course.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.map { it.id }
            val at = facile.withIndex().firstNotNullOfOrNull { (ci, ch) -> ch.steps.firstOrNull { it.id !in pro && ci > 1 }?.let { ci to it } } ?: continue
            // Every step before is done, in the project and in the course: nothing left aside in Facile.
            val t = TutoTarget.of(style)!!
            val earlier = facile.flatMap { it.steps }.takeWhile { it.id != at.second.id }
            var p = t.blank()
            for (s in earlier) if (!TutoChecks.done(s, p, t)) p = TutoChecks.show(s, p, t) ?: p
            store.saved["p1"] = TutoProgress(style, TutoLevel.Facile, done = earlier.map { it.id }.toSet(), current = at.second.id)
            val c = controller(MutableStateFlow(p))
            c.resume(); settle()
            assertEquals(at.second.id, c.ui.value!!.current.id)
            val before = c.ui.value!!.chapters[c.ui.value!!.chapter].id
            c.setLevel(TutoLevel.Pro); settle()
            val u = c.ui.value!!
            if (u.chapters[u.chapter].id != before) lost += "$style ${at.second.id}: $before -> ${u.chapters[u.chapter].id}/${u.current.id}"
            c.close()
        }
        println("C18 NIVEAU ${lost.size}: $lost")
        assertTrue("the place lost: ${lost.size} styles, $lost", lost.isEmpty())
    }

    /** The first piece alone of a line written in Facile: Pro, which asks the whole line, does not call it done. */
    @Test
    fun unMorceauDeLigneNestPasLaLigneEnPro() {
        val wrong = ArrayList<String>()
        for (style in TutoCourse.STYLES) {
            val course = TutoCourse.of(style)!!
            val t = TutoTarget.of(style)!!
            val facile = course.chaptersFor(TutoLevel.Facile).flatMap { it.steps }
            val pro = course.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
            val piece = facile.firstOrNull { f -> f.check.startsWith("notes:") && f.length > 0 && pro.any { it.id == f.id && it.length != f.length } } ?: continue
            var p = t.blank()
            for (s in facile) { if (!TutoChecks.done(s, p, t)) p = TutoChecks.show(s, p, t) ?: p; if (s.id == piece.id) break }
            val whole = pro.first { it.id == piece.id }
            if (!TutoChecks.done(piece, p, t) || TutoChecks.done(whole, p, t)) { println("C18 skip $style ${piece.id}"); continue }
            val flow = MutableStateFlow(p)
            store.saved["p1"] = TutoProgress(style, TutoLevel.Facile)
            val c = controller(flow)
            c.resume(); settle()
            assertTrue("$style: ticked in Facile", piece.id in c.ui.value!!.progress.done)
            c.setLevel(TutoLevel.Pro); settle()
            if (piece.id in c.ui.value!!.progress.done) wrong += "$style/${piece.id}"
            c.close()
        }
        println("C18 MORCEAU ${wrong.size}: $wrong")
        assertTrue("ticked in Pro on a piece only: $wrong", wrong.isEmpty())
    }

    /** V1-008, with the real course: begun on an empty song, nothing is ticked. */
    @Test
    fun unTutoCommenceNaRienDeFait() {
        val ticked = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val c = controller(MutableStateFlow(TutoTarget.of(style)!!.blank()))
            c.start(style, level); settle()
            val u = c.ui.value!!
            if (u.progress.done.isNotEmpty() || u.finished) ticked += "$style/$level ${u.progress.done}"
            c.close()
        }
        assertEquals(emptyList<String>(), ticked)
    }

    /** V1-117: « Y aller » opens the pad the dots are on, not the role's when another line holds it. */
    @Test
    fun yAllerOuvreLePadDesPointilles() {
        val t = TutoTarget.of("afro_house")!!
        val steps = TutoCourse.of("afro_house")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }
        val wood = steps.first { it.id == "wood_do" }
        val shaker = com.pocketstudio.model.StarterWizard.hits(t.line("hat")!!, 32)
        val b = t.blank()
        val p = b.copy(drums = b.drums.copy(steps = 32, lanes = b.drums.lanes.mapIndexed { i, l -> if (i == 13) l.copy(hits = shaker) else l }))
        store.saved["p1"] = TutoProgress("afro_house", TutoLevel.Facile, done = steps.takeWhile { it.id != wood.id }.map { it.id }.toSet(), current = wood.id, active = true)
        val c = controller(MutableStateFlow(p))
        c.resume(); settle()
        assertEquals(wood.id, c.ui.value!!.current.id)
        assertEquals("the wood's words name the pad 10, the shaker is on its own", 10, c.place()!!.pad)
        c.close()
    }

    private fun afro(done: Set<String>, current: String, pads: Map<Int, Map<Int, com.pocketstudio.model.Hit>>): TutoController {
        val b = TutoTarget.of("afro_house")!!.blank()
        store.saved["p1"] = TutoProgress("afro_house", TutoLevel.Facile, done = done, current = current, active = true)
        flow = MutableStateFlow(b.copy(drums = b.drums.copy(steps = 32, lanes = b.drums.lanes.mapIndexed { i, l -> pads[i]?.let { l.copy(hits = it) } ?: l })))
        return controller(flow).also { it.resume(); settle() }
    }

    private var flow = MutableStateFlow(Project(name = ""))

    private fun hits(role: String, steps: Int = 32) = com.pocketstudio.model.StarterWizard.hits(TutoTarget.of("afro_house")!!.line(role)!!, steps)

    private val before: List<String> get() = TutoCourse.of("afro_house")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.map { it.id }.takeWhile { it != "perc_do" }

    /** V1-117: the congas passed over, the wood laid on the pad its words name and ticked: back to the congas, the wood stays. */
    @Test
    fun revenirAuxCongasGardeLeBoisCoche() {
        val c = afro(before.toSet() + "wood_do", "perc_do", mapOf(5 to hits("hat"), 10 to hits(woodRole())))
        assertEquals("perc_do", c.ui.value!!.current.id)
        assertTrue("the dots are on the wood", c.place()!!.pad != 10)
        assertEquals(null, c.toErase(flow.value)?.get(10))
        c.close()
    }

    /** The congas of one bar made two, a hit on the wood's pad: they are still the congas, and the wood is not ticked. */
    @Test
    fun lesCongasEnCoursNeCochentPasLeBois() {
        val one = hits("perc", 16)
        val c = afro(before.toSet(), "perc_do", mapOf(13 to hits("hat"), 10 to one + one.mapKeys { it.key + 16 }))
        assertEquals(10, c.place()!!.pad)
        assertTrue("the wood ticked with none laid", "wood_do" !in c.ui.value!!.progress.done)
        c.close()
    }

    private fun woodRole() = TutoChecks.argOf(TutoCourse.of("afro_house")!!.chapters.flatMap { it.steps }.first { it.id == "wood_do" }.check)
}
