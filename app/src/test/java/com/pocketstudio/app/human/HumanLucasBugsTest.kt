package com.pocketstudio.app.human

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.export.FlacEncoder
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.oneMore
import com.pocketstudio.app.ui.DoubleTouchGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * The bugs Lucas (run 3, seat c: 17, in a hurry, touches everything) found outside the tutorial,
 * walked with his gestures on the « testeur humain » bench: touches on the screen's pixels as he
 * saw them in screen-N.png. Lot « tuto 5 », É4.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class HumanLucasBugsTest : HumanTester("lucas-bugs") {
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @Before
    fun notOnTheBench() {
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        DoubleTouchGuard.reset()
    }

    private fun tap(where: Pair<Float, Float>?, what: String): String {
        assertNotNull("nothing to touch: $what", where)
        return act("touche ${where!!.first} ${where.second}")
    }

    /** Looks again until [done]; what the app does in the background takes longer under load. */
    private fun waitFor(what: String, seconds: Int = 60, done: () -> Boolean) {
        val until = System.currentTimeMillis() + seconds * 1_000L
        while (!done()) {
            assertTrue("$what never came\n" + screenLines().joinToString("\n"), System.currentTimeMillis() < until)
            act("attends 0.5")
        }
    }

    /**
     * Brings the node tagged [tag] into the screen's middle part (a swipe at a time, at [x]: the
     * screen's edge by default, the middle for a list whose edge does not scroll), then its middle.
     */
    private fun reach(tag: String, x: Float = 10f): Pair<Float, Float> {
        repeat(10) {
            val at = centerOf(tag) ?: error("no $tag")
            if (at.second in 320f..(screenHeight - 360f)) return at
            val dy = (at.second - screenHeight / 2f).coerceIn(-400f, 400f)
            act("glisse $x ${screenHeight / 2f + dy / 2} $x ${screenHeight / 2f - dy / 2}")
        }
        return centerOf(tag)!!
    }

    /** Home › « Fais-moi un morceau » › Bass music › Jump up DnB › « Choisir ce style » (c/1-5). */
    private fun wizardOnJumpUp() {
        tap(centerOfText("Fais-moi un morceau", substring = true), "the big orange button")
        // « Simple ou Pro ? » (owner, 2026-10-29): Simple, as a first launch suggests.
        tap(centerOf("mode_card_simple"), "Simple")
        tap(centerOfText("Bass music", substring = true), "Bass music")
        tap(centerOfText("Jump up DnB", substring = true), "the Jump up card")
        tap(centerOfText("Choisir ce style", substring = true), "Choisir ce style")
        assertNotNull("the assistant is not on its steps", centerOf("wizard_next"))
    }

    /**
     * c/41-45: « Quitter sans créer le morceau ? » › « Quitter » left him in the assistant. The
     * dialog is centred: the bench drew it there (screen-41.png, « Quitter » at 497, 746) but took
     * its touches as if it were at the screen's top, so his touch fell beside it and only closed it.
     */
    @Test
    fun quitterQuitsTheAssistantWhereTheScreenShowsIt() {
        begin()
        wizardOnJumpUp()
        tap(centerOf("wizard_next"), "Suivant")
        // The X (545, 47 on his screen), then « Quitter » where his screen showed it.
        act("touche 545 47")
        val quit = centerOfText("Quitter")
        assertNotNull("no « Quitter »", quit)
        assertEquals("« Quitter » is not where screen-41.png shows it", 746f, quit!!.second, 12f)
        act("touche 497 746")
        assertNull("still in the assistant", centerOf("wizard"))
    }

    /** c/72-77: « Revoir le guide des premiers pas »: « Suivant » and « Passer » did nothing (the same centred window). */
    @Test
    fun theWelcomeGuideAnswersSuivantAndPasser() {
        begin()
        tap(centerOfText("Partir de zéro"), "Partir de zéro")
        tap(centerOf("mode_card_simple"), "Simple")
        act("attends 2")
        // ⋮ › « Aide et premiers pas » › « Revoir le guide des premiers pas ».
        // MISC-07: one ⋮ per screen; in Simple mode it is the thumb's bar's.
        val more = compose.oneMore()
        tap(centerOf(more), "the ⋮ ($more)")
        tap(centerOf("tool_Aide"), "Aide et premiers pas")
        tap(reach("help_guide"), "Revoir le guide des premiers pas")
        assertNotNull("no welcome guide", centerOfText("Bienvenue dans BenStudio"))
        tap(centerOf("guide_next"), "Suivant")
        assertNull("« Suivant » did not turn the page", centerOfText("Bienvenue dans BenStudio"))
        tap(centerOf("guide_skip"), "Passer")
        assertNull("« Passer » did not close it", centerOf("guide"))
    }

    /** c/215-221: ⋮ of a part › « Insérer après » › a part: the window closed, nothing was inserted. */
    @Test
    fun insererApresInsertsThePartPicked() {
        begin()
        tap(centerOfText("Partir de zéro"), "Partir de zéro")
        tap(centerOf("mode_card_simple"), "Simple")
        act("attends 2")
        // Three parts A, B, C in the song, as the tutorial's chapter 10 makes them.
        val vm = rhythm()!!
        vm.toggleHit(0, 0)
        vm.newScene()
        vm.toggleHit(0, 4)
        vm.newScene()
        vm.toggleHit(0, 8)
        while (project()!!.song.size < 3) vm.addSongPart(project()!!.song.size)
        act("attends 1")
        val before = project()!!.song.map { it.scene }
        assertEquals(3, before.size)
        if (centerOf("part_menu_1") == null) tap(centerOf("tab_simple_Morceau"), "the Mon morceau tab")
        tap(reach("part_menu_1"), "⋮ of part 2")
        // The sheet scrolls: « Insérer après » is in its last row, below the screen's edge on a phone (C5, C6 made it longer).
        tap(reach("part_insert_1", x = 300f), "Insérer après")
        tap(centerOf("pick_scene_2") ?: centerOf("tl_pick_2"), "C")
        assertEquals("nothing inserted", before.take(2) + 2 + before.drop(2), project()!!.song.map { it.scene })
    }

    /**
     * The emulator's JourneyTest (Journey.openPartSheet, Structure › Parties › ⋮) on a piece of a folded part: a
     * « Drop » then its « Drop 2 » show as one row (C4), the sheet of the second piece still opens.
     */
    @Test
    fun theJourneyOpensTheSheetOfAPieceOfAFoldedPart() {
        begin()
        tap(centerOfText("Partir de zéro"), "Partir de zéro")
        tap(centerOf("mode_card_pro"), "Pro")
        act("attends 2")
        val vm = rhythm()!!
        vm.toggleHit(0, 0)
        vm.newScene()
        vm.toggleHit(0, 4)
        vm.renameScene(0, "Drop")
        vm.renameScene(1, "Drop 2")
        while (project()!!.song.size < 2) vm.addSongPart(project()!!.song.size)
        act("attends 1")
        assertEquals(listOf(0, 1), project()!!.song.map { it.scene })
        val j = com.pocketstudio.app.journey.Journey(compose)
        j.tap("tab_Structure")
        j.openPartSheet(1)
        assertTrue("the sheet of part 2", j.exists("part_sheet"))
    }

    /**
     * c/115-118: two quick touches on « Créer la piste Basse »: the first opened the Clavier, the
     * second fell on its grid and wrote a stray note (screen-118.png; without the guard, this test
     * shows the same note). As the bench plays them: one after the other, at the same place.
     */
    @After
    fun kitOfferBack() {
        com.pocketstudio.app.tuto.TutoTestHooks.kitOffer = true
    }

    @Test
    fun aDoubleTapOnCreerLaPisteBasseWritesNoNote() {
        // His run had no style kit to offer: the card (TutoKitTest's) would come over the grid whenever the catalogue answers.
        com.pocketstudio.app.tuto.TutoTestHooks.kitOffer = false
        begin()
        tap(centerOfText("J'apprends"), "J'apprends")
        // Simple: the tutorial's Facile level, not asked again.
        tap(centerOf("mode_card_simple"), "Simple")
        // 37 styles to learn now: Jump up further down the list, brought into view as he would.
        tap(reach("tuto_style_jump_up", x = app.resources.displayMetrics.widthPixels / 2f), "Jump up")
        act("attends 4")
        // Chapter 5, « La basse », from the tutorial's list of chapters.
        tap(centerOf("tuto_chapters"), "the chapters")
        tap(centerOfText("La basse", substring = true), "La basse")
        act("attends 1")
        repeat(3) { if (centerOf("tuto_need") == null) tap(centerOf("tuto_next"), "Suivant") }
        val need = centerOf("tuto_need")
        assertNotNull("no « Créer la piste Basse »", centerOfText("Créer la piste Basse", substring = true))
        assertNotNull("no « Créer la piste Basse »", need)
        // His two touches, at the button's place: a double tap (two « touche » in a row are a second apart on the bench).
        act("double-touche ${need!!.first} ${need.second}")
        assertEquals("a stray note under the second touch", 0, notes())
        // A touch there later is the user's own: it reaches the grid.
        act("attends 2")
        act("touche ${need.first} ${need.second}")
        assertEquals("a later touch on the grid wrote nothing", 1, notes())
    }

    /**
     * c/19-40 (and Sarah, run3r/e/12-33): the « Drum & bass » pack downloaded, « Créer le morceau »
     * and « Créer tout de suite avec les choix conseillés » did nothing, an error hidden under the
     * step. Its sounds are damaged here (since audit ultra tour 0 the bench reads a real FLAC as a
     * phone does, [BenchFlac]): each of them is unreadable. The song is made all the same, those
     * lines on the built-in sounds, and the new project says so in plain words.
     */
    @Test
    fun anUnreadablePackSoundGivesWayToTheBuiltInOne() {
        val files = installDrumAndBassPack(damaged = true)
        // A damaged pack sound cannot be read: what Lucas and Sarah hit (on the bench of then, every FLAC).
        assertTrue(runCatching { AudioDecoder.decode(app, Uri.fromFile(File(File(PackStore.dir(app), "dnb"), files.first()))) }.isFailure)
        begin()
        wizardOnJumpUp()
        tap(centerOf("wizard_next"), "Suivant")
        tap(centerOf("wizard_create_now"), "Créer tout de suite avec les choix conseillés")
        act("attends 3")
        assertNull("still in the assistant", centerOf("wizard"))
        val p = project()!!
        assertEquals("Jump up DnB", p.name)
        assertEquals(174.0, p.tempoBpm, 0.01)
        // Said on the new project, at once.
        val said = centerOfText("n'a pas pu être lu", substring = true) ?: centerOfText("n'ont pas pu être lus", substring = true)
        assertNotNull("nothing said about the pack", said)
        assertNotNull(centerOfText("Drum & bass", substring = true))
        // Audit ultra tour 0 (seat a: « Roland TR-909, Roland Juno-106 · Roland Juno-106 »): each pack named once.
        assertNull(centerOfText("Drum & bass · Drum & bass", substring = true))
        tap(centerOfText("Compris"), "Compris")
        assertNull(centerOfText("n'ont pas pu être lus", substring = true))
    }

    /** The notes of the project's instrument tracks (the first one's and the added ones'). */
    private fun notes(): Int = project()!!.let { p -> p.synthNotes.notes.size + p.tracks.sumOf { it.notes.notes.size } }

    /**
     * Audit ultra tour 0 (seat a: « Des sons du pack… n'ont pas pu être lus » after a download): a pack's real FLAC
     * sounds are read on the bench as on a phone, and the song is made with them.
     */
    @Test
    fun aDownloadedPacksSoundsAreRead() {
        installDrumAndBassPack()
        begin()
        wizardOnJumpUp()
        tap(centerOf("wizard_next"), "Suivant")
        tap(centerOf("wizard_create_now"), "Créer tout de suite avec les choix conseillés")
        act("attends 3")
        assertNull("still in the assistant", centerOf("wizard"))
        assertNull(screenLines().joinToString("\n"), centerOfText("pas pu être lu", substring = true))
        assertEquals("Jump up DnB", project()!!.name)
    }

    /**
     * Audit ultra tour 0 (seat a: « Des sons du pack « Roland TR-909, Roland Juno-106 · Roland Juno-106 » n'ont pas pu
     * être lus »): a part's pack sound is named « Basse 1 · Roland Juno-106 », and the pack was added again: each pack
     * is named once. Since the November sound choices (recipe sources moved to the sel_* selection packs), boom bap no
     * longer takes its bass from its own pack, so the message cites the drum sounds it still reads there (Kick 1).
     */
    @Test
    fun aPackIsNamedOnceWhenItsSoundsCannotBeRead() {
        installDrumAndBassPack(damaged = true, id = "boom_bap", name = "Boom bap", family = "Hip-hop")
        begin()
        tap(centerOfText("Fais-moi un morceau", substring = true), "the big orange button")
        tap(centerOf("mode_card_simple"), "Simple")
        tap(reach("wizard_family_Hip-hop"), "Hip-hop")
        tap(reach("wizard_style_boom_bap"), "the Boom bap card")
        tap(reach("wizard_style_choose_boom_bap"), "Choisir ce style")
        tap(reach("wizard_create_now"), "Créer tout de suite avec les choix conseillés")
        waitFor("« pas pu être lu »") { screenLines().any { "pas pu être lu" in it } }
        // The message alone: until the song is saved, the top bar says « Boom bap » too.
        val said = screenLines().filter { "pas pu être lu" in it }.joinToString("\n")
        assertTrue(said, "Kick 1" in said)
        assertEquals(said, 1, said.split("« Boom bap »").size - 1)
        assertTrue(said, "Boom bap · Boom bap" !in said)
    }

    /** A « Drum & bass » pack (id dnb) as downloaded: its pack.json and real FLAC files ([damaged]: no FLAC any more). */
    private fun installDrumAndBassPack(damaged: Boolean = false, id: String = "dnb", name: String = "Drum & bass", family: String = "Bass music"): List<String> {
        val dir = File(PackStore.dir(app), id).apply { deleteRecursively(); mkdirs() }
        val kinds = listOf("kick", "snare", "clap", "hat", "perc", "bass")
        val files = kinds.flatMap { k -> (1..2).map { i -> "$k-$i.flac" } }
        val wav = File(app.cacheDir, "pack-src.wav")
        FloatWav.write(wav, Pcm(FloatArray(2 * 4800) { k -> 0.4f * kotlin.math.sin(k * 0.05f) * (1f - k / 9600f) }, 2, 48_000))
        files.forEach { FlacEncoder.encode(wav, File(dir, it)) }
        if (damaged) files.forEach { f -> java.io.RandomAccessFile(File(dir, f), "rw").use { it.write("XXXX".toByteArray()) } }
        val sounds = files.joinToString(",") { f ->
            val kind = f.substringBefore('-')
            val name = kind.replaceFirstChar { it.uppercase() } + " " + f.substringAfter('-').substringBefore('.')
            """{"file":"$f","kind":"$kind","name":"$name"}"""
        }
        File(dir, "pack.json").writeText("""{"id":"$id","name":"$name","family":"$family","bpm":174.0,"sounds":[$sounds],"version":1}""")
        assertEquals(listOf(id), PackStore.installed(app).map { it.id })
        return files
    }
}
