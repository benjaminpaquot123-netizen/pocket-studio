package com.pocketstudio.app.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoLevel
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** REP-TUTO-1: T12-11 (the « now hear the example » line), T12-12 (a step done by hand, come back to), T12-14 (an example changes nothing). */
@RunWith(RobolectricTestRunner::class)
class RepTuto1WordsTest {
    private val scope = MainScope()

    @After
    fun end() { scope.cancel(); I18n.lang = Lang.FR }

    /** T12-11: my result heard, then the example: « Écoute maintenant l'exemple » goes from the banner, in every language. */
    @Test
    fun bothHeardTheListenNowLineIsGone() {
        val bad = ArrayList<String>()
        for (lang in Lang.entries) for (mineFirst in listOf(true, false)) {
            I18n.lang = lang
            val t = RepTuto1Course(scope, "techno", TutoLevel.Facile, blank = false)
            t.goTo("drums_hear")
            if ("drums_hear" in t.ui.progress.done) { bad += "${lang.code}: ticked before it is heard"; continue }
            if (mineFirst) t.c.heardMine() else t.hear()
            t.idle()
            val asked = t.ui.made
            if (asked == null) { bad += "${lang.code} mineFirst=$mineFirst: what is left is not said"; continue }
            if (mineFirst) t.hear() else t.c.heardMine()
            t.idle()
            if ("drums_hear" !in t.ui.progress.done) bad += "${lang.code} mineFirst=$mineFirst: both heard, not ticked"
            t.ui.made?.let { bad += "${lang.code} mineFirst=$mineFirst: still « $it »" }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** T12-11: my result heard, the example let go by « Suivant »: the step is done, the banner asks for it no more. */
    @Test
    fun theExampleLetGoIsAskedForNoMore() {
        val t = RepTuto1Course(scope, "techno", TutoLevel.Facile, blank = false)
        t.goTo("drums_hear")
        t.c.heardMine(); t.idle()
        val asked = t.ui.made
        assertNotNull("what is left is said", asked)
        t.next()
        assertTrue("« Suivant » ticks it", "drums_hear" in t.ui.progress.done)
        assertTrue("still « $asked » at ${t.at}", t.ui.made != asked)
    }

    /** T12-12: a step I made, come back to: « Tu as déjà fait cette étape. » */
    @Test
    fun aStepMadeByHandIsSaidDoneByMe() {
        val t = RepTuto1Course(scope, "techno", TutoLevel.Facile)
        t.goTo("kick_do")
        val step = t.ui.current
        t.project.value = TutoChecks.show(step, t.project.value, t.target)!!
        t.await("the kick ticked") { "kick_do" in t.ui.progress.done }
        assertNull("just made: « Bravo », not « Déjà fait »", alreadyWords(t.ui))
        t.next()
        t.clock += 3_000; t.c.previous(); t.idle()
        assertEquals("kick_do", t.at)
        assertEquals(tr("Tu as déjà fait cette étape."), alreadyWords(t.ui))
    }

    /** T12-12, the other side: what the song held before I came is still said so, on arrival and on a later visit. */
    @Test
    fun aStepTheSongHeldIsStillSaidSo() {
        val held = tr("Ton morceau avait déjà ce que demande cette étape : rien à toucher.")
        val t = RepTuto1Course(scope, "techno", TutoLevel.Facile, blank = false)
        t.await("the kick ticked by the song") { "kick_do" in t.ui.progress.done }
        t.goTo("kick_do")
        assertEquals(held, alreadyWords(t.ui))
        t.goTo("clap_do"); t.goTo("kick_do")
        assertEquals(held, alreadyWords(t.ui))
    }

    /** T12-14: the example heard: the song is the same, nothing was written (so nothing to undo). */
    @Test
    fun hearingTheExampleChangesNothing() {
        for (id in listOf("ref", "kick_hear", "bass_hear", "map_drop")) {
            val t = RepTuto1Course(scope, "techno", TutoLevel.Facile)
            t.goTo(id)
            val before = t.project.value
            t.hear()
            assertTrue("$id not ticked", id in t.ui.progress.done)
            assertNotNull(t.project.value)
            assertTrue("$id: the song changed", t.project.value === before)
            assertEquals("$id: written in the song's history", 0, t.edits)
        }
    }
}
