package com.pocketstudio.app.tuto

import com.pocketstudio.model.Harmony
import com.pocketstudio.model.NoteNames
import com.pocketstudio.model.Scale
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** REP-TUTO-2, the controller's part: T12-13 / T17-76 (the key asked for is named), TUTOB-51, TUTO-DOUBLE. */
@RunWith(RobolectricTestRunner::class)
class RepTuto2ControllerTest {
    private val scope = MainScope()

    @After
    fun end() = scope.cancel()

    /** T12-13: « Je choisis Fa majeur au lieu de Fa mineur : le tuto me dit quelle gamme il faut. » */
    @Test
    fun aWrongScaleIsToldTheOneAskedFor() {
        for (level in TutoLevel.entries) {
            val t = RepTuto1Course(scope, "house", level)
            val key = t.ui.chapters.flatMap { it.steps }.first { it.check == "key" }
            t.goTo(key.id)
            val wanted = t.target.harmony
            assertNull("no key chosen yet: nothing is wrong", t.ui.note)
            val wrong = if (wanted.scale == Scale.Major) Scale.Minor else Scale.Major
            t.project.value = t.project.value.copy(harmony = Harmony(root = wanted.root, scale = wrong, lock = true))
            runCatching { t.await("a word on the key") { t.ui.note != null } }
            val note = t.ui.note.orEmpty()
            assertTrue("${level.name}: « $note »", note.contains(wanted.scale.label) && note.contains(NoteNames.key(wanted.root, false)))
            t.project.value = t.project.value.copy(harmony = wanted.copy(lock = true))
            t.await("the key ticked") { key.id in t.ui.progress.done }
            assertNull("the right key: the word goes", t.ui.note)
        }
    }

    /** TUTOB-51: « Quand je touche « longueurs conseillées », un message dit les longueurs qui viennent d'être posées. » */
    @Test
    fun theAdvisedLengthsAreSaidOnceLaid() {
        val t = RepTuto1Course(scope, "techno", TutoLevel.Pro, blank = false)
        val step = t.ui.chapters.flatMap { it.steps }.first { it.check == "song:phrases" }
        t.project.value = t.project.value.let { p -> p.copy(song = p.song.map { it.copy(repeats = 1, bars = 8) }) }
        t.idle()
        t.goTo(step.id)
        assertEquals(TutoNeed.Lengths, t.ui.need)
        t.c.fulfilNeed(); t.idle()
        val made = t.ui.made.orEmpty()
        val p = t.project.value
        val runs = com.pocketstudio.model.tuto.TutoChecks.runs(p)
        assertTrue(runs.size >= 3)
        for (r in runs) {
            val said = "${com.pocketstudio.model.Scene.shownLabel(p.allScenes[r.scene].label)} ${r.bars}"
            assertTrue("« $said » not in « $made »", made.contains(said))
        }
    }

    /** TUTO-DOUBLE: « Quand je touche deux fois vite « C'est fait » ou « J'ai compris », le tuto n'avance que d'une étape. » */
    @Test
    fun aDoubleTouchOnDoneGoesOneStepOn() {
        val t = RepTuto1Course(scope, "techno", TutoLevel.Pro)
        t.goTo("meters")
        t.clock += 3_000
        t.c.markDone(); t.idle()
        val shown = t.at
        assertFalse("meters" == shown)
        t.clock += 200
        t.c.markDone(); t.idle()
        assertEquals("the second half of the double touch", shown, t.at)
        assertFalse("ticked unseen", shown in t.ui.progress.done)
        // Seen, it is ticked at the next touch.
        t.clock += 3_000
        t.c.markDone(); t.idle()
        assertTrue(shown in t.ui.progress.done)
    }

    /** A finger that goes from « C'est fait » to « Suivant » (or back) is the same double touch. */
    @Test
    fun doneThenNextAtOnceGoesOneStepOn() {
        val t = RepTuto1Course(scope, "techno", TutoLevel.Pro)
        t.goTo("meters")
        t.clock += 3_000
        t.c.markDone(); t.idle()
        val shown = t.at
        t.next(after = 200)
        assertEquals(shown, t.at)
        t.goTo("meters")
    }
}
