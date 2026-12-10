package com.pocketstudio.app.coquille

import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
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
 * Lot COQUILLE-3, DIALOG-69: « Quand j'ouvre les réglages d'une piste en Simple, j'y trouve « Renommer » et le nom
 * change vraiment. » In the whole app (BARRE-1 made the sheet's button; AppRoot never passed the rename).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class Coquille3RenameTest : HumanTester("coquille3") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun screen() = screenLines().joinToString("\n")

    private fun tap(tag: String) {
        val at = centerOf(tag)
        assertNotNull("nothing to touch: $tag\n" + screen(), at)
        act("touche ${at!!.first} ${at.second}")
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!done()) {
            assertTrue("$what never came\n" + screen(), System.currentTimeMillis() < until)
            act("attends 0.5")
        }
    }

    @Test
    fun aSimpleTracksSettingsRenameTheTrackForReal() {
        begin(SeatOptions(simple = true))
        compose.onNodeWithTag("welcome_empty").performScrollTo()
        tap("welcome_empty")
        if (centerOf("mode_card_simple") != null) tap("mode_card_simple")
        waitFor("the song's tabs") { centerOf("tab_simple_Morceau") != null }
        tap("tab_simple_Morceau")
        centerOf("guide_later")?.let { act("touche ${it.first} ${it.second}") }
        val synth = project()!!.instrumentTracks.first()
        tap("simple_volume_inst:${synth.id}")
        tap("simple_track_rename")
        compose.onNodeWithTag("simple_track_name_field").performTextReplacement("Ma mélodie")
        tap("simple_track_rename_ok")
        act("attends 0.5")
        assertEquals("the track's new name", "Ma mélodie", project()!!.track(synth.id).name)
    }
}
