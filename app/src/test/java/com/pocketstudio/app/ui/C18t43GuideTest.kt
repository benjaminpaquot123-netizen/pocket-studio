package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideLibrary
import com.pocketstudio.model.guide.GuideStatus
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-43 (V1-063, V1-169): where the Guide sends, the page under its bubble stays free, and a closed sheet leaves me where I was. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class C18t43GuideTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun end() = h.finish()

    /** A song of [id] whose Guide has one card left: [card]. */
    private fun startOn(id: String, card: String) {
        val style = StarterWizard.style(id)!!
        val p: Project = StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
        val ids = GuideLibrary.forProject(p).cards.map { it.id }.filter { it != card }
        val guide = ids.fold(p.guide) { g, c -> g.withStatus(c, GuideStatus.DONE, System.currentTimeMillis(), "keep") }
        h.start(simple = true) { session.edit { p.copy(guide = guide, audioTracks = listOf(AudioTrack(0, "Voix"))) } }
        assertTrue("the Guide is ready on $card", shell.reached(60_000) { h.vm.guide.ui.value.next?.id == card })
        shell.idle(600)
    }

    private fun inside(n: SemanticsNode, tag: String): Boolean = generateSequence(n) { it.parent }.any { Tour6Shell.tagOf(it) == tag }

    private fun openCard(card: String) {
        if (!shell.has("guide_panel")) shell.tap("guide_bar")
        assertTrue("the card $card", shell.reached(5_000) { shell.has("guide_card_$card") })
    }

    /** Whole on the screen, big enough for a finger (a button scrolled away is still in the tree, with no size left). */
    private fun inView(tag: String): Boolean = shell.bounds(tag)?.let { it.width > 0f && it.height >= 40f * compose.activity.resources.displayMetrics.density } == true

    /** V1-063. */
    @Test
    fun theBubbleLeavesTheMicrophonesButtonsFree() {
        startOn("uk_garage", "arr.yours")
        openCard("arr.yours")
        shell.tap("guide_open_voice")
        assertTrue("the bubble shows", shell.reached(5_000) { shell.has("guide_spot") })
        shell.idle(1_500)
        val bubble = shell.bounds("guide_spot")!!.deflate(1f)
        val under = shell.touchables().filter { it.boundsInRoot.width > 0f && it.boundsInRoot.height > 0f && !inside(it, "guide_spot") && it.boundsInRoot.overlaps(bubble) }
        assertEquals("under the bubble $bubble", emptyList<String>(), under.map(Tour6Shell::name))
        assertTrue("« Enregistrer » is on the screen: ${shell.bounds("audio_record_0")}", inView("audio_record_0"))
        assertTrue("« Fichier son » is on the screen: ${shell.bounds("audio_import_0")}", inView("audio_import_0"))
    }

    /** The bubble has its place in the page: gone by the clock, it moved the keys under the finger. It goes with the page. */
    @Test
    fun theBubbleWaitsForMeAndGoesWithThePage() {
        startOn("uk_garage", "arr.yours")
        openCard("arr.yours")
        shell.tap("guide_open_voice")
        assertTrue("the bubble shows", shell.reached(5_000) { shell.has("guide_spot") })
        assertTrue("the control is lit at first", shell.has("guide_veil"))
        shell.idle(12_000)
        assertTrue("the bubble left by itself, the page moved", shell.has("guide_spot"))
        assertTrue("the screen stays in the dark while I work", !shell.has("guide_veil"))
        shell.tap("tab_simple_Clavier")
        assertTrue("the bubble stays over another page", shell.reached(3_000) { !shell.has("guide_spot") })
    }

    /** V1-169. */
    @Test
    fun closingAPadsSheetLeavesMeInTheKeys() {
        startOn("uk_garage", "sound.kick")
        shell.tap("tab_simple_Clavier")
        shell.idle(600)
        assertTrue(shell.has("mode_keyboard"))
        openCard("sound.kick")
        shell.tap("guide_open_other")
        assertTrue("the pad's sheet", shell.reached(10_000) { shell.has("pad_sheet") })
        shell.idle(600)
        compose.runOnIdle { org.robolectric.shadows.ShadowDialog.getLatestDialog()!!.let { @Suppress("DEPRECATION") it.onBackPressed() } }
        assertTrue("the sheet closes", shell.reached(5_000) { !shell.has("pad_sheet") })
        shell.idle(600)
        assertTrue("I am no longer in the keys", shell.has("mode_keyboard"))
    }
}
