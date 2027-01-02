package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertEquals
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
 * EC17 (tour 6, t6-ec17-un-bout-courbe: pt-BR, Mode simples, phone at 200 %): « Après la séparation d'une chanson, sa
 * carte propose « Découper ce que je veux » ; ce bouton (ou la rangée du pouce « Cortar o que eu quiser » vers laquelle
 * il renvoie) est à l'écran ou s'atteint en défilant, même à 200 %. » Under the app's bars the page is short at 200 %:
 * the thumb row went to the page's end, under the cards, and the card had given it its button (F53-C, cutAtThumb),
 * keeping only the line that says what it does; the first « cut_song_* » was that line, nothing to touch.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
@com.pocketstudio.app.GardeTransverse
class Ec17ThumbRowAfterSeparationTest : HumanTester("ec17-thumb-row") {
    // The download and the separation twice as fast (the test stays short); waited for on the real state.
    override val remixTimeScale = 0.5

    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun screen() = "\n" + screenLines().joinToString("\n")

    /** The replay's « touche <tag> »: its list scrolled to it first, then its middle as drawn. */
    private fun touch(tag: String) {
        runCatching { compose.onAllNodes(hasTestTag(tag))[0].performScrollTo() }
        act("attends 1")
        val at = centerOf(tag)
        assertNotNull("nothing to touch: $tag" + screen(), at)
        act("touche ${at!!.first} ${at.second}")
    }

    @Test
    fun theSongsCardOffersItsCutAt200() {
        begin(SeatOptions(lang = Lang.PT_BR, device = "phone", font = 200, simple = true))
        // The replay's way in: the welcome's Remix, Mode simples, the model, the phone's picker gives the song.
        touch("scroll_hint")
        touch("welcome_remix")
        touch("mode_card_simple")
        touch("remix_download_thumb")
        touch("remix_model_ask_ok")
        val until = System.currentTimeMillis() + 300_000
        while (SeparationJob.state.value.busy || SeparationJob.state.value == SeparationState.Idle) {
            assertTrue("the separation never ended (${SeparationJob.state.value})", System.currentTimeMillis() < until)
            act("attends 1")
        }
        act("attends 1")
        val set = (SeparationJob.state.value as? SeparationState.Done)?.set
        assertNotNull("${SeparationJob.state.value}", set)

        // « touche cut_song_* » as the bench reads it: the first of the family is the card's button, one to touch.
        val family = SemanticsMatcher("cut_song_*") { it.config.getOrElseNullable(SemanticsProperties.TestTag) { null }?.startsWith("cut_song_") == true }
        val first = compose.onAllNodes(family).fetchSemanticsNodes().firstOrNull()
        assertNotNull("no « cut_song_* »" + screen(), first)
        assertEquals(
            "the song's card has no « Cortar o que eu quiser » of its own (only its line), the thumb row out of sight" + screen(),
            "cut_song_${set!!.id}", first!!.config.getOrElseNullable(SemanticsProperties.TestTag) { null },
        )
        assertTrue("the card's « Cortar o que eu quiser » cannot be touched", first.config.contains(SemanticsActions.OnClick))
        // One « Cortar o que eu quiser » for the song on the page: the thumb row at the page's end does not repeat it.
        assertEquals("two « cut_song_${set.id} » on the page" + screen(), 1, compose.onAllNodes(hasTestTag("cut_song_${set.id}")).fetchSemanticsNodes().size)
        // Reached by scrolling the page, whole above the Guide's bar, and touched: the cut screen opens.
        touch("cut_song_${set.id}")
        val open = System.currentTimeMillis() + 60_000
        while (centerOfText("Pince para ampliar", substring = true) == null) {
            assertTrue("« Pince para ampliar » never came" + screen(), System.currentTimeMillis() < open)
            act("attends 0.5")
        }
    }
}
