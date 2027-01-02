package com.pocketstudio.app.guide

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.guide.GuideStages
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-08 (V1-064, V1-148, V1-180): what the Guide's panel shows on a phone, without a scroll and in large text. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class C18t08GuidePanelTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
    }

    private fun option(id: String, label: String, spot: String?) = GuideOptionUi(id, label, "", value = null, opens = spot, refused = false, edits = spot == null)

    /** « Ta basse », as the styles' guides write it ([others]: with its way to another sound). */
    private fun soundCard(others: Boolean = true) = GuideCardUi(
        "sound.bass", 1, "bass", "decide", "Ta basse", "La basse porte le morceau avec le kick : choisis un son qui reste clair sur un petit haut-parleur.",
        options = listOfNotNull(option("keep", "Garder ce son", null), option("other", "Autre idée de son", "sounds.track").takeIf { others }, option("where", "Où il joue", "song.parts")),
        elsewhere = listOf(option("favorite", "Garder ce son dans mes favoris", "sounds.favorite")), lexicon = "bass", status = GuideStatus.TODO, alert = false, undoable = true,
        sheet = "inst:0", sheetName = "Basse",
    )

    private fun show(card: GuideCardUi, font: Float = 1f, alone: Boolean = false, plan: List<GuideStageUi> = emptyList(), height: Dp = 312.dp) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, font)) {
                PocketStudioTheme {
                    GuidePanel(
                        GuideUi(loading = false, percent = 0, done = 0, total = 30, next = card, step = 1, cards = mapOf(card.id to card), plan = plan),
                        selected = null, listen = null, notice = null, actions = GuidePanelActions(), height = height,
                        aloneCard = card.id.takeIf { alone }, reducedMotion = true,
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun node(tag: String): SemanticsNode? = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
    private fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap { all(it) }

    /** [tag] whole inside the panel, nothing scrolled: its drawn bounds are its full size. */
    private fun assertInView(what: String, tag: String) {
        val n = node(tag)
        assertNotNull("$what: $tag is not there", n)
        val panel = node("guide_panel")!!.boundsInRoot
        val b = n!!.boundsInRoot
        assertTrue("$what: $tag not whole in the panel ($b of ${n.size}, panel $panel)", b.height >= n.size.height - 1f && b.width >= n.size.width - 1f && b.height > 0f && b.bottom <= panel.bottom + 1f)
    }

    /** « Une carte de conseil s'ouvre : « Plus tard », « Passer » et « Ne plus proposer » sont visibles sans défiler. » */
    private fun threeInView(lang: Lang, font: Float) {
        I18n.lang = lang
        show(soundCard(), font)
        for (tag in listOf("guide_later", "guide_skip", "guide_refuse")) assertInView("$lang ${font}x", tag)
        for (tag in listOf("guide_later", "guide_skip", "guide_refuse")) {
            val text = all(node(tag)!!).first { it.config.getOrNull(SemanticsProperties.Text) != null }
            val layouts = mutableListOf<TextLayoutResult>()
            text.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
            assertTrue("$lang ${font}x: $tag cut", layouts.isNotEmpty() && !layouts.first().hasVisualOverflow)
            assertTrue("$lang ${font}x: $tag too low to touch", node(tag)!!.size.height >= 48 * 1.5f - 1f)
        }
    }

    @Test fun lesTroisSortiesDeLaCarteSontVisibles() = threeInView(Lang.FR, 1f)
    @Test fun lesTroisSortiesDeLaCarteSontVisiblesA130() = threeInView(Lang.FR, 1.3f)
    @Test fun lesTroisSortiesDeLaCarteSontVisiblesEnAllemandA130() = threeInView(Lang.DE, 1.3f)
    @Test fun lesTroisSortiesDeLaCarteSontVisiblesA200() = threeInView(Lang.FR, 2f)

    /**
     * A low screen (600 dp: a panel of 200) in text 200 %: the card keeps a room to be read and scrolled in. The ways out were
     * asked in sight; replaced (P-21, S-08-1): « Téléphone couché ou petit écran debout, texte à 200 % : je lis la carte du
     * Guide sans fente, et la page au-dessus garde sa place. » They are right under the card, in its scroll.
     */
    @Test
    @Config(qualifiers = "w360dp-h600dp-port-hdpi")
    fun surUnEcranBasLaCarteGardeSaPlaceA200() {
        show(soundCard(), font = 2f, height = 200.dp)
        val shown = node("guide_card_sound.bass")!!.boundsInRoot.height / 1.5f
        println("C18 low: card $shown dp, panel ${node("guide_panel")!!.size.height / 1.5f} dp, ways ${node("guide_ways_out")!!.size.height / 1.5f} dp")
        assertTrue("the card has $shown dp", shown >= 95f)
        for (tag in listOf("guide_later", "guide_skip", "guide_refuse")) assertNotNull(tag, node(tag))
    }

    /** A 780 dp phone with its thumb bar gives the panel 264 dp: the ways out are whole, and the panel grows by a part of their line only. */
    @Test
    fun aLaHauteurDuTelephoneLesSortiesEtLaCarteTiennent() {
        show(soundCard(), height = 264.dp)
        for (tag in listOf("guide_later", "guide_skip", "guide_refuse")) assertInView("264 dp", tag)
        val card = node("guide_card_sound.bass")!!.boundsInRoot.height / 1.5f
        assertTrue("the card has $card dp", card >= 150f)
        val sign = (node("guide_more_below")?.size?.height ?: 0) / 1.5f
        val panel = node("guide_panel")!!.size.height / 1.5f - sign
        assertTrue("the panel takes $panel dp of the page for 264 asked", panel <= 264f + 20f)
    }

    /** « Le Guide lit ton morceau… »: no card yet, the panel is as low as asked (96 dp: the bar and a line). */
    @Test
    fun pendantLaLectureLePanneauResteBas() {
        compose.setContent {
            PocketStudioTheme {
                GuidePanel(
                    GuideUi(loading = true, percent = 0, done = 0, total = 0, next = null, step = 0, cards = emptyMap(), plan = emptyList()),
                    selected = null, listen = null, notice = null, actions = GuidePanelActions(), height = 96.dp, reducedMotion = true,
                )
            }
        }
        compose.waitForIdle()
        assertNotNull("the panel reads the song", node("guide_loading"))
        val panel = node("guide_panel")!!.size.height / 1.5f
        assertTrue("an empty panel takes $panel dp for 96 asked", panel <= 97f)
    }

    /** « La carte dit « Change de son pour comparer » : elle propose au moins un autre son à toucher. » */
    @Test
    fun ecouterSeulProposeUnAutreSonJusteDessous() {
        show(soundCard(), alone = true)
        val hint = node("guide_alone_hint")!!.positionInRoot.y + node("guide_alone_hint")!!.size.height
        val other = node("guide_open_other")
        assertNotNull("no way to another sound", other)
        val gap = other!!.positionInRoot.y - hint
        assertTrue("another sound stands right under « change le son pour comparer » (gap $gap px)", gap >= 0f && gap <= 16 * 1.5f)
        assertEquals("proposed once", 1, compose.onAllNodesWithTag("guide_open_other", useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test
    fun sansAutreSonLaCarteNeDitPasDeChanger() {
        show(soundCard(others = false), alone = true)
        val said = all(node("guide_card_sound.bass")!!).mapNotNull { it.config.getOrNull(SemanticsProperties.Text)?.joinToString("") }
        assertTrue("asked to change a sound with none to touch: $said", said.none { it == tr("Joue en boucle, tout seul : change le son pour comparer.") })
        assertNotNull("the loop is still said", node("guide_alone_hint"))
    }

    /** « En texte 200 %, « 0/6 » reste sur une ligne, séparé du nom. » */
    @Test
    fun leCompteDuPlanResteSurUneLigneA200() {
        val items = (1..12).map { GuidePlanItem("card$it", "Carte $it", GuideStatus.TODO, false) }
        val plan = listOf(GuideStageUi(GuideStages.START, "Pour commencer", items.take(6)), GuideStageUi(1, "Les sons de la batterie", items))
        show(soundCard(), font = 2f, plan = plan)
        for ((stage, count) in listOf(GuideStages.START to "0/6", 1 to "0/12")) {
            val texts = all(node("guide_stage_$stage")!!).filter { it.config.getOrNull(SemanticsProperties.Text) != null }
            val number = texts.first { it.config[SemanticsProperties.Text].joinToString("") == count }
            val layouts = mutableListOf<TextLayoutResult>()
            number.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
            assertEquals("« $count » on one line", 1, layouts.first().lineCount)
            // The laid out width, not hasVisualOverflow: without wrapping, the semantics' layout measures itself against the screen's width.
            val laid = layouts.first()
            assertTrue("« $count » whole (${laid.size}, needs ${laid.multiParagraph.maxIntrinsicWidth})", laid.size.width >= laid.multiParagraph.maxIntrinsicWidth && laid.size.height >= laid.multiParagraph.height)
            val title = texts.first { it !== number }
            val gap = title.positionInRoot.x - (number.positionInRoot.x + layouts.first().multiParagraph.maxIntrinsicWidth)
            assertTrue("« $count » apart from its name ($gap px)", gap >= 4 * 1.5f)
        }
    }
}
