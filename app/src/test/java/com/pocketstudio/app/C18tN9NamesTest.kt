package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.pocketstudio.app.guide.GuideGo
import com.pocketstudio.app.guide.GuideNav
import com.pocketstudio.app.guide.GuideOpen
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.LibraryActions
import com.pocketstudio.app.library.LibraryScreen
import com.pocketstudio.app.library.LibraryUi
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.library.SoundOption
import com.pocketstudio.app.library.SoundRef
import com.pocketstudio.app.rhythm.KitChoice
import com.pocketstudio.app.rhythm.KitSheetContent
import com.pocketstudio.app.rhythm.chosenKitId
import com.pocketstudio.app.rhythm.kitName
import com.pocketstudio.app.rhythm.padSheetUi
import com.pocketstudio.app.update.UpdateChecker
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.MySound
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** C18T-N9: the bassoon in the Guide, the published version's name, a kit's long name, a library sound's name on its pad. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-port-xhdpi")
class C18tN9NamesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    // --- AIL-36: « Un basson grave peut être proposé comme mélodie quand c'est la piste mélodique du morceau. »

    /** A bass on the first track, [name] playing [pitch] on the second. */
    private fun song(name: String, pitch: Int): Project {
        fun notes(vararg n: Int) = NoteClip(notes = n.mapIndexed { i, v -> Note(i * 24, 24, v) })
        val p = Project().let { it.withTrack(it.track(0).copy(name = "Basse", notes = notes(33, 33, 33))) }.addTrack(name)!!
        return p.withTrack(p.track(1).copy(name = name, notes = notes(pitch)))
    }

    private fun go(what: String, p: Project) = GuideNav.go(GuideOpen(what, "song"), p, simple = true)

    @Test
    fun aLowBassoonIsTheMelody() {
        for (name in listOf("Basson", "Bassoon 2", "Fagott")) {
            assertEquals(name, GuideGo.Sound(1), go("sounds.main", song(name, 40)))
            assertEquals(name, GuideGo.Record(1), go("record.melody", song(name, 40)))
        }
    }

    @Test
    fun control_aLowTrackOfAnotherNameIsNot() {
        assertTrue(go("sounds.main", song("Piste 2", 40)) !is GuideGo.Sound)
        assertEquals(GuideGo.Record(0), go("record.melody", song("Piste 2", 40)))
        assertEquals(GuideGo.Sound(1), go("sounds.main", song("Piste 2", 72)))
    }

    // --- V1-268: « Le nom de la version publiée est celui que l'appli affiche, plus jamais « 0.22.N ». »

    private val root = File("..").canonicalFile
    private val ci = File(root, ".github/workflows/ci.yml").readLines().map { it.trim() }

    /** What [script] prints, run by bash at the root of the project, as the CI does. */
    private fun bash(script: String): String {
        val run = ProcessBuilder("bash", "-e", "-c", script).directory(root).redirectErrorStream(true)
        run.environment()["VERSION_CODE"] = "4321"
        val done = run.start()
        val said = done.inputStream.bufferedReader().readText().trim()
        assertEquals(said, 0, done.waitFor())
        return said
    }

    private val published = "${AppInfo.NUMBER}.${AppInfo.FIX}.4321"

    @Test
    fun theReleaseHasTheAppsVersionName() {
        val name = bash(ci.single { it.startsWith("VERSION_NAME=") } + "\nprintf %s \"\$VERSION_NAME\"")
        assertEquals(published, name)
        // The app reads the tag of the published version: its code still ends the name.
        val update = UpdateChecker.parse("""{"tag_name":"v$name","assets":[{"name":"pocket-studio.apk","browser_download_url":"https://example.com/a.apk"}]}""")!!
        assertEquals(4321, update.versionCode)
        assertEquals(published, update.versionName)
    }

    @Test
    fun thePreviewsNotesSayTheAppsVersionName() =
        assertEquals("Version $published", bash(ci.single { it.startsWith("echo \"Version ") && "code" !in it }))

    @Test
    fun control_theAppsNameHasTheSameShape() =
        assertEquals("${AppInfo.NUMBER}.${AppInfo.FIX}", AppInfo.versionName.substringBeforeLast('.'))

    // --- C18-rythme-253: « Un kit au nom long garde son nom entier quand je le pose. »

    private fun on(sound: String): Project = Project().let { p ->
        p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("x.wav", sound)) else l }))
    }

    private fun ticked(p: Project, vararg kits: KitChoice): List<String> {
        compose.setContent { PocketStudioTheme { KitSheetContent(kitName(p), kits.toList(), {}, {}, chosenKitId(p)) } }
        return compose.onAllNodes(SemanticsMatcher("a kit's tile, chosen") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("kit_choice_") == true && it.config.getOrNull(SemanticsProperties.Selected) == true
        }).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
    }

    @Test
    fun aKitNameThatFitsIsWhole() {
        for (kit in listOf("Sélection Boom bap", "Un kit au nom très long", "Superpercussionniste"))
            assertEquals(kit, kitName(on(DefaultNames.kitPad(kit, 0))))
    }

    /** Eighteen letters that the app does not know: they read as an older song's name, cut net (C18T-65), so « … » ends them. */
    @Test
    fun aKitNameOfEighteenLettersReadsAsAnOlderSongs() =
        assertEquals("Superpercussionnis…", kitName(on(DefaultNames.kitPad("Superpercussionnis", 0))))

    /** S-n9-2: « Le nom de mon kit se lit en entier sur sa puce et sur ses pads. » (« Un kit au nom vraiment… » before). */
    @Test
    fun aKitNameTooLongEndsOnceAfterAWord() {
        assertEquals("Un kit au nom vraiment long", kitName(on(DefaultNames.kitPad("Un kit au nom vraiment long", 0))))
        assertEquals("Un kit au nom vraiment très très très long…", kitName(on(DefaultNames.kitPad("Un kit au nom vraiment très très très long sans fin", 0))))
    }

    private val two = arrayOf(KitChoice("a", "Un kit au nom vraiment long", KitChoice.PACK), KitChoice("b", "Studio", KitChoice.BUILT_IN))

    @Test
    fun theTileOfAKitNameTooLongIsMarked() = assertEquals(listOf("kit_choice_a"), ticked(on(DefaultNames.kitPad(two[0].name, 0)), *two))

    /** A song saved by a version that cut the kit's name at 18 letters. */
    @Test
    fun theTileOfAnOlderSongsKitIsMarked() = assertEquals(listOf("kit_choice_a"), ticked(on("Un kit au nom vrai · Kick"), *two))

    // --- V1-150: « En anglais, un son de la bibliothèque posé sur un pad porte son nom traduit ; un fichier à moi garde le sien. »

    private fun library(current: String? = null, mine: List<MySound> = emptyList(), use: (SoundOption) -> Unit = {}) {
        compose.setContent {
            PocketStudioTheme {
                LibraryScreen(LibraryUi(PacksUi(IndexState.Unavailable), target = "pad 9", startKind = "kick", mine = mine, current = current), LibraryActions(use = use))
            }
        }
        compose.waitForIdle()
    }

    /** What the library hands over once « Poser » ([button]) is touched, after [word] is searched. */
    private fun placed(word: String?, button: String, mine: List<MySound> = emptyList()): SoundOption {
        var got: SoundOption? = null
        library(mine = mine) { got = it }
        if (word != null) {
            compose.onNodeWithTag("library_search").performTextInput(word)
            compose.waitForIdle()
        }
        compose.onNodeWithTag(button, useUnmergedTree = true).performScrollTo().performClick()
        compose.waitForIdle()
        return got!!
    }

    @Test
    fun aKitSoundPlacedFromTheLibraryIsTranslatedOnItsPad() {
        I18n.lang = Lang.EN
        assertNotEquals("Tom grave", tr("Tom grave"))
        val option = placed("tom grave", "library_result_use_0")
        assertEquals(SoundRef.Kit(7), option.ref)
        // AppRoot keeps what is before « · ».
        val name = option.name.substringBefore(" · ")
        assertEquals(tr("Tom grave"), DefaultNames.shownOnPad(name))
        // The language changed later: still a sound of the app.
        I18n.lang = Lang.DE
        assertEquals(tr("Tom grave"), DefaultNames.shownOnPad(name))
        assertEquals("${tr("Tom grave")} (${tr("pad %s", "9")})", DefaultNames.shownOnPad("$name (pad 9)"))
    }

    @Test
    fun control_aSoundOfMineKeepsItsName() {
        I18n.lang = Lang.EN
        val option = placed(null, "library_mine_use_0", listOf(MySound(id = "m1", name = "Tom grave", kind = "kick", file = "m1.wav")))
        assertEquals(SoundOption(SoundRef.Mine("m1"), "Tom grave"), option)
        assertEquals("Tom grave", DefaultNames.shownOnPad(option.name))
    }

    /** How many tiles of the sounds found by « tom grave » say « ✓ Sur le pad maintenant » while the pad's sound is [current]. */
    private fun marks(current: String): Int {
        library(current = current)
        compose.onNodeWithTag("library_search").performTextInput("tom grave")
        compose.waitForIdle()
        return compose.onAllNodes(hasText(tr("✓ Sur le pad maintenant")), useUnmergedTree = true).fetchSemanticsNodes().size
    }

    /** A live pad gives its sound's name as saved. */
    @Test
    fun theKitSoundOnALivePadIsMarkedInTheLibrary() {
        I18n.lang = Lang.EN
        assertEquals(1, marks(DefaultNames.ofLibrary("Tom grave")))
    }

    /** S-n9-4: a pad too gives its sound's name as saved. */
    @Test
    fun theKitSoundOnAPadIsMarkedInTheLibrary() {
        I18n.lang = Lang.EN
        assertEquals(1, marks(com.pocketstudio.app.ui.padSoundSaved(on(DefaultNames.ofLibrary("Tom grave")), 0)))
    }

    @Test
    fun control_noTileIsMarkedForAnotherSound() {
        I18n.lang = Lang.EN
        assertEquals(0, marks("My own thing"))
    }

    /** The sheet of a pad: its quick sounds, the tile of the one on the pad marked. */
    @Test
    fun theKitSoundOnAPadIsMarkedInThePadsSheet() {
        I18n.lang = Lang.EN
        val sounds = listOf("Rim · Kit", "Tom grave · Kit", "Tom médium · Kit")
        assertEquals(1, padSheetUi(on(DefaultNames.ofLibrary("Tom grave")), 0, sounds).current)
        assertEquals(1, padSheetUi(on("Tom grave"), 0, sounds).current)
        assertEquals(-1, padSheetUi(on("My own thing"), 0, sounds).current)
    }
}
