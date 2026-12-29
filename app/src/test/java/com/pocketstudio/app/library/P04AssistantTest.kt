package com.pocketstudio.app.library

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.settings.GUIDE_PAGES
import com.pocketstudio.app.settings.GUIDE_PAGES_SIMPLE
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.LocalFoldStore
import com.pocketstudio.ui.MemoryFoldStore
import com.pocketstudio.ui.PocketStudioTheme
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

/** Lot P-04, the assistant's screens and the quick visit: one acceptance sentence per test. Real letters (NATIVE), for the cuts. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P04AssistantTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)
    private var ui by mutableStateOf(WizardUi(open = true))
    private var packs by mutableStateOf(PacksUi())
    private var letters by mutableStateOf(1f)
    private var inShell = false

    @After
    fun plain() {
        I18n.lang = Lang.FR
        if (inShell) h.finish()
        SettingsStore.update(app) { it.copy(simpleMode = false) }
    }

    private fun show() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalFoldStore provides remember { MemoryFoldStore() }, LocalDensity provides Density(density.density, letters),
            ) {
                PocketStudioTheme { WizardScreen(ui, packs, null, WizardActions(playNow = {})) }
            }
        }
        compose.waitForIdle()
    }

    private fun wizard(style: String, change: SoundLibraryViewModel.() -> Unit = {}): WizardUi =
        SoundLibraryViewModel(app).apply { openWizard(style); change(); stopPreview() }.wizard.value

    private fun at(ui: WizardUi, step: (StarterWizard.Step) -> Boolean): WizardUi =
        (0..ui.lastStep).map { ui.copy(step = it) }.first { step(it.current) }

    private fun show(next: WizardUi) {
        compose.runOnIdle { ui = next }
        compose.waitForIdle()
    }

    private fun textNodes(tag: String): List<SemanticsNode> =
        compose.onAllNodes((hasAnyAncestor(hasTestTag(tag)) or hasTestTag(tag)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes()

    private fun wordsIn(tag: String): List<String> = textNodes(tag).flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** Every family open: all the cards are there. */
    private fun openFamilies() = StarterWizard.FAMILIES.forEach { f ->
        if (compose.onAllNodesWithTag("wizard_family_$f").fetchSemanticsNodes().isNotEmpty()) tap("wizard_family_$f")
    }

    /** Whether the whole of [tag] is on the screen (what is scrolled away is cut from its bounds). */
    private fun whole(tag: String): Boolean {
        val n = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().firstOrNull() ?: return false
        return n.boundsInRoot.height >= n.size.height - 1f && n.boundsInRoot.width >= n.size.width - 1f
    }

    /** V2-186: « Je coupe « Créer cette piste » : une phrase dit que le morceau se fera sans elle. » */
    @Test
    fun aPartTurnedOffSaysTheSongGoesWithoutIt() {
        val style = StarterWizard.style("house")!!
        val part = StarterWizard.defaultParts(style).first()
        ui = at(wizard("house")) { it == StarterWizard.Step.Melodic(part) }
        show()
        val said = "le morceau se fera sans cette piste"
        assertFalse("said while it plays", wordsIn("wizard_part_${part.id}").any { said in it })
        show(at(wizard("house") { setPartEnabled(part, false) }) { it == StarterWizard.Step.Melodic(part) })
        assertTrue("${wordsIn("wizard_part_${part.id}")}", wordsIn("wizard_part_${part.id}").any { said in it })
    }

    /** V2-187: « Je lis le résumé : le motif de basse que j'ai choisi y est écrit. » */
    @Test
    fun theSummaryNamesTheChosenBassPattern() {
        val pattern = com.pocketstudio.model.BassPatterns.byId("rolling_kbbb")!!
        ui = at(wizard("trance") { chooseBassGrid(pattern.id) }) { it == StarterWizard.Step.Summary }
        show()
        assertTrue("${wordsIn("wizard_summary")}", wordsIn("wizard_summary").any { pattern.name in it })
        show(at(wizard("trance") { chooseBassGrid(pattern.id); setPartEnabled(StarterWizard.Part.Bass, false) }) { it == StarterWizard.Step.Summary })
        assertFalse("the pattern of a bass left out", wordsIn("wizard_summary").any { pattern.name in it })
    }

    /**
     * V2-188: « Je crée le morceau : le petit tour annoncé me montre comment le jouer en entier et écouter chaque partie. »
     * V2-406: « L'assistant annonce une visite : elle s'ouvre. » What opens is the Guide, on « Ton morceau … est prêt ».
     */
    @Test
    fun theSummaryAnnouncesWhatOpensNext() {
        ui = at(wizard("house")) { it == StarterWizard.Step.Summary }
        show()
        val words = wordsIn("wizard")
        assertFalse("a visit that never opens", words.any { "Une petite visite" in it })
        assertTrue("$words", words.any { "Le Guide s'ouvre ensuite" in it && "Ton morceau est prêt" in it })
    }

    /** V2-409: « Le résumé nomme toutes les pistes du morceau. » */
    @Test
    fun theSummaryNamesEveryTrack() {
        ui = at(wizard("house")) { it == StarterWizard.Step.Summary }
        show()
        val missing = StarterWizard.STYLES.mapNotNull { style ->
            val w = at(wizard(style.id)) { it == StarterWizard.Step.Summary }
            show(w)
            val song = StarterWizard.build(
                songStyle(w, style), w.rows.filterValues { it.enabled && it.sound != null }.mapValues { null }, w.mood,
                if (w.mood == null) emptyMap() else w.parts.filterValues { it.enabled }.mapValues { it.value.sound }, acid = w.acidPlays, chosenAcid = w.acidPattern,
            )
            val playing = song.tracks.filter { t -> t.notes.notes.isNotEmpty() || song.scenes.any { it.trackNotes[t.id]?.notes?.isNotEmpty() == true } }
            val lines = StarterWizard.withBody(style).lines.filter { l -> w.rows[l.role]?.enabled == true }.map { it.role.title }
            val words = wordsIn("wizard_summary").joinToString(" | ")
            (playing.map { DefaultNames.shown(it.name) } + lines).filterNot { it in words }.takeIf { it.isNotEmpty() }?.let { "${style.id}: $it" }
        }
        assertEquals(emptyList<String>(), missing)
    }

    /** V2-409: the loop of the style's pack, on its own track once the pack is there. */
    @Test
    fun theSummaryNamesTheLoopOfAPack() {
        val style = StarterWizard.STYLES.first { it.loop != null }
        val loop = style.loop!!
        ui = at(wizard(style.id)) { it == StarterWizard.Step.Summary }
        show()
        assertFalse(wordsIn("wizard_summary").any { StarterWizard.LOOP_TRACK in it })
        compose.runOnIdle { packs = PacksUi(installed = listOf(PackManifest(loop.pack, "Pack", sounds = listOf(PackSound(loop.sound, "loop", "Une boucle"))))) }
        compose.waitForIdle()
        assertTrue("${wordsIn("wizard_summary")}", wordsIn("wizard_summary").any { StarterWizard.LOOP_TRACK in it })
    }

    /** V2-189: « Je télécharge un pack : l'assistant prend ses sons, ou dit pourquoi il garde un son intégré. » */
    @Test
    fun aBuiltInSoundKeptBesideThePackSaysWhy() {
        val kick = StarterWizard.Role.Kick
        val base = at(wizard("techno")) { it is StarterWizard.Step.Drum && it.line.role == kick }
        assertTrue("the studio kick is the advised one", base.rows[kick]?.sound?.ref is SoundRef.Kit)
        ui = base
        show()
        val why = "garde un son intégré, choisi exprès pour ce style"
        val none = "n'a pas de son pour cette ligne"
        fun said() = wordsIn("wizard")
        assertFalse("no pack, nothing to explain", said().any { why in it || none in it })
        fun install(vararg sounds: PackSound) {
            compose.runOnIdle { packs = PacksUi(installed = listOf(PackManifest("techno", "Techno", sounds = sounds.toList()))) }
            compose.waitForIdle()
        }
        install(PackSound("kick_1.wav", "kick", "Kick 1"))
        assertTrue("${said()}", said().any { why in it })
        show(base.copy(rows = base.rows + (kick to base.rows[kick]!!.copy(chosen = true))))
        assertFalse("my own choice needs no reason", said().any { why in it })
        show(base)
        install(PackSound("hat_1.wav", "hat", "Hat 1"))
        assertFalse(said().any { why in it })
        assertTrue("${said()}", said().any { none in it })
    }

    /** V2-221: « J'ouvre la carte d'un style : « Créer et écouter » est visible en entier. » */
    @Test
    fun aCardOpenedShowsItsWholeButton() {
        show()
        openFamilies()
        val cut = StarterWizard.STYLES.map { it.id }.filter { id ->
            // Only the top of its card shows, at the bottom of the screen: that is where the finger touches it.
            val card = compose.onNodeWithTag("wizard_style_$id")
            val scroller = compose.onNode(hasScrollAction() and hasAnyDescendant(hasTestTag("wizard_style_$id")))
            val move = card.fetchSemanticsNode().positionInRoot.y - (scroller.fetchSemanticsNode().boundsInRoot.bottom - 120f)
            scroller.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, move) }
            compose.waitForIdle()
            card.performTouchInput { click(Offset(width / 2f, 60f)) }
            compose.waitForIdle()
            val cut = !whole("wizard_style_play_$id")
            // Closed again: a card that folds above would pull the next one up by itself.
            tap("wizard_style_$id")
            cut
        }
        assertEquals(emptyList<String>(), cut)
    }

    /** V2-326: « Je lis à l'écran ce que veut dire la coche verte, sans la prendre pour un style choisi. » */
    @Test
    fun aDownloadedPackIsSaidInWords() {
        packs = PacksUi(installed = listOf(PackManifest("house", "House")))
        ui = wizard("house") { back() }
        show()
        assertTrue("${wordsIn("wizard_style_house")}", "Pack de sons téléchargé" in wordsIn("wizard_style_house"))
        assertFalse("a pack that is not there", wordsIn("wizard_style_deep_house").any { "Pack de sons" in it })
    }

    /** V2-405: « Je règle le son de la ligne : l'écoute reste à portée. » */
    @Test
    fun theListeningStaysBesideThe303sKnobs() {
        ui = at(wizard("acidcore")) { it == StarterWizard.Step.Acid }
        show()
        compose.onNodeWithTag("wizard_acid_knob_1").performScrollTo()
        compose.waitForIdle()
        assertTrue("the knobs are on screen", whole("wizard_acid_knob_1"))
        assertTrue("no whole ▶ beside the knobs", whole("wizard_acid_sound_listen") || whole("wizard_acid_listen"))
    }

    /** V2-327: « Je lis dans la visite rapide où sont ▶, ↶ et ↷ sur mon écran, et ce que joue chaque ▶. » */
    @Test
    fun theVisitSaysWhereThePlayButtonsAre() {
        for (pages in listOf(GUIDE_PAGES, GUIDE_PAGES_SIMPLE)) {
            val lines = pages.flatMap { it.lines }
            assertTrue("↶ ↷: $lines", lines.any { "↶ ↷" in it && "au-dessus des onglets" in it && "tout en haut" in it })
            assertTrue("▶: $lines", lines.any { "« ▶ le morceau »" in it && "tout le morceau" in it && "« ▶ cette partie »" in it && "en boucle" in it })
            assertFalse("↶ ↷ and ▶ are not in the top bar", pages.any { "barre du haut" in it.title && it.lines.any { l -> "↶" in l } })
            // Fresh review: a tablet held upright keeps ↶ ↷ above the tabs (AppRoot, thumbBarUp): only the screen sideways moves them.
            assertFalse("↶ ↷ on a tablet: $lines", lines.any { "↶ ↷" in it && "tablette" in it })
        }
        val plan = wizard("house").plan
        val song = songGuide("House", plan, inKey = true, song = "").flatMap { it.lines }
        assertTrue("$song", song.any { "« ▶ le morceau »" in it && "« ▶ cette partie »" in it })
    }

    /** V2-327, the words against the app itself, in both modes. */
    @Test
    fun theButtonsAreWhereTheVisitSays() = whereTheButtonsAre(simple = true)

    @Test
    fun theButtonsAreWhereTheVisitSaysInPro() = whereTheButtonsAre(simple = false)

    private fun whereTheButtonsAre(simple: Boolean) {
        inShell = true
        h.start(simple = simple)
        val undo = shell.bounds("thumb_undo")!!
        val play = shell.bounds("thumb_play")!!
        val tab = shell.bounds(if (simple) "tab_simple_Rythme" else "tab_Sons")!!
        val part = shell.bounds("top_play")!!
        assertTrue("↶ above the tabs: $undo, $tab", undo.bottom <= tab.top + 1f && tab.top - undo.bottom < undo.height * 2)
        assertTrue("▶ beside ↶: $play, $undo", play.top < undo.bottom && undo.top < play.bottom)
        assertTrue("« cette partie » at the top: $part", part.bottom < tab.top / 4)
        assertTrue(shell.textOf("thumb_play"), "le morceau" in shell.textOf("thumb_play"))
        assertTrue(shell.textOf("top_play"), "cette partie" in shell.textOf("top_play"))
    }

    /** V2-225: « Je lis le nom de chaque style en un seul morceau. » */
    @Test
    fun everyStylesNameIsReadWhole() {
        packs = PacksUi(installed = StarterWizard.STYLES.map { PackManifest(it.id, it.name) })
        show()
        openFamilies()
        val cut = listOf(1f, 1.3f, 2f).flatMap { scale ->
            compose.runOnIdle { letters = scale }
            compose.waitForIdle()
            StarterWizard.STYLES.mapNotNull { style ->
                val name = textNodes("wizard_style_${style.id}").firstOrNull { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text == style.name } }
                    ?: return@mapNotNull "$scale ${style.id}: not shown"
                val out = mutableListOf<TextLayoutResult>()
                name.config[SemanticsActions.GetTextLayoutResult].action!!(out)
                val layout = out.single()
                val broken = (0 until layout.lineCount - 1).any { layout.getLineEnd(it).let { e -> style.name[e - 1] !in " -/" } }
                if (layout.didOverflowHeight || layout.isLineEllipsized(layout.lineCount - 1) || broken) "$scale ${style.name}" else null
            }
        }
        assertEquals(emptyList<String>(), cut)
    }
}
