package com.pocketstudio.app.human

import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 10, B9 (lot L5 banc-CI): the window « Les 24 parties sont déjà prises » (all of a project's parts taken, a new one
 * asked for) is part of what the bench reads of the screen, as a person sees it over the project. Tour 9's L12 saw it
 * missing; on this head it is there (the window itself shown, then the song full reached by the menu), and these tests keep it so.
 * « Compris » is a « texte » there: a TextButton has no frame, and the bench writes a word as it is drawn (R1).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class Tour10L5NoticeScreenTest : HumanTester("t10-l5-notice") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    @Test
    fun theAllPartsTakenWindowIsOnTheBenchsScreen() {
        begin(SeatOptions(amenee = AMENEE_SONG))
        amenee(AMENEE_SONG, java.io.File.createTempFile("amenee", ".txt").apply { deleteOnExit() })
        val vm = rhythm() ?: error("no project open")
        val notice = RhythmViewModel::class.java.getDeclaredField("_notice").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (notice.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<String?>).value =
            "Les 24 parties sont déjà prises : vide-en une pour recommencer."
        act("regarde")
        val lines = screenLines()
        assertTrue("the window and its button on the bench's screen:\n" + lines.joinToString("\n"),
            lines.any { "Les 24 parties sont déjà prises" in it } && lines.any { "Compris" in it })
    }

    /** The song full ([com.pocketstudio.model.SongPart.MAX_PARTS] parts) reached as a seat reaches it: « + Nouvelle partie » in the part's menu. */
    @Test
    fun theFullSongWindowReachedByTheMenuIsOnTheBenchsScreen() {
        begin(SeatOptions(amenee = AMENEE_SONG))
        amenee(AMENEE_SONG, java.io.File.createTempFile("amenee", ".txt").apply { deleteOnExit() })
        val vm = rhythm() ?: error("no project open")
        // Review: bounded, a refusal for another reason fails here instead of looping for good.
        repeat(com.pocketstudio.model.SongPart.MAX_PARTS) { if (vm.project.value.song.size < com.pocketstudio.model.SongPart.MAX_PARTS) vm.addSongPart(0) }
        assertEquals("the song full", com.pocketstudio.model.SongPart.MAX_PARTS, vm.project.value.song.size)
        act("regarde")
        val title = centerOfText("Partie : A") ?: error("no part header:\n" + screenLines().joinToString("\n"))
        val opened = act("touche ${title.first.toInt()} ${title.second.toInt()}")
        val new = centerOf("part_new") ?: error("no « + Nouvelle partie »:\n" + screenLines().joinToString("\n"))
        act("touche ${new.first.toInt()} ${new.second.toInt()}")
        val lines = screenLines()
        assertTrue("the window on the bench's screen ($opened):\n" + lines.joinToString("\n"),
            lines.any { "a déjà ${com.pocketstudio.model.SongPart.MAX_PARTS} parties" in it } && lines.any { "Compris" in it })
    }
}
