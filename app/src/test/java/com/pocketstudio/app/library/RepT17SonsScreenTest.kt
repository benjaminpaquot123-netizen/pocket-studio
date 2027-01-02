package com.pocketstudio.app.library

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.NoteNames
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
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

/** Lot REP-T17-SONS, the screens: what the assistant and the library write, find, keep and star. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-port-xhdpi")
class RepT17SonsScreenTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val techno = StarterWizard.style("techno")!!

    @After
    fun back() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
        SettingsStore.update(app) { it.copy(simpleMode = false, englishNotes = false) }
    }

    private var lang by mutableStateOf(Lang.FR)

    private fun show(content: @androidx.compose.runtime.Composable () -> Unit) = compose.setContent {
        val l = lang
        I18n.lang = l
        key(l) { PocketStudioTheme { content() } }
    }

    private fun eachLanguage(check: (Lang) -> Unit) = (Lang.entries - Lang.FR).forEach {
        lang = it
        compose.waitForIdle()
        check(it)
    }

    private fun wizard(style: StarterWizard.Style = techno, mood: StarterWizard.Mood = StarterWizard.Mood.Dark): WizardUi {
        val vm = SoundLibraryViewModel(app)
        vm.openWizard()
        vm.chooseStyle(style.id)
        vm.setMood(mood)
        vm.stopPreview()
        return vm.wizard.value
    }

    private fun WizardUi.at(test: (StarterWizard.Step) -> Boolean) = copy(step = steps.indexOfFirst(test).also { assertTrue(it >= 0) })

    /** Every text and placeholder under [root]. */
    private fun texts(root: String): List<String> =
        compose.onAllNodes(hasAnyAncestor(hasTestTag(root)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false).flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { t -> t.text } }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun top(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().positionInRoot.y

    private val hard = PackEntry("rep_hard", "Sélection Hard", "h.zip", "0", 1_000_000, sounds = 1)
    private val trap = PackEntry("rep_trap", "Sélection Trap", "t.zip", "0", 1_000_000, sounds = 12)

    private fun sentence(names: List<PackEntry>) = names.joinToString(com.pocketstudio.model.i18n.listComma()) { tr(it.name) }

    /** T17-110: « Dans les 14 langues, la phrase qui cite les packs de l'assistant est toute dans la langue. » */
    @Test
    fun theAssistantsPacksAreNamedInTheLanguage() {
        val style = StarterWizard.STYLES.first { it.packs.size >= 2 }
        val packs = style.packs.take(2).mapIndexed { i, id -> (if (i == 0) hard else trap).copy(id = id) }
        val ui = wizard(style).at { it == StarterWizard.Step.Mood }
        show { WizardScreen(ui, PacksUi(IndexState.Ready(PackIndex(packs))), null, WizardActions()) }
        eachLanguage {
            val said = texts("wizard_style_packs").joinToString("\n")
            assertTrue("$it: $said", "Sélection" !in said && sentence(packs) in said)
        }
    }

    /** T17-110: the same sentence in the library. */
    @Test
    fun theLibrarysPacksAreNamedInTheLanguage() {
        val style = StarterWizard.STYLES.first { it.packs.size >= 2 }
        val packs = style.packs.take(2).mapIndexed { i, id -> (if (i == 0) hard else trap).copy(id = id) }
        show { LibraryScreen(LibraryUi(PacksUi(IndexState.Ready(PackIndex(packs))), target = "x", styleId = style.id), LibraryActions()) }
        eachLanguage {
            val said = texts("library_style_packs").joinToString("\n")
            assertTrue("$it: $said", "Sélection" !in said && sentence(packs) in said)
        }
    }

    /** The words a search field gives as examples, as SoundSearchWordsTest reads them. */
    private fun examples(placeholder: String) =
        if ('(' !in placeholder && '（' !in placeholder) emptyList()
        else placeholder.substringAfter('(').substringAfter('（').substringBefore(')').substringBefore('）')
            .split(',', '،', '、').map { it.trim().trimEnd('…').trim() }.filter { it.isNotEmpty() }

    /** T17-117: « L'exemple écrit dans la recherche donne au moins un résultat pour cet instrument. » */
    @Test
    fun theSearchFieldsExamplesAreFoundForThisInstrument() {
        var role by mutableStateOf(StarterWizard.Role.Kick)
        show {
            val shelves = shelvesOf(soundCategories(role, techno.id, emptyList()), emptyList(), techno.id)
            key(role) { ShelfBrowser(ShelfBrowserUi(shelves, role.id, tag = "wizard", search = { q -> shelfSearch(shelves, q) }), ShelfBrowserActions()) }
        }
        val dead = mutableListOf<String>()
        StarterWizard.Role.entries.forEach { r ->
            role = r
            Lang.entries.forEach { l ->
                lang = l
                compose.waitForIdle()
                val said = texts("wizard_search").first()
                val shelves = shelvesOf(soundCategories(r, techno.id, emptyList()), emptyList(), techno.id)
                val words = examples(said)
                if (words.isEmpty()) dead += "$r $l: no example « $said »"
                words.filter { shelfSearch(shelves, it).isEmpty() }.forEach { dead += "$r $l: $it" }
            }
        }
        assertTrue(dead.take(20).joinToString("\n") + "\n${dead.size}", dead.isEmpty())
    }

    /** T17-117: « sans pack à télécharger, le message n'en promet pas ». */
    @Test
    fun aSearchWithNoHitPromisesNoPackWhenThereIsNone() {
        val shelves = shelvesOf(soundCategories(StarterWizard.Role.Kick, techno.id, emptyList()), emptyList(), techno.id)
        show { ShelfBrowser(ShelfBrowserUi(shelves, "kick", tag = "wizard", search = { q -> shelfSearch(shelves, q) }), ShelfBrowserActions()) }
        compose.onNodeWithTag("wizard_search").performTextInput("zzzz")
        compose.waitForIdle()
        val said = texts("wizard_browser").joinToString("\n")
        assertTrue(said, "Aucun son trouvé" in said && "télécharge" !in said)
    }

    /** T17-117: the library keeps its promise while a pack is to come, and drops it when all are here. */
    @Test
    fun theLibraryPromisesPacksOnlyWhileSomeAreToCome() {
        var packs by mutableStateOf(PacksUi(IndexState.Ready(PackIndex(listOf(trap)))))
        show { LibraryScreen(LibraryUi(packs, target = "x"), LibraryActions()) }
        compose.onNodeWithTag("library_search").performTextInput("zzzz")
        compose.waitForIdle()
        assertTrue(texts("library_browser").any { "télécharge d'autres packs" in it })
        packs = PacksUi(IndexState.Ready(PackIndex(listOf(trap))), installed = listOf(PackManifest(trap.id, trap.name)))
        compose.waitForIdle()
        val said = texts("library_browser")
        assertTrue("$said", said.any { "Aucun son trouvé" in it } && said.none { "télécharge" in it })
    }

    /** T17-134: « Un pack d'un seul son se lit « 1 son ». » The library's lists. */
    @Test
    fun aPackOfOneSoundSaysOneSoundInTheLibrary() {
        val kept = PackManifest("rep_one", "Un", sounds = listOf(PackSound("k.flac", "kick", "Kick 1")))
        val index = PackIndex(listOf(hard, PackEntry("rep_one", "Un", "u.zip", "0", 1_000_000, sounds = 1)))
        show { LibraryScreen(LibraryUi(PacksUi(IndexState.Ready(index), installed = listOf(kept)), target = "x"), LibraryActions()) }
        compose.waitForIdle()
        val said = all()
        assertTrue("$said", said.none { Regex("\\b1 sons").containsMatchIn(it) })
        assertTrue("$said", said.any { Regex("\\b1 son\\b").containsMatchIn(it) })
    }

    private fun all(): List<String> = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { t -> t.text } }

    /** T17-134: the assistant's pack of the style, to download then on the phone. */
    @Test
    fun aPackOfOneSoundSaysOneSoundInTheAssistant() {
        val entry = PackEntry(techno.id, "Techno", "t.zip", "0", 1_000_000, sounds = 1)
        val kept = PackManifest(techno.id, "Techno", sounds = listOf(PackSound("k.flac", "kick", "Kick 1")))
        val states = listOf(PacksUi(IndexState.Ready(PackIndex(listOf(entry)))), PacksUi(IndexState.Ready(PackIndex(listOf(entry))), installed = listOf(kept)))
        val base = wizard()
        var packs by mutableStateOf(states[0])
        var ui by mutableStateOf(base)
        show { key(ui.step) { WizardScreen(ui, packs, null, WizardActions()) } }
        val said = states.flatMap { p -> base.steps.indices.flatMap { i ->
            packs = p
            ui = base.copy(step = i)
            compose.waitForIdle()
            all()
        } }.toSet()
        val counted = said.filter { Regex("\\b1 sons?\\b").containsMatchIn(it) }
        assertTrue("$counted", counted.isNotEmpty() && counted.none { "1 sons" in it })
    }

    /** T17-123: « « Joue dans … » ne cite que des parties du morceau. » Every step of a few styles, in the three lengths. */
    @Test
    fun aLinePlaysOnlyInPartsTheSongHas() {
        val base = wizard()
        var ui by mutableStateOf(base)
        show { key(ui.step, ui.styleId, ui.short, ui.medium) { WizardScreen(ui, PacksUi(IndexState.Unavailable), null, WizardActions()) } }
        val wrong = sortedSetOf<String>()
        var read = 0
        listOf("acid_house", "boom_bap", "techno", "trap", "drum_and_bass").mapNotNull(StarterWizard::style).forEach { style ->
            val whole = wizard(style)
            listOf(true to false, false to true, false to false).forEach { (short, medium) ->
                val song = whole.copy(short = short, medium = medium)
                val real = StarterWizard.songSectionTitles(song.style!!, song.plan)
                song.steps.indices.forEach { i ->
                    ui = song.copy(step = i)
                    compose.waitForIdle()
                    texts("wizard_scene_badge").filter { it.startsWith("Joue dans ") && it != "Joue dans toutes les parties" }.forEach { said ->
                        read++
                        val cited = said.removePrefix("Joue dans ").split(", ", " et ")
                        if (cited.any { it !in real }) wrong += "${style.id} short=$short medium=$medium: $said ($real)"
                    }
                }
            }
        }
        assertTrue("badges read: $read", read > 10)
        assertTrue(wrong.take(20).joinToString("\n") + "\n${wrong.size}", wrong.isEmpty())
    }

    /** T17-125: « Une suite d'accords écrite en chiffres romains dit aussi ce qu'elle donne. » */
    @Test
    fun theMoodsNumeralsSayTheirChords() {
        val ui = wizard().at { it == StarterWizard.Step.Mood }
        show { WizardScreen(ui, PacksUi(IndexState.Unavailable), null, WizardActions()) }
        compose.onNodeWithTag("wizard_mood_details").performScrollTo().performClick()
        compose.waitForIdle()
        val said = compose.onNodeWithTag("wizard_mood_theory", useUnmergedTree = true).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString { it.text }
        val numerals = StarterWizard.chordsLabel(techno, StarterWizard.Mood.Dark)
        assertTrue(said, numerals in said)
        val after = said.substringAfter(numerals)
        assertTrue("$said: the first chord's name", NoteNames.key(techno.melody.root, false) in after)
    }

    /** SONS-ROTATION: « Quand je tourne le téléphone, les nouveautés restent où je les ai laissées. » */
    @Test
    fun turningThePhoneLeavesTheNewsWhereTheyWere() {
        val style = StarterWizard.STYLES.first { it.packs.isNotEmpty() }
        val ready = PacksUi(IndexState.Ready(PackIndex(style.packs.map { PackEntry(it, it, "$it.zip", "0", 1_000_000, sounds = 12) })))
        var packs by mutableStateOf(PacksUi())
        val tester = StateRestorationTester(compose)
        tester.setContent { PocketStudioTheme { LibraryScreen(LibraryUi(packs, target = "x", startKind = "kick", styleId = style.id), LibraryActions()) } }
        compose.waitForIdle()
        packs = ready
        compose.waitForIdle()
        assertTrue("under the sounds", top("library_news") > top("library_sounds"))
        tester.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        assertTrue("still under the sounds", top("library_news") > top("library_sounds"))
    }

    private fun bottom(n: SemanticsNodeInteraction) = n.getUnclippedBoundsInRoot().bottom

    /** SONS-LETTRES: « Avec de grandes lettres, « Avec le rythme » se voit encore sur une carte repliée. » A drum line. */
    @Config(qualifiers = "w360dp-h2400dp-xhdpi")
    @Test
    fun withBigLettersAFoldedCardStillShowsItsButton() {
        RuntimeEnvironment.setFontScale(1.3f)
        val ui = wizard().at { it is StarterWizard.Step.Drum }
        show { WizardScreen(ui, PacksUi(IndexState.Unavailable), null, WizardActions()) }
        folded(tr("Choisis le son"), "wizard_line_listen")
    }

    /** SONS-LETTRES: the 303's card. */
    @Config(qualifiers = "w360dp-h2400dp-xhdpi")
    @Test
    fun withBigLettersThe303sFoldedCardStillShowsItsButton() {
        RuntimeEnvironment.setFontScale(1.3f)
        val ui = wizard(StarterWizard.style("acid_house")!!).at { it == StarterWizard.Step.Acid }
        show { WizardScreen(ui, PacksUi(IndexState.Unavailable), null, WizardActions()) }
        folded(tr("Les notes"), "wizard_acid_listen")
    }

    private fun folded(title: String, button: String) {
        val header = hasText(title, ignoreCase = true)
        compose.onAllNodes(header, useUnmergedTree = true)[0].performClick()
        compose.waitForIdle()
        // Seen = inside what the folded card leaves on the screen (boundsInRoot is cut by every parent that clips).
        val node = compose.onNodeWithTag(button, useUnmergedTree = true)
        val whole = node.getUnclippedBoundsInRoot()
        val title0 = compose.onAllNodes(header, useUnmergedTree = true)[0].getUnclippedBoundsInRoot()
        val seen = node.fetchSemanticsNode().boundsInRoot
        val density = compose.density.density
        assertEquals("the button (${whole.top}–${whole.bottom}) under the title (${title0.top}–${title0.bottom}) is cut",
            (whole.bottom - whole.top).value, seen.height / density, 1f)
    }

    /** T12-35: « Je peux mettre en favori d'une étoile ☆ chaque son que je choisis, synthé compris. » The assistant's parts. */
    @Test
    fun aPartsSoundsHaveTheirStar() {
        val pack = PackManifest("rep_keys", "Rep", sounds = listOf(PackSound("p.flac", "pad", "Nappe 1"), PackSound("b.flac", "bass", "Basse 1"), PackSound("s.flac", "stab", "Stab 1")))
        var favorites by mutableStateOf(emptyList<String>())
        val marks = ArrayList<String>()
        val chosen = mutableListOf<StarterWizard.PartSound>()
        val base = wizard()
        val part = base.steps.filterIsInstance<StarterWizard.Step.Melodic>().first().part
        val ui = base.at { it == StarterWizard.Step.Melodic(part) }
        show {
            CompositionLocalProvider(LocalSoundMarks provides SoundMarksUi(favorites = favorites, toggle = { marks += keyOf(it)!!; favorites = com.pocketstudio.model.SoundMarks.toggled(favorites, keyOf(it)!!) })) {
                WizardScreen(ui, PacksUi(IndexState.Unavailable, installed = listOf(pack)), null, WizardActions(choosePartSound = { _, s -> chosen += s }))
            }
        }
        compose.waitForIdle()
        val sounds = StarterWizard.soundsFor(part, techno, listOf(pack))
        sounds.forEachIndexed { i, s ->
            val star = shown("wizard_part_fav_$i")
            assertEquals("${s.name}: a star", s.multi == null, star)
            if (star) {
                compose.onNodeWithTag("wizard_part_fav_$i", useUnmergedTree = true).performScrollTo().performClick()
                compose.waitForIdle()
            }
        }
        assertEquals("each its own mark: $favorites", sounds.count { it.multi == null }, marks.toSet().size)
        assertTrue("a star is no choice", chosen.isEmpty())
        compose.onNodeWithTag("wizard_part_fav_0", useUnmergedTree = true).performScrollTo().performClick()
        assertEquals("a second tap takes it away", marks.size - 2, favorites.size)
    }
}
