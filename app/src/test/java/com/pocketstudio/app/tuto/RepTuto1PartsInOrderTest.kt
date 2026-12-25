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
import kotlinx.coroutines.CoroutineScope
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

/** A course under test, its clock and its player in the test's hands (lot REP-TUTO-1). */
internal class RepTuto1Course(scope: CoroutineScope, style: String, level: TutoLevel, blank: Boolean = true) {
    private class MemoryStore : TutoStore {
        val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) {
            if (progress == null) saved.remove(projectId) else saved[projectId] = progress
        }
    }

    class Player : GuideListenPlayer {
        var frames = 0L
        var plays = 0
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean { plays++; return true }
        override fun stop() { frames = 0L }
        override fun heard(): Long = frames
    }

    val target = TutoTarget.of(style)!!
    val project = MutableStateFlow<Project>(if (blank) target.blank() else finished(style, target))
    val player = Player()
    var clock = 100_000L
    var edits = 0
    val c = TutoController(
        scope, "p1", project, edit = { f -> edits++; project.value = project.value.f() }, store = MemoryStore(),
        render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = player, debounceMs = 10, now = { clock },
    )

    /** The song with every step of the course made. */
    private fun finished(style: String, target: TutoTarget): Project =
        TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
            .fold(target.blank()) { p, s -> if (TutoChecks.done(s, p, target)) p else TutoChecks.show(s, p, target) ?: p }

    init { idle(); c.start(style, level); idle() }

    val ui get() = c.ui.value!!
    val at get() = ui.current.id

    fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            idle(50)
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    fun goTo(id: String) {
        val s = ui.chapters.flatMap { it.steps }.first { it.id == id }
        val (ch, i) = ui.placeOf(s)
        c.goTo(ch, i); idle()
    }

    /** The example of the step shown, heard to its end. */
    fun hear() {
        val before = player.plays
        c.listen()
        await("$at: the example plays") { player.plays > before && ui.playing }
        player.frames = OfflineExport.SAMPLE_RATE * 2L
        idle(300)
        c.listen(); idle()
    }

    /** « Suivant », [after] ms after the touch before. */
    fun next(after: Long = 3_000) { clock += after; c.next(); idle() }
}

/**
 * REP-TUTO-1, RET-326 and RET-327 (the owner's own path): « Comprendre les parties » of the techno course. Acceptance:
 * after the Intro comes the Intro 2, then the Drop; « Déjà fait ! » only on a step really done; Intro, Intro 2, Drop,
 * Break and Montée are each shown in turn, the Montée is not skipped.
 */
@RunWith(RobolectricTestRunner::class)
class RepTuto1PartsInOrderTest {
    private val scope = MainScope()
    private val parts = listOf("map_intro", "map_intro2", "map_drop", "map_break", "map_montee", "map_drop2", "map_fin", "map_phrases")

    @After
    fun end() = scope.cancel()

    @Test
    fun everyListenStepIsShownInOrder() {
        for (level in TutoLevel.entries) {
            val t = RepTuto1Course(scope, "techno", level)
            t.goTo("map_intro")
            for (id in parts.dropLast(1)) {
                assertEquals(level.name, id, t.at)
                assertFalse("${level.name} $id: said « Déjà fait » before it is", t.ui.already)
                t.hear()
                assertEquals("${level.name}: heard, the step stays", id, t.at)
                t.next()
            }
            assertEquals(level.name, "map_phrases", t.at)
        }
    }

    /** « Suivant » touched twice in a row (one gesture): one step on, the second never ticked unseen. */
    @Test
    fun aDoubleTouchGoesOneStepOn() {
        for (level in TutoLevel.entries) for (heard in listOf(true, false)) {
            val t = RepTuto1Course(scope, "techno", level)
            t.goTo("map_intro")
            if (heard) t.hear()
            t.next(); t.next(after = 250)
            assertEquals("${level.name} heard=$heard: after the Intro", "map_intro2", t.at)
            assertFalse("the Intro 2 ticked unseen", "map_intro2" in t.ui.progress.done)
            t.next(); t.next(after = 250)
            assertEquals("map_drop", t.at)
            assertFalse(t.ui.already)
            t.next(); t.next(after = 250)
            assertEquals("map_break", t.at)
            t.next(); t.next(after = 250)
            assertEquals("${level.name}: the Montée skipped", "map_montee", t.at)
        }
    }

    /** « Suivant » touched again once the next step had time to be seen still goes on. */
    @Test
    fun aSecondTouchLaterStillGoesOn() {
        val t = RepTuto1Course(scope, "techno", TutoLevel.Facile)
        t.goTo("map_intro")
        t.next(); t.next(after = 1_000)
        assertEquals("map_drop", t.at)
    }

    /** The parts heard before are shown again in their turn (« Déjà fait »), none jumped over. */
    @Test
    fun aPartHeardBeforeIsStillShownInItsTurn() {
        val t = RepTuto1Course(scope, "techno", TutoLevel.Facile)
        t.goTo("map_intro2"); t.hear()
        t.goTo("map_montee"); t.hear()
        t.goTo("map_intro")
        val seen = ArrayList<String>()
        repeat(7) { seen += t.at; assertEquals(t.at, t.at in listOf("map_intro2", "map_montee"), t.ui.already); t.next() }
        assertEquals(parts.dropLast(1), seen)
        assertTrue(t.ui.progress.done.containsAll(parts.dropLast(1)))
    }
}
