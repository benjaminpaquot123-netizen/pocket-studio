package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.acid.AcidActions
import com.pocketstudio.app.acid.AcidScreen
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.Project
import com.pocketstudio.model.WizardAcid
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.app.settings.SettingsStore
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** Lot P-11: a course open on its 303 step, as in C18t56AcidTest. */
internal abstract class P11Tuto {
    @get:Rule
    val compose = createComposeRule()

    private class MemoryStore : TutoStore {
        val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) {
            if (progress == null) saved.remove(projectId) else saved[projectId] = progress
        }
    }

    private object Quiet : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean = true
        override fun stop() {}
        override fun heard(): Long = 0L
    }

    private val scope = MainScope()
    protected lateinit var flow: MutableStateFlow<Project>
    private var before: Project? = null
    protected var edits = 0
    protected var random = 0

    @After
    fun end() {
        scope.cancel()
        TutoHints.reset()
    }

    protected fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    protected fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            idle(10)
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    /** The course of [style] opened on its first 303 step of [level], nothing written yet. */
    protected fun at303(style: String, level: TutoLevel): TutoController {
        flow = MutableStateFlow(TutoTarget.of(style)!!.blank())
        before = null
        edits = 0
        val c = TutoController(
            scope, "p-$style-$level", flow, edit = { f -> edits++; flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Quiet, debounceMs = 10,
            demoShow = { frame -> if (frame != null) { if (before == null) before = flow.value; flow.value = frame } else { before?.let { flow.value = it }; before = null } },
            frameMs = 20, holdMs = 100, fadeMs = 50,
        )
        idle()
        c.start(style, level)
        val ch = c.ui.value!!.chapters.indexOfFirst { it.steps.any { s -> s.check == "notes:acid" } }
        c.goTo(ch, c.ui.value!!.chapters[ch].steps.indexOfFirst { it.check == "notes:acid" })
        idle(100)
        assertEquals("notes:acid", c.ui.value!!.current.check)
        return c
    }

    /** The user writes while « Montre-moi » plays: the song comes back at once, [f] goes on it (as RvmGuide's endTutoDemoShown). */
    protected fun touchDuringDemo(f: (Project) -> Project) {
        flow.value = f(checkNotNull(before) { "no demonstration shown" })
        before = null
    }

    protected var shown: TutoController? = null

    protected fun open(c: TutoController?) {
        shown = c
        TutoHints.active = c != null
        compose.setContent {
            val p by flow.collectAsState()
            val u = c?.ui?.collectAsState()?.value
            LaunchedEffect(p, u?.current?.id) { TutoHints.acid = c?.acidHints(p) }
            PocketStudioTheme {
                AcidScreen(acid = p.acid, playing = false, currentStep = -1, selected = 0,
                    actions = AcidActions(generate = { random++; flow.value = generated(flow.value) }))
            }
        }
        compose.waitForIdle()
    }

    protected fun touchWrite() {
        compose.onNodeWithTag("acid_generate").performClick()
        compose.waitForIdle()
        // The look at the song is made on another thread.
        repeat(20) { idle(50); Thread.sleep(5) }
        compose.waitForIdle()
    }

    /** What « Écris-moi une ligne » invents outside the lesson. */
    protected open fun generated(p: Project): Project = p.copy(acid = WizardAcid.generateFor(p))

    protected fun settleQuiet() = repeat(20) { idle(50); Thread.sleep(5) }
    protected fun settle() { settleQuiet(); if (shown != null) compose.waitForIdle() }
    protected val TutoController.u get() = ui.value!!
    protected val TutoController.ticked get() = u.current.id in u.progress.done
    protected fun asked(c: TutoController): AcidPattern = TutoChecks.show(c.u.current, flow.value, TutoTarget.of(c.u.progress.style)!!, c.u.progress.level)!!.acid

    /** A line of the user's own, unlike the one asked: every third cell. */
    protected fun mine(p: Project): Project = p.copy(acid = p.acid.copy(steps = p.acid.steps.mapIndexed { i, s -> if (i % 3 == 1 && i < 12) AcidStep(note = 11, gate = true) else s.copy(gate = false) }))
}

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
internal class P11TutoAcidTest : P11Tuto() {
    /** S-n11-7: « Je renomme mon morceau : « Suivant » ne me redonne pas un avertissement déjà lu. » */
    @Test
    fun aSongRenamedIsNotWarnedOfAgain() {
        val c = at303("acid_house", TutoLevel.Facile)
        val step = c.u.current.id
        c.next()
        assertTrue("witness: warned once", c.u.tooSoon)
        idle(1_000)
        flow.value = flow.value.copy(name = "Ma chanson")
        settleQuiet()
        c.next()
        assertTrue("« Suivant » stays on the step, warned of again", c.u.current.id != step)
    }

