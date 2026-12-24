package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideLibrary
import com.pocketstudio.model.guide.GuidePageText
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.guide.GuideStatus
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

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
        shell.idle(12_000)
        assertTrue("the bubble left by itself, the page moved", shell.has("guide_spot"))
        shell.tap("tab_simple_Clavier")
        assertTrue("the bubble stays over another page", shell.reached(3_000) { !shell.has("guide_spot") })
    }

    /** A house song just made, its Guide open on « Enregistre une mélodie ». */
    private fun melodyCard() {
        val style = StarterWizard.style("house")!!
        val song = StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
        h.start(simple = true) { session.edit { GuideStart.begin(song, GuideStart.FIRST, listOf(GuidePageText("Ton morceau", listOf("Intro.")))) } }
        assertTrue("the Guide opens on its first card", shell.reached(30_000) { shell.has("guide_card_start.ready") })
        if (!shell.has("guide_stage_-1") && !shell.has("guide_item_start.melody")) shell.tap("guide_further_toggle")
        if (!shell.has("guide_item_start.melody")) shell.tap("guide_stage_-1")
        shell.tap("guide_item_start.melody")
        assertTrue("the card of the melody", shell.reached(5_000) { shell.has("guide_open_keys") })
    }

    /** The control pointed at is lit, the rest darker, for a look only: the light is back while I work, the bubble still there. */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun theLightComesBackWhileIWork() {
        melodyCard()
        shell.tap("guide_open_keys")
        assertTrue("the bubble shows", shell.reached(5_000) { shell.has("guide_spot") })
        shell.idle(1_500)
        val looking = light()
        shell.idle(12_000)
        val working = light()
        assertTrue("the bubble left by itself", shell.has("guide_spot"))
        shell.tap("guide_spot_close")
        shell.idle(600)
        val plain = light()
        assertTrue("the control was not lit at first: $looking of $plain", looking < plain * 0.8f)
        assertTrue("the screen stays in the dark while I work: $working of $plain", working > plain * 0.95f)
    }

    /** The Guide opened again, its bubble's word is done: the same control asked for a second time is lit again. */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun askedTwiceTheControlIsLitTwice() {
        melodyCard()
        shell.tap("guide_open_keys")
        assertTrue("the bubble shows", shell.reached(5_000) { shell.has("guide_spot") })
        shell.idle(12_000)
        val plain = light()
        shell.tap("guide_bar")
        assertTrue("the Guide is open", shell.reached(5_000) { shell.has("guide_panel") })
        shell.idle(600)
        assertTrue("the bubble still says the Guide waits, the Guide open", !shell.has("guide_spot"))
        if (!shell.has("guide_open_keys")) shell.tap("guide_item_start.melody")
        shell.tap("guide_open_keys")
        assertTrue("the bubble does not show the second time", shell.reached(5_000) { shell.has("guide_spot") })
        shell.idle(1_500)
        val again = light()
        assertTrue("the control is not lit the second time: $again of $plain", again < plain * 0.8f)
    }

    /** The mean light of the top bar, as drawn. */
    private fun light(): Float {
        val px = compose.onRoot().captureToImage().toPixelMap()
        var sum = 0f
        var n = 0
        for (y in 0 until 180 step 4) for (x in 0 until px.width step 4) { sum += px[x, y].luminance(); n++ }
        return sum / n
    }

    /** The pad's sheet over the keys offers the sounds of the packs on the phone, as over the grid. */
    @Test
    fun aPadsSheetOverTheKeysOffersMyPacks() {
        startOn("uk_garage", "sound.kick")
        val pack = java.io.File(com.pocketstudio.app.library.PackStore.dir(h.app), "c18t43").apply { mkdirs() }
        java.io.File(pack, "manifest.json").writeText("""{"id":"c18t43","name":"Pack du test","sounds":[{"file":"a.flac","kind":"kick","name":"Grosse caisse du test"}]}""")
        try {
            shell.tap("tab_simple_Clavier")
            shell.idle(600)
            openCard("sound.kick")
            shell.tap("guide_open_other")
            assertTrue("the pad's sheet", shell.reached(10_000) { shell.has("pad_sheet") })
            val there = shell.reached(10_000) { h.vm.packsOnPhone.value.any { it.id == "c18t43" } }
            assertTrue("my pack is not offered: ${h.vm.packsOnPhone.value.map { it.id }}", there)
        } finally {
            pack.deleteRecursively()
        }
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
