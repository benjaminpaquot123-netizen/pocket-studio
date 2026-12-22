package com.pocketstudio.app

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import com.pocketstudio.app.audiotracks.AudioTracksActions
import com.pocketstudio.app.audiotracks.AudioTracksScreen
import com.pocketstudio.app.audiotracks.AudioTracksUi
import com.pocketstudio.app.export.ExportRun
import com.pocketstudio.app.library.ShelfBrowser
import com.pocketstudio.app.library.ShelfBrowserActions
import com.pocketstudio.app.library.ShelfBrowserUi
import com.pocketstudio.app.library.libraryChoices
import com.pocketstudio.app.library.shelvesOf
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.playback.PlaybackService
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.remix.Landing
import com.pocketstudio.app.remix.SeparationJob
import com.pocketstudio.app.remix.SeparationState
import com.pocketstudio.app.remix.StemBoardState
import com.pocketstudio.app.remix.StemSelection
import com.pocketstudio.app.remix.WorkshopTestKit
import com.pocketstudio.app.rhythm.AudioRecordingUi
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.Note
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowToast

/**
 * Lot REP-APPROOT, the reds written ahead (docs/lots/REP-ROUGES-APPROOT.md): one acceptance phrase of the owner's list
 * each, seen on the screen. The setups are checked with `check` (« mise en place »): only an assertion that quotes the
 * phrase is the defect. What each one says today: docs/audits/ultra/rep-rouges-approot-rapport.md.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)  // the texts take their real width
@Config(qualifiers = "w360dp-h780dp")
class RepApprootRougesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @Before
    fun quiet() = ShadowToast.reset()

    @After
    fun end() {
        SeparationJob.set(SeparationState.Idle)
        SeparationJob.openHandled()
        ExportRun.end(null)
        h.finish()
    }

    // --- What the user sees -----------------------------------------------------------------------

    private fun settle() = repeat(10) { shell.idle(100) }

    private fun setup(ok: Boolean, what: String) = check(ok) { "mise en place : $what ; à l'écran : ${words()}" }

    private fun tap(tag: String) {
        setup(shell.reached(10_000) { shell.has(tag) }, "« $tag » absent")
        shell.tap(tag)
        settle()
    }

    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        settle()
    }

    /** Every text on the screen (windows over it too), one line per node. */
    private fun words(): List<String> {
        val out = mutableListOf<String>()
        fun walk(n: SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }
            n.children.forEach(::walk)
        }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out.filter { it.isNotBlank() }
    }

    /** The screen's texts and the last short message (toast). */
    private fun said(): List<String> = words() + listOfNotNull(ShadowToast.getTextOfLatestToast())

    private fun whole(tag: String): Rect = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().single().let(Tour6Shell::whole)

    // --- The defects ------------------------------------------------------------------------------

    /** T12-01. */
    @Test
    fun t12_01_homeDuringAnExportSaysWhatBecomesOfIt() {
        h.start(simple = true)
        ExportRun.begin(h.app, "Vidéo", cancel = {})
        ExportRun.progress(0.42f, null)
        settle()
        back()
        setup(shell.reached(5_000) { shell.has("launch_page") }, "Retour ne mène pas à l'accueil")
        val about = Regex("export|partage|vidéo", RegexOption.IGNORE_CASE)
        val fate = Regex("continue|s'arrête|arrêté|en cours|toujours", RegexOption.IGNORE_CASE)
        assertTrue(
            "T12-01 : de retour à l'accueil pendant un export, aucun message ne dit qu'il continue ou qu'il s'arrête ; dit : ${said()}",
            said().any { about.containsMatchIn(it) && fate.containsMatchIn(it) },
        )
    }

    /** T12-40: a song with no note of the 303 and no remixed song. */
    @Test
    fun t12_40_theMixShowsTheAcidAndTheRemixOnlyWhenTheSongHasThem() {
        h.start { session.edit { it.copy(acid = AcidPattern()) } }
        setup(h.vm.project.value.remix.let { it.setId.isNullOrEmpty() }, "le morceau a un remix")
        tap("tab_Mix")
        val names = words()
        setup(names.any { it == "Batterie" }, "le mixage n'est pas à l'écran")
        val ghosts = listOf("Acid 303", "Remix").filter { ghost ->
            val strip = names.any { it == ghost }
            // Said where it comes from: a sentence (five words at least) that names it.
            strip && names.none { it != ghost && ghost in it && it.split(" ").size >= 5 }
        }
        assertEquals("T12-40 : tranches du mixage qui n'existent pas dans mon morceau, sans une phrase qui dise d'où elles viennent", emptyList<String>(), ghosts)
    }

    /** T17-49. */
    @Test
    fun t17_49_theGreyTimelineSaysAddAPartFirst() {
        h.start(build = {})
        setup(h.vm.project.value.song.isEmpty(), "le morceau a déjà une partie")
        tap("tab_Structure")
        tap("structure_timeline")
        val phrase = "Ajoute d'abord une partie au morceau"
        assertTrue("T17-49 : « Ligne du temps » grisée touchée, « $phrase » n'est dit nulle part ; dit : ${said()}", said().any { phrase in it })
    }

    /** T17-74: the piece has landed on its new audio track of a song with one part (nothing laid out yet). */
    @Test
    fun t17_74_goToTheSongShowsTheVoiceJustLaid() {
        h.start {
            session.edit { it.copy(song = emptyList()) }
            addAudioTrack()
            session.edit { p -> p.copy(audioTracks = p.audioTracks.map { it.copy(name = "Voix posée", clip = AudioClip("voix.wav", "Voix posée", seconds = 4.0)) }) }
        }
        val track = h.vm.project.value.audioTracks.single().id
        val board = h.vm.stemBoard
        WorkshopTestKit.seed(checkNotNull(board.cutShelf()), "a", "Chanson A", 2)
        tap("tab_Structure")
        tap("my_pieces")
        // The state the router leaves once the piece is on its track (StemBoardRouter, X6).
        val state = board.javaClass.getDeclaredField("_state").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (state.get(board) as MutableStateFlow<StemBoardState>).value =
            StemBoardState(message = "« Voix posée » est dans le morceau.", landed = Landing(StemSelection("a", 0, 0, 48_000), Landing.Kind.TRACK))
        settle()
        setup("Aller au morceau" in words(), "pas de « Aller au morceau »")
        tap("workshop_banner_go")
        val key = SongPart.audio(track)
        assertTrue(
            "T17-74 : « Aller au morceau » ne montre pas la voix posée (ligne du temps ouverte : ${shell.has("timeline_grid")}) ; à l'écran : ${words()}",
            shell.has("timeline_name_$key") || shell.has("timeline_header_$key") || words().any { it == "Voix posée" },
        )
    }

    /** T17-50. */
    @Test
    fun t17_50_theSeparationCardAtHomeShowsTheRemix() {
        h.start(launchChoice = true)
        SeparationJob.set(SeparationState.Separating("Ma chanson", 0.5f))
        settle()
        setup(shell.has("launch_page"), "pas à l'accueil")
        tap("separation_running")
        shell.reached(3_000) { !shell.has("launch_page") }
        assertTrue("T17-50 : la carte « Séparation… » touchée, l'accueil reste devant (le Remix s'ouvre derrière)", !shell.has("launch_page"))
        val remix = compose.onAllNodesWithTag("audio_page_1", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
        assertEquals("T17-50 : la page Remix n'est pas montrée", true, remix?.config?.getOrNull(SemanticsProperties.Selected))
    }

    /** T17-66. */
    @Test
    fun t17_66_theVoicePageOpenedAndLeftAddsNothing() {
        h.start(simple = true)
        setup(h.vm.project.value.audioTracks.isEmpty(), "le morceau a déjà une piste audio")
        val canUndo = h.vm.session.canUndo.value
        // « Plus » › « Ma voix » only opens the page; « ● » › the microphone starts a take, which rightly has its track.
        tap("thumb_more")
        tap("plus_voice")
        setup(shell.has("audio_tracks"), "la page voix ne s'ouvre pas")
        back()
        val after = h.vm.project.value
        assertEquals("T17-66 : page voix ouverte puis quittée sans enregistrer, pistes audio en plus", 0, after.audioTracks.size)
        assertEquals("T17-66 : il y a quelque chose de plus à annuler", canUndo, h.vm.session.canUndo.value)
    }

    /** T17-75. */
    @Test
    fun t17_75_myLibraryShowsTheSynthSoundsIKept() {
        h.appViewModelsOfThisTest()
        h.start(simple = true)
        h.vm.keepSynthSound(name = "Mon son à moi")
        settle()
        setup(h.vm.favorites.value.synth.any { it.name == "Mon son à moi" }, "le son n'est pas gardé")
        h.vm.dismissNotice()
        settle()
        tap("thumb_more")
        tap("plus_mine")
        setup(shell.reached(10_000) { shell.has("library") }, "« Ma bibliothèque » ne s'ouvre pas")
        assertTrue("T17-75 : « Ma bibliothèque » ne montre pas « Mon son à moi », gardé au synthé ; à l'écran : ${words()}", words().any { "Mon son à moi" in it })
    }

    /** T17-70: the two touches both in the lower half, where the thumb of the hand that holds the phone reaches. */
    @Test
    fun t17_70_myProjectsInTwoTouchesOfTheThumb() {
        h.start(simple = true)
        settle()
        val middle = compose.onAllNodes(isRoot()).fetchSemanticsNodes().first().boundsInRoot.center.y
        val first = whole("thumb_more")
        setup(first.center.y > middle, "le ⋮ du pouce n'est pas en bas")
        // Straight in the bar, as in Pro, is good too.
        val direct = shell.bounds("thumb_projects")
        if (direct != null && direct.center.y > middle) return
        tap("thumb_more")
        val second = whole("plus_projects")
        assertTrue(
            "T17-70 : « Mes projets » est en haut de la page (y = ${second.center.y}), hors du pouce (moitié basse : y > $middle)",
            second.center.y > middle,
        )
    }

    /** T12-68: a loop of one bar grown to four by ●, and the song's parts with it. */
    @Test
    fun t12_68_theTakeSaysTheLoopGotLonger() {
        h.start(simple = true) {
            setNoteClipSteps(16)
            clearNotes()
            addNote(Note(0, 24, 60))
            addSongPart(0)
            addSongPart(0)
        }
        tap("tab_simple_Clavier")
        h.vm.toggleRecord(notes = true)
        settle()
        setup(h.vm.takeLoopGrown.value && h.vm.recording.value, "la boucle n'a pas grandi")
        setup(shell.has("take_loop_grown"), "aucune ligne pendant la prise")
        val longer = Regex(
            "allong|plus long|rallong|agrandi|pass(e|é|ée) (de|à) .*mesure|(fait|dure|a|ont|font) (maintenant |désormais )4 mesures|" +
                "4 mesures (maintenant|désormais|au lieu)|(maintenant|désormais),? .*(fait|dure|font) 4 mesures|boucle (fait|dure) 4 mesures",
            RegexOption.IGNORE_CASE,
        )
        assertTrue("T12-68 : la boucle est passée de 1 à 4 mesures ; ce qui est dit : « ${shell.textOf("take_loop_grown")} »", longer.containsMatchIn(said().joinToString("\n")))
    }

    private fun startTake() {
        h.start(simple = true)
        tap("tab_simple_Clavier")
        h.vm.recordTake(TakeSource.KEYS)
        shell.reached(5_000) { h.vm.recording.value }
        setup(h.vm.recording.value, "aucune prise en cours")
    }

    /** T12-37, the way home (Retour). */
    @Test
    fun t12_37_goingHomeStopsTheTake() {
        startTake()
        var times = 0
        while (!shell.has("launch_page") && times++ < 4 && h.vm.recording.value) back()
        shell.reached(5_000) { !h.vm.recording.value }
        assertTrue("T12-37 : de retour à l'accueil, la prise continue sans rien dire ; dit : ${said()}", !h.vm.recording.value || shell.has("notice"))
    }

    /** T12-37, the phone's own Home button. */
    @Test
    fun t12_37_leavingTheAppStopsTheTakeOrSaysSo() {
        startTake()
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(100)) }
        // Robolectric starts no service by itself: the one the app asked for is run here, as Android does.
        val asked = generateSequence { shadowOf(h.app).nextStartedService }.any { it.component?.className == PlaybackService::class.java.name }
        val service = Robolectric.buildService(PlaybackService::class.java).create()
        val told = if (!asked) emptyList() else listOfNotNull(shadowOf(service.get()).lastForegroundNotification)
            .map { "${it.extras.getCharSequence("android.title")} ${it.extras.getCharSequence("android.text")}" }
        assertTrue(
            "T12-37 : l'appli quittée par le bouton Accueil, la prise continue et rien ne le dit ; notifications : $told",
            !h.vm.recording.value || told.any { "enregistr" in it.lowercase() },
        )
    }

    /** REV-L1157: a phone 411 dp wide, Pro. */
    @Test
    @Config(qualifiers = "w411dp-h891dp-420dpi")
    fun revL1157_theProBarStaysPutFromTabToTab() {
        h.start()
        settle()
        val tabs = listOf("Structure", "Sons", "Mix", "Live", "Plus")
        fun places() = tabs.associateWith { whole("tab_$it") } + ("la barre" to whole("space_bar"))
        val at = mutableMapOf<String, Map<String, Rect>>()
        for (t in tabs) {
            // The Live page is a whole screen of its own: the bar is not over it.
            tap("tab_$t")
            if (shell.has("space_bar")) at[t] = places() else back()
        }
        setup(at.size >= 4, "la barre n'est vue que sur ${at.keys}")
        val ref = at.values.first()
        val moved = at.flatMap { (t, p) -> p.filter { (name, r) -> r != ref[name] }.map { (name, r) -> "sur $t, $name : ${ref[name]} -> $r" } }
        assertEquals("REV-L1157 : la barre du bas bouge d'un onglet à l'autre", emptyList<String>(), moved)
    }

    /** T17-25: the same card, the count-in then the take. */
    @Test
    fun t17_25_stopAndCancelStayPutWhenTheTakeStarts() {
        var rec by mutableStateOf(AudioRecordingUi(0, waiting = true, beatsLeft = 4))
        val tracks = listOf(AudioTrack(0, "Voix"))
        compose.setContent {
            PocketStudioTheme { Box(Modifier.size(360.dp, 640.dp)) { AudioTracksScreen(AudioTracksUi(tracks, recording = rec), AudioTracksActions()) } }
        }
        settle()
        fun places() = listOf("audio_stop", "audio_cancel").associateWith { whole(it) }
        val counting = places()
        rec = AudioRecordingUi(0, waiting = true, beatsLeft = 1)
        settle()
        assertEquals("T17-25 : les boutons bougent pendant le décompte", counting, places())
        rec = AudioRecordingUi(0, waiting = false, seconds = 0.4f, level = 0.5f)
        settle()
        assertEquals("T17-25 : « Arrêter et garder » et « Annuler » bougent au début de la prise", counting, places())
        rec = AudioRecordingUi(0, waiting = false, seconds = 12.4f, level = 0.9f)
        settle()
        assertEquals("T17-25 : les boutons bougent pendant la prise", counting, places())
    }

    private var closed by mutableStateOf(0)

    private fun sheet(start: String?) {
        compose.setContent {
            PocketStudioTheme {
                // The sheet's own Retour: it closes when the browser lets it through.
                BackHandler { closed++ }
                ShelfBrowser(
                    ShelfBrowserUi(
                        shelvesOf(libraryChoices("kick", emptyList(), null), emptyList(), null, party = true), "kick",
                        favorites = listOf("party:air_horn"), tag = "b", start = start,
                    ),
                    ShelfBrowserActions(),
                )
            }
        }
        settle()
    }

    /** T17-21, first half. */
    @Test
    fun t17_21_openedOnTheFavouritesOneBackCloses() {
        sheet("@favorites")
        setup(shell.has("b_sound_0"), "la fiche ne s'ouvre pas sur Favoris")
        back()
        assertEquals("T17-21 : ouverte sur Favoris, un seul retour ne ferme pas la fiche (il montre les familles : ${words().take(6)})", 1, closed)
    }

    /** T17-21, second half: must stay true. */
    @Test
    fun t17_21_aFolderIWentIntoGoesUpOnBack() {
        sheet(null)
        tap("b_favorites")
        setup(shell.has("b_sound_0"), "le dossier ne s'ouvre pas")
        back()
        assertEquals("T17-21 : un dossier ouvert à la main, le retour ferme la fiche au lieu de remonter", 0, closed)
        assertTrue("T17-21 : le retour n'est pas remonté aux dossiers", shell.has("b_favorites"))
    }

    /** T12-35: the sheet of sounds of a synth track; the star of a tile puts that sound with the favourites. */
    @Test
    fun t12_35_aStarOnEverySynthSound() {
        h.appViewModelsOfThisTest()
        h.start(simple = false)
        tap("tab_Structure")
        tap("timeline_name_" + h.inst("Lead"))
        setup(shell.reached(5_000) { shell.has("sound_chooser_title") }, "la feuille des sons ne s'ouvre pas")
        val tile = Regex("(synth|plaits)_sounds_\\d+")
        fun tiles() = shell.nodes().filter { n -> Tour6Shell.tagOf(n)?.let(tile::matches) == true }
        fun under(n: SemanticsNode): List<SemanticsNode> = n.children + n.children.flatMap(::under)
        /** The button of [n]'s star: what carries the words, or the button around it, never the tile itself. */
        fun star(n: SemanticsNode): SemanticsNode? = under(n)
            .firstOrNull { d -> d.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { "favori" in it.lowercase() } }
            ?.let { d -> generateSequence(d) { it.parent }.takeWhile { it.id != n.id }.firstOrNull { it.config.getOrNull(SemanticsActions.OnClick) != null } }
        setup(tiles().isNotEmpty(), "aucun son de synthé montré")
        assertEquals("T12-35 : sons de synthé montrés ${tiles().size}, étoiles ☆ sur leurs tuiles", tiles().size, tiles().count { star(it) != null })
        val first = tiles().first()
        val name = under(first).firstNotNullOf { n -> n.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text }
        val tag = Tour6Shell.tagOf(first)!!.substringBeforeLast('_')
        compose.runOnUiThread { star(first)!!.config[SemanticsActions.OnClick].action!!.invoke() }
        settle()
        tap("${tag}_back")
        val folder = shell.nodes().firstOrNull { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text == "Favoris" } }
        assertTrue("T12-35 : « $name » a son étoile touchée, et aucun dossier « Favoris » ; à l'écran : ${words()}", folder != null)
        compose.runOnUiThread {
            generateSequence(folder) { it.parent }.first { it.config.getOrNull(SemanticsActions.OnClick) != null }.config[SemanticsActions.OnClick].action!!.invoke()
        }
        settle()
        assertTrue("T12-35 : « $name » a son étoile touchée, et n'est pas dans « Favoris » ; à l'écran : ${words()}", name in words())
    }
}
