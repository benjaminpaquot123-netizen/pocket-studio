package com.pocketstudio.app.library

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REP-ASSISTANT, the screens: the library's list that stays put, the assistant's words, buttons and names. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-port-xhdpi")
class RepAssistantScreenTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun back() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
        SettingsStore.update(app) { it.copy(simpleMode = false) }
    }

    private fun top(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot.top

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private val techno = StarterWizard.style("techno")!!

    private fun wizard(style: StarterWizard.Style = techno, mood: StarterWizard.Mood = StarterWizard.Mood.Dark): WizardUi {
        val vm = SoundLibraryViewModel(app)
        vm.openWizard()
        vm.chooseStyle(style.id)
        vm.setMood(mood)
        vm.stopPreview()
        return vm.wizard.value
    }

    private fun packIndex(style: StarterWizard.Style) = PackIndex(style.packs.map { PackEntry(it, it, "$it.zip", "0", 1_000_000, sounds = 12) })

    /** T15-Hb1: « « Changer le son » : le bloc « Nouveaux sons » n'arrive pas en retard et ne pousse pas la liste sous mon doigt. » */
    @Test
    fun theNewSoundsNeverPushTheListWhenTheyComeLate() {
        val style = StarterWizard.STYLES.first { it.packs.isNotEmpty() }
        val packs = mutableStateOf(PacksUi())
        compose.setContent { PocketStudioTheme { LibraryScreen(LibraryUi(packs.value, target = "le pad 1 (Kick)", startKind = "kick", styleId = style.id), LibraryActions()) } }
        compose.waitForIdle()
        val families = top("library_kind_kick")
        val sounds = top("library_sounds")
        packs.value = PacksUi(IndexState.Ready(packIndex(style)))
        compose.waitForIdle()
        assertTrue("the news are there", shown("library_news") && shown("library_style_packs"))
        assertEquals("the families did not move", families, top("library_kind_kick"), 0.5f)
        assertEquals("the sounds did not move", sounds, top("library_sounds"), 0.5f)
        assertTrue("under the sounds", top("library_news") > sounds && top("library_style_packs") > sounds)
    }

    /**
     * Was « known when the screen opens, they stay at the top ». Replaced by V2-350: « Je rouvre la bibliothèque : la tuile
     * des favoris est à la même place qu'avant. »: known or late, they are at the same place, under the sounds.
     */
    @Test
    fun theNewSoundsKnownAtOpeningAreUnderTheSoundsToo() {
        val style = StarterWizard.STYLES.first { it.packs.isNotEmpty() }
        compose.setContent { PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(IndexState.Ready(packIndex(style))), target = "le pad 1 (Kick)", startKind = "kick", styleId = style.id), LibraryActions()) } }
        compose.waitForIdle()
        assertTrue(top("library_news") > top("library_sounds") && top("library_style_packs") > top("library_sounds"))
    }

    /** The texts under [root] with a word cut over two lines (« mesur / es »), read on Compose's own layout. */
    private fun cutWords(root: String): List<String> =
        compose.onAllNodes(hasAnyAncestor(hasTestTag(root)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false).mapNotNull { n ->
                val list = mutableListOf<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(list)
                val r = list.firstOrNull() ?: return@mapNotNull null
                val text = r.layoutInput.text.text
                fun word(c: Char) = c.isLetterOrDigit() && c.code < 0x3000
                val cut = (0 until r.lineCount - 1).map { r.getLineEnd(it) }.any { it in 1 until text.length && word(text[it - 1]) && word(text[it]) }
                text.takeIf { cut }
            }

    /** T12-27a: « À 130 %, l'assistant ne coupe aucun mot en deux. » */
    @Config(qualifiers = "w360dp-h740dp-port-xhdpi")
    @Test
    fun noWordIsCutInTwoAt130() {
        RuntimeEnvironment.setFontScale(1.3f)
        val problems = sortedSetOf<String>()
        val styles = listOf(StarterWizard.style("acid_house")!!, StarterWizard.style("retro_techno")!!)
        val uis = styles.map { wizard(it) }
        val now = mutableStateOf(uis[0] to Lang.FR)
        compose.setContent {
            val (ui, lang) = now.value
            I18n.lang = lang
            androidx.compose.runtime.key(ui, lang) {
                PocketStudioTheme { WizardScreen(ui, PacksUi(IndexState.Unavailable), null, WizardActions(mode = true, changeMode = {})) }
            }
        }
        for (lang in listOf(Lang.FR, Lang.DE, Lang.ES, Lang.PL, Lang.EN, Lang.ID)) for (ui in uis) for (step in ui.steps.indices) {
            now.value = ui.copy(step = step) to lang
            compose.waitForIdle()
            cutWords("wizard").forEach { problems += "${lang.name} ${ui.styleId} ${ui.steps[step]}: « $it »".replace(Regex("Line\\(.*?\\)\\):"), "line:") }
        }
        assertTrue("${problems.size}:\n" + problems.take(30).joinToString("\n"), problems.isEmpty())
    }

    /** True when an outline (or a fill) is drawn at the middle of the left edge of [tag]: a button that looks like one. */
    private fun outlined(tag: String): Boolean {
        val img = compose.onNodeWithTag(tag).captureToImage().toPixelMap()
        val y = img.height / 2
        val out = img[img.width / 2, 0]
        return (0 until img.width / 8).any { x -> img[x, y].let { kotlin.math.abs(it.red - out.red) + kotlin.math.abs(it.green - out.green) + kotlin.math.abs(it.blue - out.blue) > 0.1f } }
    }

    /** DIALOG-112: « Assistant, étape style : les deux raccourcis du haut se reconnaissent comme des boutons (icône ou contour). » */
    @Test
    fun theShortcutsAtTheTopLookLikeButtons() {
        compose.setContent { PocketStudioTheme { WizardScreen(wizard().copy(step = 3), PacksUi(IndexState.Unavailable), null, WizardActions(mode = true, changeMode = {})) } }
        compose.waitForIdle()
        assertTrue("« Changer » has an outline", outlined("wizard_mode_change"))
        compose.onNodeWithTag("wizard_close").performClick()
        compose.waitForIdle()
        assertTrue("« Quitter » has an outline", outlined("wizard_close_confirm"))
        assertTrue("« Continuer » has an outline", outlined("wizard_close_stay"))
    }

    private fun plainWords(): String =
        compose.onAllNodes(hasAnyAncestor(hasTestTag("wizard_plain_words")) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString("\n") { n -> n.config[SemanticsProperties.Text].joinToString(" ") { it.text } }

    /** DIALOG-119: in the Mode simple, the snare's step defines the snare, not the kick. */
    @Test
    fun theSnaresStepExplainsTheSnareNotTheKick() {
        SettingsStore.update(app) { it.copy(simpleMode = true) }
        val style = StarterWizard.STYLES.first { s -> s.lines.any { it.role == StarterWizard.Role.Snare } }
        val ui = wizard(style)
        val lines = ui.steps.indices.filter { ui.steps[it] is StarterWizard.Step.Drum }
        val now = mutableStateOf(ui)
        compose.setContent { PocketStudioTheme { WizardScreen(now.value, PacksUi(IndexState.Unavailable), null, WizardActions()) } }
        for (i in lines) {
            now.value = ui.copy(step = i)
            compose.waitForIdle()
            val role = (ui.steps[i] as StarterWizard.Step.Drum).line.role
            val said = plainWords()
            if (role == StarterWizard.Role.Snare) assertTrue("the snare: « $said »", said.contains("• Caisse claire :"))
            else assertFalse("$role: « $said »", said.contains("• Caisse claire :"))
            if (role != StarterWizard.Role.Kick) assertFalse("$role: « $said »", said.contains("• Kick :"))
        }
    }

    /** DIALOG-119: the snare's line is in every language. */
    @Test
    fun theSnaresLineIsInEveryLanguage() {
        val missing = Lang.entries.filter { it != Lang.FR && I18n.table(it)[SNARE].isNullOrBlank() }
        assertTrue("$missing", missing.isEmpty())
    }

    private fun said(tag: String): String {
        val under = compose.onAllNodes(hasTestTag(tag) or hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).fetchSemanticsNodes()
        return under.flatMap { it.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() }.joinToString(" ")
    }

    /** L-C2: every ▶ and ■ of the assistant says what it plays or stops (the style, the mood, the sound, the 303). */
    @Test
    fun theListenButtonsSayWhatTheyPlayAndStop() {
        val ui = wizard(StarterWizard.style("acid_house")!!)
        val now = mutableStateOf<Pair<WizardUi, SoundRef?>>(ui.copy(step = 0) to null)
        compose.setContent { PocketStudioTheme { WizardScreen(now.value.first, PacksUi(IndexState.Unavailable), now.value.second, WizardActions()) } }
        fun check(step: Int, tag: String, ref: SoundRef, name: String) {
            now.value = ui.copy(step = step) to null
            compose.waitForIdle()
            assertEquals(tr("Écouter « %s »", name), said(tag))
            now.value = ui.copy(step = step) to ref
            compose.waitForIdle()
            assertEquals(tr("Arrêter « %s »", name), said(tag))
        }
        for (lang in listOf(Lang.FR, Lang.DE)) {
            I18n.lang = lang
            val moodStep = ui.steps.indexOf(StarterWizard.Step.Mood)
            check(moodStep, "wizard_mood_listen_dark", SoundRef.MoodDemo(StarterWizard.Mood.Dark), tr(StarterWizard.Mood.Dark.label))
            check(ui.steps.indexOf(StarterWizard.Step.Acid), "wizard_acid_listen", SoundRef.AcidDemo, "Acid 303")
            val drum = ui.steps.indexOfFirst { it is StarterWizard.Step.Drum }
            val role = (ui.steps[drum] as StarterWizard.Step.Drum).line.role
            val sound = ui.rows.getValue(role).sound!!
            check(drum, "wizard_line_listen", SoundRef.LineDemo(role, sound), tr(sound.name.substringBefore(" · ")))
        }
    }

    /** L-C2, the styles' cards. */
    @Test
    fun aStylesStopSaysTheStyle() {
        compose.setContent { PocketStudioTheme { WizardScreen(WizardUi(open = true, styleId = "techno"), PacksUi(IndexState.Unavailable), SoundRef.StyleDemo("techno"), WizardActions()) } }
        compose.waitForIdle()
        assertEquals("Arrêter « Techno »", said("wizard_style_listen_techno"))
    }

    /** DIALOG-11: the packs' sentence promises no single gesture (deleting asks first), in every language. */
    @Test
    fun thePacksSentenceIsTrueInEveryLanguage() {
        compose.setContent { PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(IndexState.Ready(packIndex(techno))), target = "le pad 1 (Kick)", startKind = "kick"), LibraryActions()) } }
        compose.waitForIdle()
        val texts = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
            .map { n -> n.config[SemanticsProperties.Text].joinToString(" ") { it.text } }
        assertTrue("$texts", texts.any { it == PACKS })
        assertTrue(texts.none { "d'un geste" in it })
        val missing = Lang.entries.filter { it != Lang.FR && I18n.table(it)[PACKS].isNullOrBlank() }
        assertTrue("$missing", missing.isEmpty())
    }

    /** DIALOG-115: a part's sounds are named in the language, the second one of a name too. */
    @Test
    fun aPartsSoundsAreNamedInTheLanguage() {
        fun twice(style: StarterWizard.Style, part: StarterWizard.Part) = StarterWizard.soundsFor(part, style).any { it.name.endsWith(" (Plaits)") }
        val (style, part) = StarterWizard.STYLES.flatMap { s -> StarterWizard.defaultParts(s).map { s to it } }.first { (s, p) -> twice(s, p) }
        val ui = wizard(style)
        val step = ui.steps.indices.first { i -> (ui.steps[i] as? StarterWizard.Step.Melodic)?.part == part }
        val lang = mutableStateOf(Lang.ES)
        compose.setContent { I18n.lang = lang.value; androidx.compose.runtime.key(lang.value) { PocketStudioTheme { WizardScreen(ui.copy(step = step), PacksUi(IndexState.Unavailable), null, WizardActions()) } } }
        for (l in listOf(Lang.ES, Lang.NL)) {
            lang.value = l
            compose.waitForIdle()
            StarterWizard.soundsFor(part, style).forEachIndexed { i, s ->
                val said = compose.onAllNodes(hasTestTag("wizard_part_sound_$i") or hasAnyAncestor(hasTestTag("wizard_part_sound_$i")), useUnmergedTree = true).fetchSemanticsNodes()
                    .flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }
                val want = tr(s.name.removeSuffix(" (Plaits)"))
                assertTrue("${l.name} « ${s.name} »: $said", said.any { it.startsWith(want) })
            }
        }
    }

    /** DIALOG-115: the drum lines' own sounds too, as the tiles and the summary name them (what comes before « · »). */
    @Test
    fun theDrumSoundsAreNamedInTheLanguage() {
        val names = StarterWizard.STYLES.flatMap { s -> s.lines.flatMap { l -> soundCategories(l.role, s.id, emptyList()).flatMap { it.options } } }
            .map { it.name.substringBefore(" · ") }.toSortedSet()
        assertTrue("${names.size}", names.size > 5)
        val wrong = Lang.entries.filter { it != Lang.FR }.flatMap { l -> names.filter { I18n.table(l)[it].isNullOrBlank() }.map { "${l.name} « $it »" } }
        assertTrue("${wrong.size}:\n" + wrong.take(20).joinToString("\n"), wrong.isEmpty())
    }

    private companion object {
        const val SNARE = "Caisse claire : le « clac » sec de la batterie."
        const val PACKS = "À télécharger seulement si tu veux ; chaque pack peut se supprimer pour libérer la place."
    }
}
