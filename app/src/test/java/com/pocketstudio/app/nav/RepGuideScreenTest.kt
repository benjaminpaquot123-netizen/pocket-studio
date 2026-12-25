package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.learn.SpotChecks
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuidePageText
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-GUIDE, the Guide on an upright phone:
 * - T12-20: « Quand le guide me dit de toucher une partie, la partie est à l'écran et entourée (arabe, Mode simple, téléphone). »
 * - REV-L1037: « « C'est fait » puis « Annuler » : la coche s'enlève, ou l'écran dit que cela ne s'annule pas. »
 * - REV-L1042: « la 3e option, « La fiche de la piste » et « Voir les couches » se trouvent sans chercher sous le pli. »
 * - T12-21: « Après « Continuer » dans le guide, l'ancien bandeau « Fait » ne revient pas (allemand). »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepGuideScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() {
        SpotChecks.log = null
        h.finish()
    }

    private fun made(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
    }

    private fun shot(name: String) = compose.onRoot().captureRoboImage("screenshots/rep-guide/$name.png")

    /** The Guide's first cards on a house song just made, the panel open. */
    private fun firstCards(lang: Lang) {
        val song = GuideStart.begin(made("house").copy(name = "House"), GuideStart.FIRST, listOf(
            GuidePageText("Un", listOf("Intro.")), GuidePageText("Deux", listOf("Drop.")), GuidePageText("Trois", listOf("Outro.")),
        ))
        h.start(simple = true, lang = lang) { session.edit { song } }
        assertTrue("the Guide opens on its first card", shell.reached(30_000) { shell.has("guide_card_start.ready") })
    }

    /** Card [id] of stage [stage], picked in « Le reste ». */
    private fun card(stage: Int, id: String) {
        if (!shell.has("guide_stage_$stage") && !shell.has("guide_item_$id")) shell.tap("guide_further_toggle")
        if (!shell.has("guide_item_$id")) shell.tap("guide_stage_$stage")
        shell.tap("guide_item_$id")
        assertTrue("the card $id", shell.reached(5_000) { shell.has("guide_card_$id") })
        shell.idle(600)
    }

    /** The course's cards on a [style] song, the panel open. */
    private fun course(style: String, lang: Lang = Lang.FR, simple: Boolean = true) {
        h.start(simple = simple, lang = lang) { session.edit { GuideActions.withBaseline(made(style)) } }
        h.awaitGuide()
        assertTrue("the Guide has read the song", shell.reached(30_000) { h.vm.guide.ui.value.let { !it.loading && it.next != null } })
        if (!shell.has("guide_panel")) shell.tap("guide_bar")
        assertTrue("the panel", shell.reached(5_000) { shell.has("guide_panel") })
        shell.idle(600)
    }

    // --- T12-20 ---------------------------------------------------------------------------------------

    private fun thePartIsLit(lang: Lang, shotName: String) {
        firstCards(lang)
        card(-1, "start.arrange")
        val log = mutableListOf<Pair<List<String>, String?>>()
        SpotChecks.log = log
        shell.tap("guide_open_parts")
        assertTrue("the bubble shows", shell.reached(5_000) { shell.has("guide_spot") })
        shell.idle(1_500)
        shot(shotName)
        // What the overlay rings: the first of the Guide's targets the page has (a part folded in its section's line has none).
        val wanted = log.lastOrNull()?.first ?: throw AssertionError("the Guide looked for nothing")
        val rung = wanted.firstOrNull { shell.has(it) }
        assertTrue("« touche une partie » rings « $rung », not a part", rung != null && rung.startsWith("part_play_"))
        val part = shell.nodes().first { Tour6Shell.tagOf(it) == rung }
        val whole = Tour6Shell.whole(part)
        assertEquals("the part is cut", whole, part.boundsInRoot)
        val root = shell.nodes().first().boundsInRoot
        assertTrue("the part $whole is off the screen $root", whole.top >= root.top && whole.bottom <= root.bottom && whole.left >= root.left && whole.right <= root.right)
        for (over in listOf("guide_spot", "guide_bar", "thumb_bar")) {
            val b: Rect = shell.bounds(over) ?: continue
            assertFalse("$over $b is over the part $whole", b.overlaps(whole))
        }
        assertEquals("the part rung cannot be seen", null, log.last().second)
        assertTrue("no ring over the page", shell.has("mission_overlay"))
    }

    @Test
    fun inArabicThePartToTouchIsOnScreenAndLit() = thePartIsLit(Lang.AR, "part_ar")

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun onASmallPhoneToo() = thePartIsLit(Lang.AR, "part_ar_small")

    // --- REV-L1037 ------------------------------------------------------------------------------------

    @Test
    fun undoBesideItIsDoneTakesTheTickOff() {
        course("jump_up")
        card(3, "fx.sidechain")
        val option = "guide_option_keep"
        fun status() = h.vm.project.value.guide.statusOf("fx.sidechain")
        assertEquals(GuideStatus.TODO, status())
        shell.tap(option)
        assertTrue("« C'est fait » is said", shell.reached(10_000) { shell.has("done_bar") })
        assertTrue(shell.textOf("done_text"), "C'est fait" in shell.textOf("done_text"))
        assertEquals(GuideStatus.DONE, status())
        shell.tap("done_undo")
        assertTrue("« Annuler » leaves the card ticked", shell.reached(10_000) { status() == GuideStatus.TODO })
        assertTrue("the panel still shows it ticked", shell.reached(10_000) { h.vm.guide.ui.value.cards["fx.sidechain"]?.status == GuideStatus.TODO })
        if (!shell.has("guide_card_fx.sidechain")) card(3, "fx.sidechain")
        assertFalse("« Annuler mon choix » still offered", shell.has("guide_undo"))
        assertTrue("the option can be chosen again", shell.has(option))
    }

    // --- REV-L1042 ------------------------------------------------------------------------------------

    /** Seen whole in the panel, over « ↓ La suite » when it shows. */
    private fun seen(tag: String): Boolean {
        val node = shell.nodes().firstOrNull { Tour6Shell.tagOf(it) == tag } ?: return false
        val whole = Tour6Shell.whole(node)
        val panel = shell.bounds("guide_panel")!!
        val floor = shell.bounds("guide_more_below")?.top ?: panel.bottom
        return node.boundsInRoot.height >= whole.height - 1f && whole.top >= panel.top - 1f && whole.bottom <= floor + 1f
    }

    /**
     * [tags] of card [id] are found without searching: in view as it opens, or a line in view says where the card's
     * choices are (« ↓ Les choix »; « ↓ La suite » once the page above is at its end), and [touches] touches at most of
     * that line show them all, the first touch the card's first choice.
     */
    private fun foundWithoutSearching(id: String, stage: Int, tags: List<String>, simple: Boolean, touches: Int = 3) {
        course("jump_up", simple = simple)
        card(stage, id)
        shot("fold_${id}_$simple")
        val found = tags.filter { seen(it) }.toMutableSet()
        val steps = mutableListOf("at once $found")
        for (n in 1..touches) {
            if (found.containsAll(tags)) break
            val sign = if (shell.has("guide_card_below")) "guide_card_below" else "guide_more_below"
            assertTrue("${tags - found} under the fold, and nothing says the card goes on ($steps)", shell.has(sign))
            shell.tap(sign)
            shell.idle(800)
            shot("fold_${id}_${simple}_$n")
            tags.filterTo(found) { seen(it) }
            steps += "$sign $n: $found"
            if (n == 1) assertTrue("the first touch of $sign does not show the first choice ($steps)", tags.first() in found)
        }
        println("REV-L1042 $id simple=$simple: $steps")
        assertTrue("${tags - found} still not seen after $touches touches: $steps", found.containsAll(tags))
    }

    @Test
    fun theThirdOptionAndTheTracksSheetAreFound() =
        foundWithoutSearching("fx.sidechain", 3, listOf("guide_option_keep", "guide_option_light", "guide_option_pump", "guide_sheet"), simple = true)

    @Test
    fun theLayersAreFound() =
        foundWithoutSearching("layers.bass", 2, listOf("guide_option_keep", "guide_open_layers", "guide_sheet"), simple = true)

    @Test
    fun theThirdOptionAndTheTracksSheetAreFoundInTheFullApp() =
        foundWithoutSearching("fx.sidechain", 3, listOf("guide_option_keep", "guide_option_light", "guide_option_pump", "guide_sheet"), simple = false)

    /** Both lines stay whole and apart, and « ↓ La suite » still shows the page's rest first (T12-19). */
    @Test
    fun thePagesRestAndTheCardsChoicesHaveEachTheirLine() {
        course("jump_up")
        card(3, "fx.sidechain")
        assertTrue("the page and the card both go on: both lines", shell.has("guide_more_below") && shell.has("guide_card_below"))
        val panel = shell.bounds("guide_panel")!!
        val page = shell.bounds("guide_more_below")!!
        val card = shell.bounds("guide_card_below")!!
        for (b in listOf(page, card)) assertTrue("$b out of the panel $panel", b.top >= panel.top && b.bottom <= panel.bottom + 1f && b.left >= panel.left && b.right <= panel.right)
        assertFalse("$page over $card", page.overlaps(card))
        assertTrue(shell.textOf("guide_card_below"), "Les choix" in shell.textOf("guide_card_below"))
        val title = shell.bounds("guide_next_step")
        shell.tap("guide_more_below")
        shell.idle(800)
        assertEquals("« ↓ La suite » moved the card while the page goes on", title, shell.bounds("guide_next_step"))
        // The choices once on their way up, the line no longer says they are below.
        if (shell.has("guide_card_below")) {
            shell.tap("guide_card_below")
            shell.idle(800)
            if (shell.has("guide_card_below")) assertTrue(shell.textOf("guide_card_below"), "La carte" in shell.textOf("guide_card_below"))
        }
    }

    // --- T12-21 ---------------------------------------------------------------------------------------

    @Test
    fun inGermanTheOldDoneMessageDoesNotComeBackAfterWeiter() {
        firstCards(Lang.DE)
        h.vm.guide.later("start.sound")
        assertTrue("« Fait » is said", shell.reached(10_000) { shell.has("done_bar") })
        // The song's own guide, its « Weiter » to its last page, then back to the page.
        shell.tap("guide_open_guide")
        assertTrue("the song's guide", shell.reached(5_000) { shell.has("guide_next") })
        assertTrue(shell.textOf("guide_next"), "Weiter" in shell.textOf("guide_next"))
        assertFalse("the old message is still there under the song's guide", shell.has("done_bar"))
        repeat(3) {
            shell.tap("guide_next")
            shell.idle(100)
            assertFalse("the old message is back after « Weiter » n° ${it + 1}", shell.has("done_bar"))
        }
        assertTrue("the song's guide is closed", shell.reached(5_000) { !shell.has("guide_next") })
        repeat(30) {
            shell.idle(100)
            assertFalse("the old message is back on the page", shell.has("done_bar"))
        }
    }

    @Test
    fun inGermanACardPutOffThenTheNextOneLeavesNoOldMessage() {
        course("house", Lang.DE)
        val first = h.vm.guide.ui.value.next!!.id
        shell.tap("guide_later")
        assertTrue("« Fait » is said", shell.reached(10_000) { shell.has("done_bar") })
        val said = shell.textOf("done_text")
        assertTrue("the next card", shell.reached(10_000) { h.vm.guide.ui.value.next?.id != first })
        // The next touch, on the card that followed: no undoing, no new message.
        shell.tap("guide_further_toggle")
        repeat(30) {
            assertFalse("the old message « $said » is still there or back", shell.has("done_bar"))
            shell.idle(100)
        }
    }
}
