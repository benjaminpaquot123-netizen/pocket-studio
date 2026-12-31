package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.learn.SpotChecks
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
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
 * T18-14, the tutorial on a phone lying down (800 × 360 dp), in the whole app. One root: the panel was told it had no
 * bound there, so nothing made room for anything.
 * V2-102 « Je vois en paysage les cases à remplir au-dessus du panneau replié » ;
 * V2-101 « Je touche « Lire la suite » en paysage et je lis toute la consigne » ;
 * V2-157 « J'arrive à « Regarde la carte » : je vois la carte des parties sans rien toucher. » ;
 * V2-154 « Je touche « Montre-moi » : le doigt fait le geste sur le bon bouton, et je le vois. » ;
 * seat a, G1: the dotted notes of the piano roll over the folded panel, their track just made ;
 * second seat a, G2: the fader the mix step asks for, over the panel, and the finger on it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h360dp-land-xhdpi")
class T1814PaysageTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After fun end() {
        SpotChecks.log = null
        TutoTestHooks.kitOffer = true
        TutoHints.reset()
        h.finish()
        RuntimeEnvironment.setFontScale(1f)
    }

    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
    private fun has(tag: String) = nodes(tag).isNotEmpty()
    private fun tick() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        compose.mainClock.advanceTimeBy(100)
        compose.waitForIdle()
    }
    private fun click(tag: String) {
        compose.onAllNodesWithTag(tag).onFirst().performClick()
        repeat(20) { tick() }
    }

    /** The techno course at [current], every step before it done in the song. */
    private fun at(current: String, level: TutoLevel, letters: Float, style: String = "techno") {
        RuntimeEnvironment.setFontScale(letters)
        TutoTestHooks.kitOffer = false
        val target = TutoTarget.of(style)!!
        val done = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.takeWhile { it.id != current }
        h.start(simple = level == TutoLevel.Facile, build = {
            var p = target.blank()
            for (s in done) if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, done = done.map { it.id }.toSet(), current = current))
        })
        repeat(20) { tick() }
    }

    private fun panelTop() = nodes("tuto_panel").first().boundsInRoot.top

    /** Each node [tag] in sight, whole, over the panel. */
    private fun wholeOverThePanel(tag: String, name: String) {
        val top = panelTop()
        val all = nodes(tag)
        assertTrue("$name: $tag is there", all.isNotEmpty())
        val cut = all.filter { it.boundsInRoot.height < it.size.height - 1 || it.boundsInRoot.width < it.size.width - 1 || it.boundsInRoot.bottom > top + 1 }
        assertEquals("$name: every $tag whole over the panel (top $top)", emptyList<Rect>(), cut.map { it.boundsInRoot })
    }

    private fun foldedCells(letters: Float) {
        at("kick_do", TutoLevel.Pro, letters)
        click("tuto_do")
        assertEquals("letters $letters: the four cells of the bar", 4, nodes("tuto_hint").size)
        wholeOverThePanel("tuto_hint", "letters $letters")
    }

    @Test fun theCellsToFillAreOverTheFoldedPanel() = foldedCells(1f)
    @Test fun theCellsToFillAreOverTheFoldedPanelInLargeLetters() = foldedCells(1.3f)

    private fun wholeInstruction(letters: Float) {
        at("kick_do", TutoLevel.Pro, letters)
        // Pressed for room the panel opens on its line alone: « Déplier » first.
        if (!has("tuto_text")) click("tuto_fold")
        if (has("tuto_text_more")) click("tuto_text_more")
        val text = nodes("tuto_text").first()
        assertTrue("letters $letters: the instruction is whole: ${text.boundsInRoot} of ${text.size}",
            text.boundsInRoot.height >= text.size.height - 1 && text.size.height > 0)
        val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        text.config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
        assertTrue("letters $letters: no line left out", !layouts.first().hasVisualOverflow)
    }

    @Test fun readOnShowsTheWholeInstruction() = wholeInstruction(1f)
    @Test fun readOnShowsTheWholeInstructionInLargeLetters() = wholeInstruction(1.3f)
    @Test fun readOnShowsTheWholeInstructionInTheLargestLetters() = wholeInstruction(2f)

    private fun map(letters: Float) {
        at("brick", TutoLevel.Facile, letters)
        val blocks = (0..20).mapNotNull { nodes("tuto_map_block_$it").firstOrNull() }
        assertEquals("letters $letters: every part of the map", tutoMap("techno").size, blocks.size)
        // Given no height, the map still laid its parts out, one on the other, under what follows.
        val box = nodes("tuto_map").first().boundsInRoot
        assertTrue("letters $letters: the map has its room: $box", box.height > 0f && blocks.all { box.contains(it.boundsInRoot.center) })
        val words = blocks + (0..20).mapNotNull { nodes("tuto_map_name_$it").firstOrNull() }
        val cut = words.filter { it.size.height <= 0 || it.boundsInRoot.height < it.size.height - 1 || it.boundsInRoot.width < it.size.width - 1 }
        assertEquals("letters $letters: the map is whole, nothing touched", emptyList<Rect>(), cut.map { it.boundsInRoot })
    }

    @Test fun theMapShowsWithNothingTouched() = map(1f)
    @Test fun theMapShowsWithNothingTouchedInLargeLetters() = map(1.3f)
    @Test fun theMapShowsWithNothingTouchedInTheLargestLetters() = map(2f)

    /** « Montre-moi » on [step]: the finger comes, always over the panel, on one of [places]. */
    private fun finger(step: String, letters: Float, vararg places: String) {
        at(step, TutoLevel.Pro, letters)
        if (!has("tuto_show") && !has("tuto_show_folded")) click("tuto_fold")
        SpotChecks.log = mutableListOf()
        compose.onAllNodesWithTag(if (has("tuto_show")) "tuto_show" else "tuto_show_folded").onFirst().performClick()
        var seen = 0
        repeat(60) {
            tick()
            val tip = nodes("tuto_finger_tip").firstOrNull() ?: return@repeat
            seen++
            val p = tip.positionInRoot
            assertTrue("$step, letters $letters: the finger at $p is over the panel (${panelTop()})", p.y < panelTop())
        }
        assertTrue("$step, letters $letters: the finger is seen", seen > 0)
        val asked = SpotChecks.log.orEmpty()
        assertTrue("$step, letters $letters: on ${places.toList()}: $asked", asked.isNotEmpty() && asked.all { it.first.first() in places && it.second == null })
    }

    @Test fun theFingerTouchesTheCells() = finger("kick_do", 1f, "step_cells")
    @Test fun theFingerDragsTheSoundsKnob() = finger("bass_cutoff", 1f, "synth_knob_8")
    @Test fun theFingerDragsTheSoundsKnobInLargeLetters() = finger("bass_cutoff", 1.3f, "synth_knob_8")
    @Test fun theFingerDragsTheLeadsKnobs() = finger("lead_knobs", 1f, "synth_knob_8", "synth_knob_9")
    @Test fun theFingerDragsTheVolume() = finger("levels", 1f, "console_strip_5")

    /** The rows of the piano roll in sight over the panel, in pixels (one is 20 dp: 40 px). */
    private fun rowsInSight(): Float = nodes("roll_view").firstOrNull()?.boundsInRoot
        ?.let { (minOf(it.bottom, panelTop()) - it.top).coerceAtLeast(0f) } ?: 0f

    private fun notes(letters: Float) {
        at("bass_do", TutoLevel.Pro, letters)
        click(if (has("tuto_need")) "tuto_need" else "tuto_need_folded")
        if (has("tuto_do")) click("tuto_do")
        repeat(10) { tick() }
        assertTrue("letters $letters: two rows of notes at least over the panel (${rowsInSight()} px)", rowsInSight() >= 80f)
    }

    @Test fun theDottedNotesAreOverTheFoldedPanel() = notes(1f)
    @Test fun theDottedNotesAreOverTheFoldedPanelInLargeLetters() = notes(1.3f)

    /** As in the seat: the app over the feedback strip (some 40 dp), not one row was in sight. */
    @Config(qualifiers = "w800dp-h320dp-land-xhdpi")
    @Test fun theDottedNotesAreOverTheFoldedPanelAndTheFeedbackStrip() {
        notes(1f)
    }

    @Test fun theNotesWriteThemselvesInSight() {
        at("bass_do", TutoLevel.Pro, 1f)
        click(if (has("tuto_need")) "tuto_need" else "tuto_need_folded")
        if (!has("tuto_show") && !has("tuto_show_folded")) click("tuto_fold")
        click(if (has("tuto_show")) "tuto_show" else "tuto_show_folded")
        assertTrue("two rows of notes at least while « Montre-moi » writes them (${rowsInSight()} px)", rowsInSight() >= 80f)
    }

    /** Second seat a, G2: the strip's name was over the panel, the fader to lower under it. */
    private fun fader(letters: Float) {
        at("levels", TutoLevel.Pro, letters)
        if (!has("tuto_do")) click("tuto_fold")
        click("tuto_do")
        repeat(20) { tick() }
        wholeOverThePanel("volume_5", "letters $letters, after « Y aller »")
    }

    @Test fun theVolumeToLowerIsOverTheFoldedPanel() = fader(1f)
    @Test fun theVolumeToLowerIsOverTheFoldedPanelInLargeLetters() = fader(1.3f)

    @Config(qualifiers = "w800dp-h320dp-land-xhdpi")
    @Test fun theVolumeToLowerIsOverTheFoldedPanelAndTheFeedbackStrip() = fader(1f)

    /** « Montre-moi » on the mix step: the finger slides on the fader, not on mute and solo above it. */
    private fun onTheFader() {
        at("levels", TutoLevel.Pro, 1f)
        if (!has("tuto_show") && !has("tuto_show_folded")) click("tuto_fold")
        compose.onAllNodesWithTag(if (has("tuto_show")) "tuto_show" else "tuto_show_folded").onFirst().performClick()
        var seen = 0
        repeat(60) {
            tick()
            val tip = nodes("tuto_finger_tip").firstOrNull() ?: return@repeat
            seen++
            val at = tip.positionInRoot + androidx.compose.ui.geometry.Offset(tip.size.width * 0.35f, tip.size.height * 0.08f)
            val fader = nodes("volume_5").first().boundsInRoot
            assertTrue("the finger at $at is on the fader $fader", fader.inflate(2f).contains(at) && at.y < panelTop())
        }
        assertTrue("the finger is seen", seen > 0)
    }

    @Test fun theFingerSlidesOnTheFader() = onTheFader()

    @Config(qualifiers = "w800dp-h320dp-land-xhdpi")
    @Test fun theFingerSlidesOnTheFaderOverTheFeedbackStrip() = onTheFader()

    /** Second seat a, screens 155 to 157: « Accords » lowered, the line still asked for « Accords ». */
    @Test fun theLineGoesOnToTheNextVolume() {
        at("levels", TutoLevel.Pro, 1f)
        if (!has("tuto_do")) click("tuto_fold")
        click("tuto_do")
        assertEquals(5, TutoHints.stripNamed?.first)
        compose.runOnIdle { h.vm.session.edit { it.copy(mixer = it.mixer.copy(channels = it.mixer.channels.mapIndexed { i, c -> if (i == 5) c.copy(volume = c.volume * 0.7f) else c })) } }
        repeat(30) { tick() }
        val next = TutoHints.stripNamed
        assertTrue("the next volume is named: $next", next != null && next.first != 5)
        assertTrue("the line names it", compose.onAllNodes(androidx.compose.ui.test.hasText(next!!.second, substring = true) and
            androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag("tuto_panel")), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
    }

    private fun lower(ch: Int) = compose.runOnIdle { h.vm.session.edit { it.copy(mixer = it.mixer.copy(channels = it.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(volume = c.volume * 0.7f) else c })) } }

    /** The mixer's page: what scrolls up and down around the fader [tag]. */
    private fun page(tag: String) = generateSequence(nodes(tag).first().parent) { it.parent }.first {
        it.config.contains(androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange) && it.config.contains(androidx.compose.ui.semantics.SemanticsActions.ScrollBy)
    }
    private fun pageAt(tag: String) = page(tag).config[androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange].value()

    /** Fresh review, 1: a volume lowered, the page went by itself to the next one, the finger maybe still down. */
    @Test fun theLineGoingOnLeavesThePageWhereItIs() {
        at("levels", TutoLevel.Pro, 1f)
        if (!has("tuto_do")) click("tuto_fold")
        click("tuto_do")
        repeat(30) { tick() }
        lower(5)
        repeat(8) { tick() }
        val here = pageAt("volume_5")
        val strip = TutoHints.strip
        repeat(25) { tick() }
        assertTrue("the line went on", TutoHints.stripNamed?.first != 5)
        assertEquals("the page did not move", here, pageAt("volume_5"), 1f)
        assertEquals("nor anything ringed anew", strip, TutoHints.strip)
        assertTrue("no ring comes by itself", !has("tuto_spot_said"))
    }

    /** Fresh review, 1: the tab changed right after the volume, the tutorial brought the Mix back. */
    @Test fun theLineGoingOnDoesNotBringTheMixBack() {
        at("levels", TutoLevel.Pro, 1f)
        if (!has("tuto_do")) click("tuto_fold")
        click("tuto_do")
        lower(5)
        tick()
        val away = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("another tab") { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag)?.startsWith("tab_") == true && it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Selected) == false })
        away.onFirst().performClick()
        repeat(5) { tick() }
        assertTrue("the Mix is left", !has("volume_5"))
        repeat(30) { tick() }
        assertTrue("the Mix does not come back by itself", !has("volume_5"))
    }

    /** Fresh review, 2: the page moved by the user, then the panel folded or unfolded: it stays where they put it. */
    @Test fun thePageMovedByTheUserStaysWhenThePanelChanges() {
        at("levels", TutoLevel.Pro, 1f)
        if (!has("tuto_do")) click("tuto_fold")
        click("tuto_do")
        repeat(30) { tick() }
        assertTrue("the page came down to the fader", pageAt("volume_5") > 20f)
        compose.runOnIdle { page("volume_5").config[androidx.compose.ui.semantics.SemanticsActions.ScrollBy].action!!.invoke(0f, -pageAt("volume_5")) }
        repeat(10) { tick() }
        assertEquals("moved back up", 0f, pageAt("volume_5"), 1f)
        click("tuto_fold")
        repeat(10) { tick() }
        assertEquals("the panel unfolded", 0f, pageAt("volume_5"), 1f)
        // Asked again, it comes again.
        click("tuto_do")
        repeat(20) { tick() }
        wholeOverThePanel("volume_5", "« Y aller » again")
    }

    /** Third seat a, screens 104 to 121: « Accords » lowered, « Y aller » ringed « Mélodie », its fader under the panel. */
    private fun next(letters: Float) {
        at("levels", TutoLevel.Pro, letters)
        if (!has("tuto_do")) click("tuto_fold")
        click("tuto_do")
        repeat(60) { tick() }
        lower(5)
        repeat(30) { tick() }
        if (!has("tuto_do")) click("tuto_fold")
        click("tuto_do")
        repeat(60) { tick() }
        val ch = TutoHints.strip!!
        assertTrue("the next volume is asked for: $ch", ch != 5)
        wholeOverThePanel("volume_$ch", "letters $letters, the next volume after « Y aller »")
    }

    @Test fun theNextVolumeIsOverTheFoldedPanel() = next(1f)
    @Test fun theNextVolumeIsOverTheFoldedPanelInLargeLetters() = next(1.3f)

    @Config(qualifiers = "w800dp-h360dp-land-hdpi")
    @Test fun theNextVolumeIsOverTheFoldedPanelOnACoarserScreen() = next(1f)

    @Config(qualifiers = "w800dp-h320dp-land-hdpi")
    @Test fun theNextVolumeIsOverTheFoldedPanelAndTheFeedbackStrip() = next(1f)

    /** Fresh review, 5: a pad's volume in the Mode simple's Mix (« baisse le Clap ») was not found. */
    @Test fun thePadsVolumeIsOverTheFoldedPanel() {
        at("levels", TutoLevel.Facile, 1f, "acid_techno")
        if (!has("tuto_do")) click("tuto_fold")
        click("tuto_do")
        lower(TutoHints.strip!!)
        repeat(20) { tick() }
        if (!has("tuto_do")) click("tuto_fold")
        click("tuto_do")
        repeat(20) { tick() }
        val ch = TutoHints.strip!!
        assertTrue("the next one is a pad: $ch", com.pocketstudio.model.Mixer.isPad(ch))
        val tag = "mix_pad_fader_${ch - com.pocketstudio.model.Mixer.padChannel(0)}"
        wholeOverThePanel(tag, "the Clap's volume")
        // What the page is brought to and « Montre-moi »'s finger slides on: its fader, not its whole strip.
        val view = nodes(tag).first().root as android.view.View
        assertEquals(tag, com.pocketstudio.app.learn.stripFader(view, "mix_strip_$ch")?.config?.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag))
    }

    /** Second seat a, screens 92 to 95: « Montre-moi » wrote bars 2 to 4 out of sight, the roll left on bar 1. */
    @Test fun theBarWrittenIsInSight() {
        at("bass_end", TutoLevel.Pro, 1f)
        // As in the seat (screen 86): « Copier sur les mesures suivantes » first, then « Montre-moi ».
        if (!has("tuto_need")) click("tuto_fold")
        click("tuto_need")
        repeat(20) { tick() }
        // The bars of the roll, of 960 px each, whole in what is shown of it.
        fun left() = nodes("piano_roll").first().positionInRoot.x
        fun inSight() = nodes("piano_roll").firstOrNull()?.let { roll ->
            (0..3).filter { b -> left() + b * 960 >= roll.boundsInRoot.left - 2 && left() + (b + 1) * 960 <= roll.boundsInRoot.right + 2 }
        }.orEmpty()
        if (!has("tuto_do")) click("tuto_fold")
        click("tuto_do")
        repeat(20) { tick() }
        assertEquals(64 * 120, nodes("piano_roll").first().size.width)
        val from = left()
        if (!has("tuto_show") && !has("tuto_show_folded")) click("tuto_fold")
        compose.onAllNodesWithTag(if (has("tuto_show")) "tuto_show" else "tuto_show_folded").onFirst().performClick()
        val whole = mutableSetOf<Int>()
        repeat(150) {
            tick()
            if (TutoHints.demo) whole += inSight()
        }
        assertTrue("« Montre-moi » is over", !TutoHints.demo)
        assertEquals("the bars seen whole while they are written", setOf(0, 1, 2, 3), whole)
        assertEquals("then the roll is back where it was", from, left(), 2f)
    }

    /** Second seat a, screen 134: « Le mix » opened from « Chapitres » in a new song: three rows of buttons, not a line of the instruction. */
    private fun needs(letters: Float) {
        RuntimeEnvironment.setFontScale(letters)
        TutoTestHooks.kitOffer = false
        val first = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Pro).first { c -> c.steps.any { it.id == "levels" } }.steps.first().id
        h.start(simple = false, build = {
            session.edit { TutoTarget.of("techno")!!.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("techno", TutoLevel.Pro, done = emptySet(), current = first))
        })
        repeat(20) { tick() }
        if (!has("tuto_text")) click("tuto_fold")
        assertTrue("what is missing is said", has("tuto_need_course") && has("tuto_need") && has("tuto_need_goto"))
        val text = nodes("tuto_text").first()
        val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        text.config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
        val line = layouts.first().getLineBottom(0) - layouts.first().getLineTop(0)
        assertTrue("letters $letters: a line of the instruction at least: ${text.boundsInRoot}, a line is $line", text.boundsInRoot.height >= line - 1)
        for (tag in listOf("tuto_need", "tuto_need_goto")) nodes(tag).first().let {
            assertTrue("letters $letters: $tag whole: ${it.boundsInRoot} of ${it.size}", it.boundsInRoot.height >= it.size.height - 1)
        }
    }

    @Test fun whatIsMissingLeavesRoomForTheInstruction() = needs(1f)
    @Config(qualifiers = "w800dp-h320dp-land-xhdpi")
    @Test fun whatIsMissingLeavesRoomForTheInstructionOverTheFeedbackStrip() = needs(1f)
    @Test fun whatIsMissingLeavesRoomForTheInstructionInLargeLetters() = needs(1.3f)

    /** Seat a, screen 93: the words of the chapter's last step cut through their letters (a feedback strip under the panel). */
    @Config(qualifiers = "w800dp-h320dp-land-xhdpi")
    @Test fun theLastWordsOfTheChapterAreNotCutThroughTheirLetters() {
        at("drums_hear", TutoLevel.Pro, 1f)
        if (!has("tuto_text")) click("tuto_fold")
        for (touch in listOf("tuto_play_mine", "tuto_listen")) {
            click(touch)
            val line = (nodes("tuto_made") + nodes("tuto_text")).first { it.boundsInRoot.height > 0f }
            assertTrue("after $touch: a whole line in sight: ${line.boundsInRoot} of ${line.size}", line.boundsInRoot.height >= line.size.height - 1)
        }
    }
}