    /** Control (C18T-N11): the song worked on since, it is warned of again. */
    @Test
    fun control_aNoteWrittenSinceIsWarnedOfAgain() {
        val c = at303("acid_house", TutoLevel.Facile)
        val step = c.u.current.id
        c.next()
        idle(1_000)
        flow.value = mine(flow.value).copy(name = "Ma chanson")
        settleQuiet()
        c.next()
        assertEquals(step, c.u.current.id)
        assertTrue(c.u.tooSoon)
    }

    /** S-n11-4: « « Montre-moi » et « Écris-moi une ligne » me préviennent avant de remplacer ma ligne 303. » */
    @Test
    fun writeMeALineWarnsBeforeReplacingMine() {
        val c = at303("acid_house", TutoLevel.Facile)
        flow.value = mine(flow.value)
        open(c)
        val own = flow.value.acid
        touchWrite()
        assertEquals("replaced without a word", own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty() && c.u.open)
        touchWrite()
        assertTrue("the second touch writes it", c.ticked)
        assertFalse("said still: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
    }

    @Test
    fun showMeWarnsBeforeReplacingMine() {
        val c = at303("acid_house", TutoLevel.Facile)
        flow.value = mine(flow.value)
        settle()
        val own = flow.value.acid
        assertTrue(c.showMe())
        assertNull("the demonstration began without a word", c.u.demo)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
        idle(3_000)
        assertEquals(own, flow.value.acid)
        assertTrue(c.showMe())
        assertNotNull(c.u.demo)
        await("written") { c.ticked }
        assertFalse("said still: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
    }

    /** The step ticked already, the line changed since: « Montre-moi » warns as well. */
    @Test
    fun showMeWarnsOnAStepDoneToo() {
        val c = at303("acid_house", TutoLevel.Facile)
        open(c)
        touchWrite()
        assertTrue(c.ticked)
        flow.value = mine(flow.value)
        settle()
        val own = flow.value.acid
        c.showMe()
        idle(3_000); settle()
        assertEquals(own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
    }

    /** The step ticked already: « Écris-moi une ligne » invents a line there, over the user's own one: it warns as well. */
    @Test
    fun writeMeALineWarnsOnAStepDoneToo() {
        val c = at303("acid_house", TutoLevel.Facile)
        open(c)
        touchWrite()
        assertTrue(c.ticked)
        flow.value = mine(flow.value)
        settle()
        val own = flow.value.acid
        touchWrite()
        assertEquals("replaced without a word", own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
        touchWrite()
        assertTrue("the second touch writes nothing", own != flow.value.acid)
        assertFalse("said still: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
        // The line the button has just invented is not the user's: another touch invents another one at once.
        val before = random
        touchWrite()
        assertEquals(before + 1, random)
        assertTrue(c.ticked)
    }

    /** The very line asked, written by hand: the button invents another one over it there, so it warns too. */
    @Test
    fun theLineAskedWrittenByHandIsWarnedOfToo() {
        val c = at303("acid_house", TutoLevel.Facile)
        flow.value = flow.value.copy(acid = asked(c))
        open(c)
        settle()
        assertTrue("witness: the step is done by hand", c.ticked)
        val own = flow.value.acid
        touchWrite()
        assertEquals("replaced without a word", own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
        touchWrite()
        assertEquals("the second touch invents", 1, random)
    }

    /** The button's line taken back, then written again by hand: it is the user's. */
    @Test
    fun theButtonsLineWrittenAgainByHandIsMine() {
        val c = at303("acid_house", TutoLevel.Facile)
        open(c)
        val empty = flow.value.acid
        val line = asked(c)
        touchWrite(); settle()
        assertTrue("witness: the button wrote the line asked", c.ticked)
        // « Annuler », then the same notes, one after the other.
        flow.value = flow.value.copy(acid = empty)
        settle()
        line.steps.indices.filter { line.steps[it].gate }.forEach { i ->
            flow.value = flow.value.let { p -> p.copy(acid = line.copy(steps = line.steps.mapIndexed { j, s -> if (j <= i) s else s.copy(gate = false) })) }
            settle()
        }
        val own = flow.value.acid
        touchWrite()
        assertEquals("replaced without a word", own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
        touchWrite()
        assertEquals("the second touch invents", 1, random)
    }

    /** The same after « Montre-moi », whose dotted cells are the ones followed in « Facile ». */
    @Test
    fun theLineShownWrittenAgainByHandIsMine() {
        val c = at303("acid_house", TutoLevel.Facile)
        open(c)
        val empty = flow.value.acid
        val line = asked(c)
        c.showMe(); idle(10_000); settle()
        assertTrue("witness: the button wrote the line asked", c.ticked)
        // « Annuler », then the same notes, one after the other.
        flow.value = flow.value.copy(acid = empty)
        settle()
        line.steps.indices.filter { line.steps[it].gate }.forEach { i ->
            flow.value = flow.value.let { p -> p.copy(acid = line.copy(steps = line.steps.mapIndexed { j, s -> if (j <= i) s else s.copy(gate = false) })) }
            settle()
        }
        val own = flow.value.acid
        touchWrite()
        assertEquals("replaced without a word", own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
        touchWrite()
        assertEquals("the second touch invents", 1, random)
    }

    /** Notes written while « Montre-moi » plays are not written over when it ends: it says so, and goes on at the next touch. */
    @Test
    fun theNotesWrittenDuringShowMeAreWarnedOf() {
        val c = at303("acid_house", TutoLevel.Facile)
        open(c)
        val line = asked(c)
        assertTrue("witness: nothing to lose, it plays at once", c.showMe())
        await("the demonstration shows") { flow.value.acid.steps.any { it.gate } }
        touchDuringDemo(::mine)
        val own = flow.value.acid
        idle(10_000); settle()
        assertNull("witness: the demonstration is over", c.u.demo)
        assertEquals("written over without a word", own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
        c.showMe()
        idle(10_000); settle()
        assertEquals("the second touch goes on", line.steps.map { it.gate }, flow.value.acid.steps.map { it.gate })
    }

    /** All its cells locked, the button changed nothing: the line is still the user's, unlocked later. */
    @Test
    fun aLineTheButtonCouldNotChangeIsStillMine() {
        val c = at303("acid_house", TutoLevel.Facile)
        open(c)
        touchWrite()
        flow.value = mine(flow.value).let { p -> p.copy(acid = p.acid.copy(locked = (0 until p.acid.length).toSet())) }
        settle()
        val own = flow.value.acid.steps
        touchWrite()
        touchWrite()
        assertEquals("witness: the button wrote over locked cells", 1, random)
        assertEquals("witness: nothing changed", own, flow.value.acid.steps)
        flow.value = flow.value.copy(acid = flow.value.acid.copy(locked = emptySet()))
        settle()
        touchWrite()
        assertEquals("replaced without a word", own, flow.value.acid.steps)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
    }

    /** The button's line moved to another base note is the user's: every note of it sounds otherwise. */
    @Test
    fun theButtonsLineOnMyBaseNoteIsMine() {
        val c = at303("acid_house", TutoLevel.Facile)
        open(c)
        touchWrite()
        flow.value = flow.value.copy(acid = flow.value.acid.copy(root = flow.value.acid.root + 2))
        settle()
        val own = flow.value.acid
        touchWrite()
        assertEquals("replaced without a word", own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
    }

    /** « Montre-moi » too, the same line moved to another base note: its cells read the same, it is not heard the same. */
    @Test
    fun theButtonsLineOnMyBaseNoteIsMineForShowMeToo() {
        val c = at303("acid_house", TutoLevel.Facile)
        open(c)
        touchWrite()
        flow.value = flow.value.copy(acid = flow.value.acid.copy(root = flow.value.acid.root + 2))
        settle()
        val own = flow.value.acid
        c.showMe()
        settle()
        assertNull("replaced without a word", c.u.demo)
        assertEquals(own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
    }

    /** The button's line written round my locked note: that note is still mine, whatever would take it. */
    private fun roundMyLockedNote(): TutoController {
        val c = at303("acid_house", TutoLevel.Facile)
        open(c)
        touchWrite()
        flow.value = mine(flow.value).let { p -> p.copy(acid = p.acid.copy(locked = setOf(1))) }
        settle()
        val note = flow.value.acid.steps[1]
        touchWrite()
        touchWrite()
        assertEquals("witness: a line is invented", 1, random)
        assertEquals("witness: round my note", note, flow.value.acid.steps[1])
        return c
    }

    @Test
    fun myLockedNoteIsWarnedOfByShowMe() {
        val c = roundMyLockedNote()
        val own = flow.value.acid
        c.showMe()
        settle()
        assertNull("replaced without a word", c.u.demo)
        assertEquals(own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
    }

    @Test
    fun myLockedNoteUnlockedIsWarnedOfByTheButton() {
        val c = roundMyLockedNote()
        flow.value = flow.value.copy(acid = flow.value.acid.copy(locked = emptySet()))
        settle()
        val own = flow.value.acid
        touchWrite()
        assertEquals("replaced without a word", own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
    }

    /** Locked still, the button keeps it: nothing to say, line after line. */
    @Test
    fun control_myLockedNoteKeptNeedsNoWord() {
        val c = roundMyLockedNote()
        repeat(3) { touchWrite() }
        assertEquals(4, random)
        assertFalse("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
    }

    /** The course started again later: the line kept is the song's, no longer one just written. */
    @Test
    fun aLineKeptIsMineWhenTheCourseStartsAgain() {
        val c = at303("acid_house", TutoLevel.Facile)
        val (chapter, step) = c.u.chapters.indexOfFirst { it.steps.any { s -> s.id == c.u.current.id } }.let { it to c.u.chapters[it].steps.indexOf(c.u.current) }
        open(c)
        touchWrite()
        touchWrite()
        assertEquals("witness: a line is invented", 1, random)
        val own = flow.value.acid
        c.quit()
        c.start("acid_house", TutoLevel.Facile)
        c.goTo(chapter, step)
        settle()
        touchWrite()
        assertEquals("replaced without a word", own, flow.value.acid)
        assertTrue("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
    }

    /** Nothing of the user's is lost when the line replaced is the one the 303's button has just written: no word, whatever wrote it. */
    @Test
    fun aLineTheButtonWroteIsShownOverWithoutAWord() {
        val c = at303("acid_house", TutoLevel.Facile)
        // What is heard: a silent cell keeps a pitch no one sees. Read now: once the line is there, there is nothing left to ask.
        fun heard(a: AcidPattern) = a.steps.take(a.length).map { s -> s.takeIf { it.gate } }
        val line = heard(asked(c))
        open(c)
        touchWrite()
        settle()
        touchWrite()
        assertEquals("witness: the second touch invents a line", 1, random)
        assertNotEquals("witness: it is not the one asked", line, heard(flow.value.acid))
        c.showMe()
        settle()
        assertFalse("said: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
        // The whole demonstration, a note at a time.
        idle(10_000); settle()
        assertNull("witness: the demonstration is over", c.u.demo)
        assertEquals("the line asked is shown", line, heard(flow.value.acid))
    }

    /** S-n11-3: a cell to empty of the second bar is said as its card is titled (« Mesure 2 · case 3 »), never « n° 19 ». */
    @Test
    fun theCellToEmptyOfTheSecondBarIsNamedByItsBar() {
        // The one course whose line has two bars and silences in the second.
        val c = at303("acid_techno", TutoLevel.Facile)
        val line = asked(c)
        val silent = (16 until line.length).first { !line.steps[it].gate }
        flow.value = flow.value.copy(acid = line.copy(steps = line.steps.mapIndexed { i, s -> if (i == silent) AcidStep(note = 3, gate = true) else s }))
        await("what is to fix is said") { "case à vider" in c.u.made.orEmpty() }
        assertTrue("said: ${c.u.made}", "case à vider : n° ${silent - 15} (mesure 2)." in c.u.made.orEmpty())
    }

    /** Warned, the step left then come back to: the words are gone, so they are said again before anything is lost. */
    @Test
    fun aStepComeBackToWarnsAgain() {
        val c = at303("acid_house", TutoLevel.Facile)
        flow.value = mine(flow.value)
        open(c)
        val own = flow.value.acid
        val (chapter, step) = c.u.chapters.indexOfFirst { it.steps.any { s -> s.id == c.u.current.id } }.let { it to c.u.chapters[it].steps.indexOf(c.u.current) }
        touchWrite()
        c.goTo(0, 0)
        settle()
        c.goTo(chapter, step)
        settle()
        assertFalse("witness: the words are gone: ${c.u.made}", "remplacée" in c.u.made.orEmpty())
        touchWrite()
        assertEquals("replaced without a word", own, flow.value.acid)
    }

    /** Warned for one line; another one written since is warned of in its turn. */
    @Test
    fun anotherLineIsWarnedOfAgain() {
        val c = at303("acid_house", TutoLevel.Facile)
        flow.value = mine(flow.value)
        open(c)
        touchWrite()
        val p = flow.value
        flow.value = p.copy(acid = p.acid.copy(steps = p.acid.steps.mapIndexed { i, s -> if (i == 13) AcidStep(note = 9, gate = true) else s }))
        settle()
        val own = flow.value.acid
        touchWrite()
        assertEquals(own, flow.value.acid)
    }

    /** Control: nothing written, or only notes the line keeps: nothing is lost, one touch writes it. */
    @Test
    fun control_aLineBegunAsAskedIsCompletedAtOnce() {
        val c = at303("acid_house", TutoLevel.Facile)
        val a = asked(c)
        val first = a.steps.indices.filter { it < a.length && a.steps[it].gate }.take(3)
        flow.value = flow.value.copy(acid = a.copy(steps = a.steps.mapIndexed { i, s -> if (i in first) s else s.copy(gate = false) }))
        open(c)
        touchWrite()
        assertTrue(c.ticked)
    }

    /** S-56-9: « Les notes de la 303 à écrire n'apparaissent qu'après « Montre-moi ». » */
    @Test
    fun theNotesToWriteAppearAfterShowMe() {
        val c = at303("acid_house", TutoLevel.Facile)
        open(c)
        settle()
        assertTrue("shown before « Montre-moi »: ${c.acidHints(flow.value)?.keys}", c.acidHints(flow.value).isNullOrEmpty())
        assertNotNull("« Écris-moi une ligne » still writes the line", TutoAcidLine.write)
        assertTrue(c.showMe())
        idle(40)
        c.stopDemo()
        settle()
        assertFalse("witness: stopped on the way", c.ticked)
        assertFalse("not shown after « Montre-moi »", c.acidHints(flow.value).isNullOrEmpty())
    }

    /** The course started again: the notes wait for « Montre-moi » once more. */
    @Test
    fun aCourseStartedAgainHidesThemAgain() {
        val c = at303("acid_house", TutoLevel.Facile)
        val (chapter, step) = c.u.chapters.indexOfFirst { it.steps.any { s -> s.id == c.u.current.id } }.let { it to c.u.chapters[it].steps.indexOf(c.u.current) }
        assertTrue(c.showMe())
        idle(40)
        c.stopDemo()
        settleQuiet()
        assertFalse("witness", c.acidHints(flow.value).isNullOrEmpty())
        c.quit()
        c.start("acid_house", TutoLevel.Facile)
        c.goTo(chapter, step)
        settleQuiet()
        assertTrue("shown before « Montre-moi »", c.acidHints(flow.value).isNullOrEmpty())
    }

    /** A line begun: what is to fix is said, the cells it speaks of are marked. */
    @Test
    fun control_aLineBegunShowsWhatIsToFix() {
        val c = at303("acid_house", TutoLevel.Facile)
        flow.value = mine(flow.value)
        settle()
        assertTrue("witness: ${c.u.made}", "À revoir" in c.u.made.orEmpty())
        assertFalse(c.acidHints(flow.value).isNullOrEmpty())
    }

    /** Control: the Pro level, whose words say « en pointillé », keeps them. */
    @Test
    fun control_theProLevelKeepsThem() {
        val c = at303("acid_house", TutoLevel.Pro)
        assertFalse(c.acidHints(flow.value).isNullOrEmpty())
    }

    /** S-n11-2: « …, et la consigne le nomme » : the 303's button, by the words it bears. */
    @Test
    fun theLessonNamesTheButton() {
        for (level in TutoLevel.entries) {
            val c = at303("acid_house", level)
            settle()
            val name = if (SettingsStore.state.value.simpleMode) "Écris-moi une ligne" else "Génère-moi un pattern"
            assertTrue("$level: « ${c.u.note} »", "« $name »" in c.u.note.orEmpty())
            c.acidHints(flow.value)
            TutoAcidLine.write!!.invoke()
            await("ticked") { c.ticked }
            settle()
            assertFalse("done, it is asked no more: ${c.u.note}", name in c.u.note.orEmpty())
        }
    }
}
