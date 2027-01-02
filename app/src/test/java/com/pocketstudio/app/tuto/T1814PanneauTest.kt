package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * Lot T18-14, the tutorial's panel in the app: the finished course read again (V2-159), the kit's card back where the
 * ready step says it will be (V2-098), where the Acid 303 waits once the course is quit (V2-097), the definitions
 * whole or folded, never cut (p01a-D13).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class T1814PanneauTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoTestHooks.kitOffer = true
        TutoTestHooks.packs = null
        TutoHints.reset()
        I18n.lang = Lang.FR
        h.finish()
        RuntimeEnvironment.setFontScale(1f)
    }

    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()

    private fun tick() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        compose.mainClock.advanceTimeBy(100)
        compose.waitForIdle()
    }

    private fun click(tag: String) {
        compose.onAllNodesWithTag(tag).onFirst().performClick()
        repeat(20) { tick() }
    }

    private fun open(style: String, level: TutoLevel = TutoLevel.Facile, progress: (List<String>) -> TutoProgress) {
        val target = TutoTarget.of(style)!!
        val steps = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
        val p = progress(steps.map { it.id })
        h.start(simple = level == TutoLevel.Facile, build = {
            var song = target.blank()
            for (s in steps) if (s.id in p.done && !TutoChecks.done(s, song, target)) song = TutoChecks.show(s, song, target) ?: song
            session.edit { song }
            PrefsTutoStore(h.app).save(projectId, p)
        })
        repeat(20) { tick() }
    }

    private fun saved() = PrefsTutoStore(h.app).load(h.vm.projectId)!!

    /** The pack of [style]'s kit in the catalogue, none on the phone. */
    private fun catalogue(style: String) {
        val s = TutoTarget.of(style)!!.style
        val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
        TutoTestHooks.packs = MutableStateFlow(PacksUi(IndexState.Ready(PackIndex(ids.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_500_000, 12) }))))
    }

    @Test
    fun aChapterOfTheFinishedCourseIsReadAgain() {
        TutoTestHooks.kitOffer = false
        open("techno") { ids -> TutoProgress("techno", TutoLevel.Facile, done = ids.toSet(), current = ids.last()) }
        assertTrue("the finished course opens on its end's card", nodes("tuto_finished").isNotEmpty())
        click("tuto_chapters")
        click("tuto_chapter_0")
        assertTrue("chapter 1 touched: its step is not shown", nodes("tuto_text").isNotEmpty())
        assertTrue("chapter 1 touched: the end's card stays", nodes("tuto_finished").isEmpty())
        val first = saved().current
        click("tuto_next_big")
        assertTrue("« Suivant » shows the next step", nodes("tuto_text").isNotEmpty() && saved().current != first)
    }

    @Test
    fun theKitsCardLeftForLaterIsBackAfterTheReadyStep() = backAfterReady("techno")

    /** Most styles go from the ready step to a pattern to write: the card shares the panel with the cells. */
    @Test
    fun theKitsCardIsBackOverAPatternToWriteToo() = backAfterReady("house")

    private fun backAfterReady(style: String) {
        catalogue(style)
        open(style) { ids -> TutoProgress(style, TutoLevel.Facile, done = ids.takeWhile { it != "ready" }.toSet(), current = "ready", kit = TutoProgress.KIT_BUILT_IN) }
        assertTrue("$style: the ready step says where the card is", nodes("tuto_text").isNotEmpty() && nodes("tuto_kit").isEmpty())
        click("tuto_next")
        assertTrue("$style: left the ready step", saved().current != "ready")
        assertTrue("$style, ${saved().current}: « plus loin », no card", nodes("tuto_kit").isNotEmpty())
        click("tuto_kit_later")
        assertTrue("$style: « Plus tard » puts it away", nodes("tuto_kit").isEmpty())
        assertEquals(TutoProgress.KIT_BUILT_IN, saved().kit)
        click("tuto_prev")
        assertEquals("ready", saved().current)
    }

    /** As seat b reached it: the chapter chosen in « Chapitres », in Pro, « J'ai compris » on the ready step. */
    @Test
    fun theKitsCardIsBackOnceTheReadyStepIsUnderstood() = understood(TutoProgress.KIT_BUILT_IN, chapterOne = true)

    @Test
    fun theKitsCardNeverAnsweredIsThereOnceTheReadyStepIsUnderstood() = understood("", chapterOne = true)

    /** « Chapitres » touched at once: nothing done yet when the ready step says it. */
    @Test
    fun theKitsCardIsBackWithNothingDoneBefore() = understood(TutoProgress.KIT_BUILT_IN, chapterOne = false)

    private fun understood(kit: String, chapterOne: Boolean) {
        catalogue("boom_bap")
        open("boom_bap", TutoLevel.Pro) { ids -> TutoProgress("boom_bap", TutoLevel.Pro, done = if (chapterOne) ids.takeWhile { it != "ready" }.toSet() else emptySet(), current = ids.first(), kit = kit) }
        click("tuto_chapters")
        click("tuto_chapter_1")
        assertEquals("ready", saved().current)
        assertTrue(nodes("tuto_kit").isEmpty())
        click("tuto_mark")
        assertTrue(saved().current != "ready")
        // Where the cells to fill leave the panel no room for the card, it waits for the first step that has some.
        val passed = mutableListOf<String>()
        while (nodes("tuto_kit").isEmpty() && passed.size < 8) { passed += saved().current; click("tuto_next") }
        assertTrue("$passed: « plus loin », no card", nodes("tuto_kit").isNotEmpty())
        click("tuto_kit_later")
        assertTrue("« Plus tard » puts it away", nodes("tuto_kit").isEmpty())
        assertEquals(TutoProgress.KIT_BUILT_IN, saved().kit)
        click("tuto_next")
        assertTrue("it does not come back by itself", nodes("tuto_kit").isEmpty())
    }

    /** The card put away on the ready step's own chapter, by hand, then met again after it. */
    @Test
    fun theKitsCardPutAwayJustBeforeTheReadyStepIsBackToo() {
        catalogue("techno")
        open("techno") { ids -> TutoProgress("techno", TutoLevel.Facile, done = ids.takeWhile { it != "ready" }.toSet(), current = ids[ids.indexOf("ready") - 1]) }
        assertTrue("the card on the step before", nodes("tuto_kit").isNotEmpty())
        click("tuto_kit_later")
        assertTrue(nodes("tuto_kit").isEmpty())
        click("tuto_next_big")
        assertEquals("ready", saved().current)
        click("tuto_next")
        assertTrue("${saved().current}: « plus loin », no card", saved().current != "ready" && nodes("tuto_kit").isNotEmpty())
        click("tuto_next")
        click("tuto_next")
        assertTrue("${saved().current}: gone on without an answer, the card stays", nodes("tuto_kit").isEmpty())
        assertEquals(TutoProgress.KIT_BUILT_IN, saved().kit)
    }

    @Test
    fun quittingAnAcidCourseSaysWhereItsMachineWaits() {
        TutoTestHooks.kitOffer = false
        open("acid_house") { TutoProgress("acid_house", TutoLevel.Facile) }
        assertTrue("the course under way", nodes("tuto_acid_where").isEmpty())
        click("tuto_chapters")
        click("tuto_quit")
        val said = nodes("tuto_acid_where")
        assertTrue("the course quit: nothing says where the Acid 303 went", said.isNotEmpty())
        val words = said.first().config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString()
        for (w in listOf("Acid 303", "Clavier", "+ Piste")) assertTrue("« $words » does not name $w", w in words)
        // The way it says, followed.
        click("tab_simple_Clavier")
        assertTrue("no « Acid 303 » chip there", nodes("sons_Acide").isEmpty())
        click("track_add")
        assertTrue("« Acid 303 » is not in « + Piste »", nodes("track_add_acid").isNotEmpty())
    }

    @Test
    fun quittingAnotherCourseSaysNothingOfIt() {
        TutoTestHooks.kitOffer = false
        open("techno") { TutoProgress("techno", TutoLevel.Facile) }
        click("tuto_chapters")
        click("tuto_quit")
        assertTrue(nodes("tuto_resume").isNotEmpty())
        assertTrue(nodes("tuto_acid_where").isEmpty())
    }

    @Test
    @Config(qualifiers = "w392dp-h852dp-xhdpi")
    fun theDefinitionsAreWholeOrFolded() {
        TutoTestHooks.kitOffer = false
        open("pop") { ids -> TutoProgress("pop", TutoLevel.Facile, done = ids.takeWhile { it != "lead_2" }.toSet(), current = "lead_2") }
        repeat(2) { round ->
            for (n in nodes("wizard_plain_words")) {
                val seen = n.boundsInRoot.height
                assertTrue("round $round: ${n.size.height} px of definitions, $seen in sight", seen >= n.size.height - 1f)
            }
            if (round == 0) {
                click("tuto_do")
                if (nodes("tuto_text").isEmpty()) click("tuto_fold")
            }
        }
        // Folded, they are one touch away: never gone.
        if (nodes("wizard_plain_words").isEmpty()) click("tuto_text_more")
        assertTrue("« Lire la suite » shows the definitions", nodes("wizard_plain_words").any { it.size.height > 0 })
    }

    /** Every line of the definitions as (key, top, bottom, seen height), in root pixels. */
    private fun definitionLines(): List<Pair<String, Float>> = nodes("wizard_plain_words").flatMap { box ->
        box.children.flatMap { n ->
            val laid = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
            n.config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].action!!(laid)
            val t = laid.single()
            val seen = n.boundsInRoot
            (0 until t.lineCount).map { l ->
                val top = n.positionInRoot.y + t.getLineTop(l)
                val bottom = n.positionInRoot.y + t.getLineBottom(l)
                val shown = (minOf(bottom, seen.bottom) - maxOf(top, seen.top)).coerceAtLeast(0f)
                "${t.layoutInput.text.take(12)}#$l" to shown / (bottom - top)
            }
        }
    }

    /** Seat « debout » of the lot (screens 135 to 141): « 2, 3, 4 » cut through its figures, three touches to the last word. */
    @Test
    @Config(qualifiers = "w392dp-h852dp-hdpi")
    fun readingOnNeverCutsADefinition() = readOn()

    /** The seat's room: the feedback bar under the app. */
    @Test
    @Config(qualifiers = "w392dp-h812dp-hdpi")
    fun readingOnNeverCutsADefinitionOnTheSeatsScreen() = readOn()

    private fun readOn() {
        TutoTestHooks.kitOffer = false
        open("boom_bap") { ids -> TutoProgress("boom_bap", TutoLevel.Facile, done = ids.takeWhile { it != "pad_do" }.toSet(), current = "pad_do") }
        // As the seat did: the track made, then the cells in sight (« Y aller »), the panel under them.
        for (tag in listOf("tuto_need", "tuto_do")) if (nodes(tag).isNotEmpty()) click(tag)
        if (nodes("tuto_text").isEmpty()) click("tuto_fold")
        val whole = mutableSetOf<String>()
        val all = mutableSetOf<String>()
        val cut = mutableListOf<String>()
        var touches = 0
        while (true) {
            val now = definitionLines()
            all += now.map { it.first }
            whole += now.filter { it.second > 0.97f }.map { it.first }
            cut += now.filter { it.second in 0.04f..0.97f }.map { "after $touches: ${it.first} ${it.second}" }
            if (nodes("tuto_text_more").isEmpty() || touches >= 6) break
            click("tuto_text_more")
            touches++
        }
        println("T1814 pad_do touches=$touches lines=$all cut=$cut")
        assertTrue("the step has definitions", all.isNotEmpty())
        assertEquals("a line of the definitions cut", emptyList<String>(), cut)
        assertEquals("every line read whole", all, whole)
        assertTrue("$touches touches to read them all", touches <= 2)
    }
}
