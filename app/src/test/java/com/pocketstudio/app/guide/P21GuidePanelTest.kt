package com.pocketstudio.app.guide

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-21: the Guide's bar and panel (V2-318, V2-321, V2-385, V2-407, S-08-1, S-56-5, N-t17petits-1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class P21GuidePanelTest {
    @get:Rule
    val compose = createComposeRule()

    private companion object {
        /** What goes up and down in the panel. */
        val SCROLLS = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange).and(hasAnyAncestor(hasTestTag("guide_panel")))
    }

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
    }

    private fun option(id: String, label: String, heard: Boolean = false) =
        GuideOptionUi(id, label, "", value = null, opens = null, refused = false, edits = heard, heard = heard)

    private fun card(
        id: String, title: String, alert: Boolean = false, status: GuideStatus = GuideStatus.TODO,
        options: List<GuideOptionUi> = listOf(option("keep", "Garder ce son"), option("other", "Autre idée de son")), effects: List<GuideFxUi> = emptyList(),
        why: String = "La basse porte le morceau avec le kick : choisis un son qui reste clair sur un petit haut-parleur.",
    ) = GuideCardUi(
        id, 1, "bass", "decide", title, why, options = options, elsewhere = emptyList(), lexicon = "bass", status = status, alert = alert, undoable = false,
        sheet = "inst:0", sheetName = "Basse", effects = effects,
    )

    private fun ui(next: GuideCardUi?, vararg others: GuideCardUi, alerts: List<GuideCardUi> = emptyList(), percent: Int = 0, toDecide: Int = 0, back: Boolean = false) = GuideUi(
        loading = false, percent = percent, done = 0, total = 30, next = next, step = 1,
        cards = (listOfNotNull(next) + others + alerts).associateBy { it.id }, plan = emptyList(), alerts = alerts, toDecide = toDecide, back = back,
    )

    private var ui by mutableStateOf(ui(null))
    private var selected by mutableStateOf<String?>(null)
    private var notice by mutableStateOf<String?>(null)
    private var open by mutableStateOf(true)

    private fun show(font: Float = 1f, height: Dp? = 312.dp) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, font)) {
                PocketStudioTheme {
                    if (open) GuidePanel(ui, selected, listen = null, notice = notice, actions = GuidePanelActions(dismissNotice = { notice = null }), height = height, reducedMotion = true)
                    else GuidePill(ui, {})
                }
            }
        }
        compose.waitForIdle()
    }

    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
    private fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap { all(it) }
    private fun words(tag: String) = nodes(tag).flatMap { all(it) }.flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString(" ") { it.text }
    private fun said(tag: String) = nodes(tag).flatMap { all(it) }.flatMap { n ->
        n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + listOfNotNull(n.config.getOrNull(SemanticsActions.OnClick)?.label)
    }

    private fun step() = words("guide_bar_step").removePrefix(" · ")

    private fun dp(px: Float) = px / 1.5f

    /** V2-318: « Retirer » is heard with the effect first, then without: its ▶ says so, and « Le remettre » the other way round. */
    @Test
    fun theOrderPlayedIsTheOneTheCardSays() {
        val off = "off@inst:0@1"
        val on = "on@inst:0@2"
        ui = ui(
            card(
                "fx.applied", "Voilà ce que j'ai mis", options = listOf(option(off, "Retirer", heard = true), option("light", "Plus léger", heard = true)),
                effects = listOf(
                    GuideFxUi("inst:0", "Basse", "Écho", "", off = false, option = off),
                    GuideFxUi("inst:0", "Basse", "Chorus", "", off = true, option = on),
                ),
            ),
        )
        show()
        val spoken = all(nodes("guide_card_fx.applied").first()).mapNotNull { n -> n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("") to n.config.getOrNull(SemanticsActions.OnClick)?.label }
            .filter { it.first.orEmpty().startsWith("Écouter «") }
        for (option in listOf(off, on, "light")) {
            val withFirst = GuideListen.takesOf(option).first() == "Avec l'effet"
            val label = mapOf(off to listOf("Écho", "Retirer"), on to listOf("Chorus"), "light" to listOf("Plus léger"))[option]!!
            val mine = spoken.filter { s -> label.any { it in s.first!! } }
            assertTrue("no ▶ for $option: $spoken", mine.isNotEmpty())
            mine.forEach { (what, press) ->
                assertEquals("$option: $what", withFirst, what!!.endsWith(": avec, puis sans"))
                assertEquals("$option: $press", if (withFirst) "Écouter avec puis sans" else "Écouter sans puis avec", press)
            }
        }
    }

    /** V2-321: a card opened from the plan: the bar over it names that card, not the next step. */
    @Test
    fun theOpenBarNamesTheCardShown() {
        ui = ui(card("sound.bass", "Ta basse"), card("fx.echo", "Un écho"))
        selected = "fx.echo"
        show()
        assertNotNull(nodes("guide_card_fx.echo").firstOrNull())
        assertEquals("Un écho", step())
    }

    /** V2-385: reading down the card, an alert comes with the next reading of the song: the card stays, under the same step. */
    @Test
    fun goingDownToTheCardKeepsTheStep() {
        ui = ui(card("sound.bass", "Ta basse"))
        show(height = 200.dp)
        compose.onNode(SCROLLS).performTouchInput { swipeUp() }
        compose.waitForIdle()
        ui = ui(card("sound.bass", "Ta basse"), alerts = listOf(card("balance", "Les niveaux", alert = true)))
        compose.waitForIdle()
        assertTrue("the card read went away: ${words("guide_bar_step")}", nodes("guide_card_sound.bass").isNotEmpty())
        assertEquals("Ta basse", step())
        // Once decided, what is next shows.
        ui = ui(card("fx.echo", "Un écho"), card("sound.bass", "Ta basse", status = GuideStatus.DONE), alerts = listOf(card("balance", "Les niveaux", alert = true)))
        compose.waitForIdle()
        assertTrue(nodes("guide_card_balance").isNotEmpty())
    }

    /** The panel under a page that goes on below it, as in the app: « La suite » moves the page, the card has its own line. */
    private fun showUnderAPage() {
        compose.setContent {
            PocketStudioTheme {
                Column {
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) { Spacer(Modifier.height(2000.dp)) }
                    GuidePanel(ui, selected, listen = null, notice = notice, actions = GuidePanelActions(dismissNotice = { notice = null }), height = 264.dp, reducedMotion = true)
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    /** V2-407: « ↓ La carte » shows the top of the card under the words of the page above it, at the first touch. */
    @Test
    fun theCardIsOnScreenAtTheFirstTouch() {
        val long = "Tu avais commencé ce morceau et tout est resté comme tu l'avais laissé. ".repeat(9)
        notice = long
        ui = ui(card("sound.bass", "Ta basse", options = emptyList()), back = true)
        showUnderAPage()
        compose.onNodeWithTag("guide_card_below").performClick()
        compose.waitForIdle()
        val view = compose.onNode(SCROLLS).fetchSemanticsNode().boundsInRoot
        val title = nodes("guide_card_sound.bass").first()
        val top = title.positionInRoot.y
        assertTrue("the card starts at ${dp(top - view.top)} dp of a view of ${dp(view.height)}", top >= view.top - 1f && top <= view.top + 12 * 1.5f)
    }

    private fun roomAt200(height: Dp?) {
        ui = ui(card("sound.bass", "Ta basse"))
        show(font = 2f, height = height)
        val seen = dp(nodes("guide_card_sound.bass").first().boundsInRoot.height)
        assertTrue("the card has $seen dp to be read in", seen >= 95f)
        // Its ways out are still there, at most a scroll away.
        for (tag in listOf("guide_later", "guide_skip", "guide_refuse")) assertEquals(tag, 1, nodes(tag).size)
    }

    /** S-08-1: a small screen upright at 200 %: the card is read, and the panel takes no more than its share of the page. */
    @Test
    @Config(qualifiers = "w360dp-h600dp-port-hdpi")
    fun aSmallScreenInLargeTextKeepsThePageAbove() {
        roomAt200(200.dp)
        val panel = dp(nodes("guide_panel").first().size.height.toFloat()) - dp(nodes("guide_more_below").firstOrNull()?.size?.height?.toFloat() ?: 0f)
        assertTrue("the panel takes $panel dp for 200 asked", panel <= 201f)
    }

    /** S-08-1: lying down at 200 %: the card is not read through a slit. */
    @Test
    @Config(qualifiers = "w780dp-h360dp-land-hdpi")
    fun lyingDownInLargeTextTheCardIsRead() = roomAt200(null)

    /** S-56-5: a message read, the Guide closed then opened again: it is gone. */
    @Test
    fun aMessageReadDoesNotComeBack() {
        ui = ui(card("sound.bass", "Ta basse"))
        notice = "C'est fait."
        show()
        assertTrue(compose.onAllNodesWithTag("guide_notice", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        open = false
        compose.waitForIdle()
        open = true
        compose.waitForIdle()
        assertFalse("the message is back: ${words("guide_panel")}", "C'est fait." in words("guide_panel"))
    }

    /** N-t17petits-1: a hundred per cent is said only once nothing is left to decide. */
    @Test
    fun noHundredPerCentWhileACardWaits() {
        open = false
        ui = ui(null, percent = 100, toDecide = 2)
        show()
        fun pill() = words("guide_bar")
        assertFalse("« ${pill()} » with two cards to decide", "100" in pill())
        ui = ui(null, percent = 100, toDecide = 0)
        compose.waitForIdle()
        assertTrue(pill(), "100" in pill())
    }
}
