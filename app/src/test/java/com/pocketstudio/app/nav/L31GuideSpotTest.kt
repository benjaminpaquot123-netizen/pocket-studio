package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.human.ScreenText
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * L31-GUIDE-1. The Guide's « Ouvrir le clavier » (card « Enregistre une mélodie ») lights « ● Enregistrer ma mélodie » and
 * shows its bubble « Le réglage est ici. Le Guide t'attend dans sa barre, en bas. »:
 * - TUTOA-46 (tour 3 lotB/b #12, TalkBack): « Quand TalkBack lit la bulle du guide, il me laisse aussi atteindre le bouton et
 *   « Annuler » »: the dimming around the lit control was a full-screen layer, read as a page over the keys; only the bubble was
 *   read. The bubble also sat on the Guide's folded bar it names;
 * - CMA-104 (landscape): « En paysage, la bulle ne me renvoie pas vers une barre Guide qui n'est pas là »: lying down on the
 *   keys' tab the Guide's bar was gone while the bubble sent the user to it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class L31GuideSpotTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() = h.finish()

    /** A house song made by the Guide's start, the Guide open on « Enregistre une mélodie », then « Ouvrir le clavier ». */
    private fun spotTheRecordButton() {
        val style = com.pocketstudio.model.StarterWizard.style("house")!!
        val song = com.pocketstudio.model.StarterWizard.build(
            style, style.lines.associate { it.role to null as com.pocketstudio.model.PadSample? }, style.melody.mood,
            com.pocketstudio.model.StarterWizard.defaultParts(style).associateWith { com.pocketstudio.model.StarterWizard.soundsFor(it, style).first() },
        )
        val made = com.pocketstudio.model.guide.GuideStart.begin(song.copy(name = "House du soir"), com.pocketstudio.model.guide.GuideStart.FIRST,
            listOf(com.pocketstudio.model.guide.GuidePageText("Ton morceau House est prêt", listOf("Intro, Groove, Drop."))))
        h.start(simple = true) { session.edit { made } }
        assertTrue("the Guide opens on its first card", shell.reached(30_000) { shell.has("guide_card_start.ready") })
        if (!shell.has("guide_stage_-1") && !shell.has("guide_item_start.melody")) shell.tap("guide_further_toggle")
        if (!shell.has("guide_item_start.melody")) shell.tap("guide_stage_-1")
        shell.tap("guide_item_start.melody")
        assertTrue("the card « Enregistre une mélodie »", shell.reached(5_000) { shell.has("guide_open_keys") })
        shell.tap("guide_open_keys")
        assertTrue("the bubble shows", shell.reached(5_000) { shell.has("guide_spot") })
        shell.idle(600)
    }

    private fun lines(): List<String> {
        val screen = compose.activity.resources.displayMetrics
        return ScreenText(compose, screen, reads = true, rtl = false).read().lines
    }

    /** TUTOA-46: the bubble, the lit button and the rest of the page are all read; the bubble leaves the bar it names whole. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-xhdpi")
    fun theBubbleLeavesThePageReadable() {
        spotTheRecordButton()
        val read = lines()
        val said = read.joinToString("\n")
        assertTrue("the bubble is read:\n$said", read.any { "Le réglage est ici" in it })
        assertTrue("the lit button is not read with the bubble:\n$said", read.any { "Enregistrer" in it && "Le réglage" !in it })
        assertTrue("the Guide's bar is not read with the bubble:\n$said", read.any { "Guide" in it && "Le réglage" !in it })
        val bubble = shell.bounds("guide_spot")!!
        val bar = shell.bounds("guide_bar")
        assertNotNull("the bubble names the Guide's bar: it is there", bar)
        assertTrue("the bubble $bubble sits on the Guide's bar $bar", !bubble.overlaps(bar!!))
        coversNothing(bar)
        compose.onRoot().captureRoboImage("screenshots/l31-guide/spot_upright.png")
    }

    /** CMA-104: lying down, the bubble sends to a bar that is there, whole. */
    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xhdpi")
    fun lyingDownTheBubbleNamesABarThatIsThere() {
        spotTheRecordButton()
        val bar = shell.bounds("guide_bar")
        assertNotNull("lying down, the bubble says the Guide waits in its bar, and there is none", bar)
        val node = shell.nodes().first { Tour6Shell.tagOf(it) == "guide_bar" }
        assertTrue("the Guide's bar is cut: ${node.boundsInRoot} of ${Tour6Shell.whole(node)}", node.boundsInRoot.height >= Tour6Shell.whole(node).height - 1f)
        assertTrue("the bubble ${shell.bounds("guide_spot")} sits on the Guide's bar $bar", !shell.bounds("guide_spot")!!.overlaps(bar!!))
        coversNothing(bar)
        compose.onRoot().captureRoboImage("screenshots/l31-guide/spot_lying.png")
    }

    /** SEA-43: the Guide's bar hides no tab and no key of the keyboard (its bottom row). */
    private fun coversNothing(bar: androidx.compose.ui.geometry.Rect) {
        val hidden = shell.nodes().filter { n ->
            val t = Tour6Shell.tagOf(n) ?: return@filter false
            (t.startsWith("tab_") || t == "notes_keyboard") && n.boundsInRoot.height > 0f && n.boundsInRoot.overlaps(bar) &&
                n.boundsInRoot.intersect(bar).let { it.width > 1f && it.height > 1f }
        }.map { "${Tour6Shell.tagOf(it)} ${it.boundsInRoot}" }
        assertTrue("the Guide's bar $bar covers: $hidden", hidden.isEmpty())
    }
}
