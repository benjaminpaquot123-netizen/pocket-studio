package com.pocketstudio.app.human

import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.PcmListenPlayer
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.library.SoundRef
import com.pocketstudio.model.songBars
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * PLAN-RESTE R.1: Benjamin's device checklist (2026-11-08) found the app right where the bench reported a defect. Each
 * test replays the seat's route on the bench and checks the bench now sees what the phone does:
 * - tel-09 (T4-16, T5-Ab-14): Mode simple, « Mon morceau », the big ▶ plays the whole song, its counter following it;
 * - tel-13 (T5-Fb-73): Pro, while the song plays, the top part menu's other part takes over at the next bar;
 * - tel-16 (T5-Fc-31): the « Nouveau projet » list left with « Retour » stops the demo heard.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
@com.pocketstudio.app.GardeTransverse
class BenchRecetteTest : HumanTester("recette") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun tap(tag: String): String {
        // Touched where it is when shown whole (PLAN-RESTE R.6, first fixed here: each swipe moves the bench's clock, and a 15 s
        // demo was over before « Retour », at the top, was even touched); brought on screen otherwise.
        val at = reachTag(tag) ?: centerOf(tag)
        assertNotNull("nothing to touch: $tag\n" + screenLines().joinToString("\n"), at)
        return act("touche ${at!!.first} ${at.second}")
    }

    private fun tapText(text: String) {
        val at = centerOfText(text, substring = true)
        assertNotNull("nothing to touch: « $text »\n" + screenLines().joinToString("\n"), at)
        act("touche ${at!!.first} ${at.second}")
    }

    private fun waitFor(what: String, seconds: Int = 60, done: () -> Boolean) {
        val until = System.currentTimeMillis() + seconds * 1_000L
        while (!done()) {
            assertTrue("$what never came\n" + screenLines().joinToString("\n"), System.currentTimeMillis() < until)
            act("attends 0.5")
        }
    }

    private fun playing() = rhythm()!!.transport.value.playing

    /** « mes. B.b / T » of the song's clock (« Mon morceau »), as beats from the song's start, and T; null when not shown. */
    private fun shownBeat(): Pair<Int, Int>? {
        val line = screenLines().firstOrNull { Regex("""mes\. \d+\.\d+ / \d+""").containsMatchIn(it) } ?: return null
        val m = Regex("""mes\. (\d+)\.(\d+) / (\d+)""").find(line)!!
        val perBar = project()!!.beatsPerBar
        return (m.groupValues[1].toInt() - 1) * perBar + m.groupValues[2].toInt() - 1 to m.groupValues[3].toInt()
    }

    /**
     * tel-09 (T4-16, T5-Ab-14): the big ▶ of « Mon morceau » plays the whole song; its clock says where the song is, the
     * engine's song position, part after part (round 5: stuck on « 0:12 / 0:13 · comp. 7.4 / 7 », past the end).
     */
    @Test
    fun simpleSongCounterFollowsTheEnginePastTheFirstPart() {
        begin()
        tapText("Fais-moi un morceau")
        tap("mode_card_simple")
        tap("wizard_family_Techno")
        tap("wizard_style_techno")
        tap("wizard_style_choose_techno")
        tap("wizard_create_now")
        waitFor("the song's tabs") { screenRoute().endsWith("tab_simple_Morceau") }
        val p = project()!!
        assertTrue("a song of several parts: ${p.song.size}", p.song.size >= 2)
        tap("thumb_play")
        assertTrue("▶ plays", playing())
        val vm = rhythm()!!
        waitFor("the song's second part", seconds = 120) { vm.sessionUi.value.songIndex >= 1 }
        act("attends 2")
        assertTrue("still playing", playing())
        reachTag("song_clock")
        val engineBeat = benchEngine.songStep() / 4
        val (beat, total) = shownBeat() ?: error("no song clock\n" + screenLines().joinToString("\n"))
        assertTrue("the counter's bar within the song: beat $beat of $total bars", beat < total * p.beatsPerBar)
        assertTrue(
            "the counter says where the engine's song is (part ${vm.sessionUi.value.songIndex}): beat $beat shown, $engineBeat played",
            kotlin.math.abs(beat - engineBeat) <= 1,
        )
    }

    /**
     * T5-Ab-14, its second half (R.1 review M2): the big ▶ of « Mon morceau » plays the song to its end; the counter never
     * goes past « / T », and the song stops there (round 5: « 0:12 / 0:13 · comp. 7.4 / 7 », still playing). The
     * assistant's song is cut to its first two parts (a 3-minute Techno would take the bench minutes), not looping.
     */
    @Test
    fun simpleSongPlaysToItsEndAndStopsThere() {
        begin()
        tapText("Fais-moi un morceau")
        tap("mode_card_simple")
        tap("wizard_family_Techno")
        tap("wizard_style_techno")
        tap("wizard_style_choose_techno")
        tap("wizard_create_now")
        waitFor("the song's tabs") { screenRoute().endsWith("tab_simple_Morceau") }
        val vm = rhythm()!!
        vm.session.edit { it.copy(song = it.song.take(2), songLoops = false) }
        act("attends 1")
        val p = project()!!
        assertEquals(2, p.song.size)
        val perBar = p.beatsPerBar
        val seconds = p.songBars * perBar * 60.0 / p.tempoBpm
        reachTag("song_clock")
        tap("thumb_play")
        assertTrue("▶ plays", playing())
        var last = -1
        var t = 0.0
        while (playing()) {
            assertTrue("still playing ${t.toInt()} s into a ${seconds.toInt()} s song (counter at beat $last)", t < seconds + 6)
            shownBeat()?.let { (beat, total) ->
                assertEquals("the clock's T is the song's bars", p.songBars, total)
                assertTrue("the counter past the end: beat $beat of $total bars", beat < total * perBar)
                last = maxOf(last, beat)
            }
            act("attends 0.5")
            t += 0.5
        }
        assertTrue("the counter reached the song's last bar: beat $last of ${p.songBars} bars", last >= (p.songBars - 1) * perBar)
    }

    /**
     * tel-13 (T5-Fb-73): Pro, the song playing, the top bar's part menu › B: B takes over at the next bar (the screens
     * follow it). Round 5: « reste sur A » (the bench's engine never swapped a scene).
     */
    @Test
    fun proPartPickedWhilePlayingTakesOver() {
        begin(SeatOptions(simple = false))
        tap("launch_new")
        tap("starter_wizard")
        if (centerOf("mode_card_pro") != null) tap("mode_card_pro")
        tap("wizard_family_Techno")
        tap("wizard_style_techno")
        tap("wizard_style_choose_techno")
        tap("wizard_create_now")
        waitFor("the song's spaces") { screenRoute().endsWith("tab_Structure") }
        centerOf("guide_later")?.let { act("touche ${it.first} ${it.second}") }
        tap("tab_Sons")
        assertEquals("the song starts on A", 0, project()!!.scene)
        tap("top_play")
        assertTrue("▶ plays", playing())
        act("attends 1")
        val swaps = benchEngine.sceneSwaps()
        tap("top_scene")
        tap("scene_pick_1")
        act("attends 4")
        assertTrue("still playing", playing())
        assertTrue("the engine swapped the part in: ${benchEngine.sceneSwaps()} swaps (were $swaps)", benchEngine.sceneSwaps() > swaps)
        assertEquals("B is the part shown and heard\n" + screenLines().joinToString("\n"), 1, project()!!.scene)
    }

    private fun demoHeard(): Boolean = "un son de la bibliothèque joue" in act("attends 0.2")

    /**
     * A project open (seat F c and Benjamin had one), then « Mes projets » › « Nouveau projet » › « Autres façons de
     * commencer » › a demo's ▶ until it plays. (With no project at all, the list stays composed under « Que veux-tu
     * faire ? » after « Retour », and the demo is not stopped there: another route, see the R.1 report.)
     */
    private fun demoPlaying() {
        begin(SeatOptions(simple = false))
        tap("launch_new")
        tap("start_empty")
        waitFor("« Simple ou Pro ? »") { centerOf("mode_card_pro") != null }
        tap("mode_card_pro")
        waitFor("the project") { centerOf("top_projects") != null && centerOf("new_project") == null }
        tap("top_projects")
        tap("project_new")
        waitFor("« Nouveau projet »") { centerOf("new_project") != null }
        tap("start_others")
        tap("demo_play_0")
        waitFor("the demo heard") { demoHeard() }
    }

    /** tel-16 (T5-Fc-31), Benjamin's route: the list left with « Retour », the demo stops (as on his phone). */
    @Test
    fun theDemoStopsWhenTheNewProjectListIsLeft() {
        demoPlaying()
        // R.1 review (G1): « Retour » moves the bench's clock past the demo's end (26 s, a 15 s demo): not heard any more
        // proves nothing. The app must have cut it (its player stopped before the sound's end).
        val cuts = BenchAudioTrack.cutsThrough(STOP_DEMO)
        tap("new_project_back")
        assertTrue("the app stopped the demo as the list was left (not its natural end)", BenchAudioTrack.cutsThrough(STOP_DEMO) > cuts)
        assertFalse("the demo stopped with the list left\n" + screenLines().joinToString("\n"), demoHeard())
    }

    /**
     * T5-Fc-31, the seat's own route (F c #29-#32): a demo playing, « Le beat de départ » touched; the « Simple ou Pro ? »
     * step takes the list's place, so the list is left and the demo stops there (lot F25, DIALOG-31, 28c2b859d), not
     * only once a mode is chosen. Replaces theDemoGoesOnUnderTheModeStepUntilAModeIsChosen (lot P13-R), which kept the
     * demo playing under the step.
     */
    @Test
    fun theDemoStopsAtTheModeStepAsTheListIsLeft() {
        demoPlaying()
        // Tour 5, chantier 5 (Benjamin's answer 3A): a mode chosen once, a new song no longer asks it. The step is still
        // there on a phone where none was chosen yet (a project from before 2026-10-29): that phone's route.
        androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
            .getSharedPreferences("project_modes", 0).edit().remove("last").commit()
        // R.1 review (G1): the page's own stop counted, not the demo's natural end.
        val cuts = BenchAudioTrack.cutsThrough(STOP_DEMO)
        tap("starter_starter")
        waitFor("« Simple ou Pro ? »") { centerOf("mode_card_simple") != null }
        assertTrue("the app stopped the demo as the list was left for the mode step (DIALOG-31)", BenchAudioTrack.cutsThrough(STOP_DEMO) > cuts)
        assertFalse("the demo stopped under the mode step\n" + screenLines().joinToString("\n"), demoHeard())
        tap("mode_card_simple")
        assertFalse("the demo stays stopped once a mode is chosen\n" + screenLines().joinToString("\n"), demoHeard())
    }

    private companion object {
        /** The library's stop of a demo, called by « Nouveau projet » as it goes (NewProjectPage's DisposableEffect). */
        const val STOP_DEMO = "stopDemoPreview"
        const val SILENT = "rien ne joue"
    }

    /*
     * Tour 18, wave 1 (seats Ee #71, Fe #13, Hf #37, Ie #45 and #93, Ce #41): « Son : rien ne joue. » after a touch that did
     * play a sound: a library sound of a fifth of a second is over before the screen is taken, and the Guide's comparison
     * (« Sans / Avec ») was no source of the sound line at all. That the app plays: V26LibraryPreviewPlaysTest, without the bench.
     */

    private fun silentPhone() {
        begin()
        act("attends 0.5")
        val before = act("attends 0.5")
        assertTrue("silent before the touch: $before", SILENT in before)
    }

    @Test
    fun aShortLibrarySoundIsHeardOnceOver() {
        silentPhone()
        onApp { s -> s.onActivity { ViewModelProvider(it)[SoundLibraryViewModel::class.java].preview(SoundRef.Kit(0)) } }
        // The sound is made on another thread: the seat's next screens, a few at most.
        val screens = (0 until 20).map { act("attends 1") }
        val told = screens.filter { SILENT !in it }
        assertTrue("the library's sound is never heard: ${screens.distinct()}", told.isNotEmpty())
        assertTrue("said as the library's: $told", told.all { "bibliothèque" in it })
        assertTrue("told on its screen only, not on the next ones: $screens", told.size <= 2 && SILENT in screens.last())
    }

    @Test
    fun aComparisonIsHeardWhileItPlaysThenOnceOver() {
        silentPhone()
        val player = PcmListenPlayer()
        onApp { s -> s.onActivity { assertTrue(player.play(Pcm(FloatArray(2 * 8 * 48_000), 2, 48_000)) {}) } }
        val during = act("attends 1")
        assertTrue("the comparison plays: $during", "une écoute joue" in during)
        val end = act("attends 12")
        assertTrue("it ended since the screen before: $end", "a joué" in end)
        assertTrue("then nothing", SILENT in act("attends 1"))
    }

    @Test
    fun aSoundCutByTheAppIsNoLongerPlaying() {
        silentPhone()
        val player = PcmListenPlayer()
        onApp { s -> s.onActivity { player.play(Pcm(FloatArray(2 * 8 * 48_000), 2, 48_000)) {} } }
        act("attends 1")
        onApp { s -> s.onActivity { player.stop() } }
        act("attends 0.2")
        val after = act("attends 0.2")
        assertFalse("stopped: $after", "une écoute joue" in after)
    }
}
