package com.pocketstudio.app

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.click
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.learn.LearnLayer
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.app.ui.AppRoot
import com.pocketstudio.app.synth.NotesView
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowLooper
import org.robolectric.shadows.ShadowToast
import java.util.concurrent.TimeUnit

/**
 * Lot REP-T17-RETOUR, the reds written ahead (docs/lots/REP-ROUGES-APPROOT.md): where Retour leads, one acceptance
 * phrase of the owner's list each, seen on the screen. The setups are checked with `check` (« mise en place »): only an
 * assertion that quotes the defect's number is the defect. What each one says today:
 * docs/audits/ultra/rep-rouges-approot-rapport.md.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)  // the texts take their real width
@Config(qualifiers = "w360dp-h780dp")
class RepT17RetourRougesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @Before
    fun quiet() = ShadowToast.reset()

    @After
    fun end() = h.finish()

    // --- What the user sees -----------------------------------------------------------------------

    private fun settle() = repeat(10) { shell.idle(100) }

    private fun setup(ok: Boolean, what: String) = check(ok) { "mise en place : $what ; à l'écran : ${seen()}" }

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

    private fun seen(): String = words().take(14).toString()

    /** The screen the user is on is the one tagged [tag] (and « Que veux-tu faire ? » does not cover it). */
    private fun on(tag: String): Boolean = shell.reached(3_000) { shell.has(tag) && (tag.startsWith("launch") || !shell.has("launch_page")) }

    private fun play() {
        h.vm.playingForTest = true
        h.vm.togglePlay()
        settle()
        setup(h.vm.transport.value.playing, "la musique ne joue pas")
    }

    private fun assertPlaying(id: String) = assertTrue("$id : le retour a arrêté la musique", h.vm.transport.value.playing)

    /** The « Live » project of Pad Live is the one open. */
    private fun startOnPadLiveProject() = h.start(launchChoice = true) {
        session.edit { p -> PadLive.newProject().let { n -> p.copy(name = n.name, tempoBpm = n.tempoBpm, live = n.live, padLive = n.padLive) } }
    }

    // --- The defects ------------------------------------------------------------------------------

    private fun padLiveFromMyProjects() {
        startOnPadLiveProject()
        tap("launch_projects")
        val card = "project_" + h.vm.projectId
        setup(shell.reached(10_000) { shell.has(card) }, "la carte du projet Live est absente")
        // The top of the card, its name: its middle is its « Partager » button.
        compose.onNodeWithTag(card).performTouchInput { click(Offset(width * 0.25f, height * 0.15f)) }
        settle()
        setup(on("padlive"), "le projet Live de « Mes projets » n'ouvre pas Pad Live")
    }

    /** T17-08, the phone's Retour. */
    @Test
    fun t17_08_backFromPadLiveGivesMyProjectsBack() {
        padLiveFromMyProjects()
        back()
        assertTrue("T17-08 : Pad Live ouvert de « Mes projets », le retour ne rend pas « Mes projets » ; à l'écran : ${seen()}", on("projects"))
    }

    /** T17-08, the page's « ← ». */
    @Test
    fun t17_08_theArrowOfPadLiveGivesMyProjectsBack() {
        padLiveFromMyProjects()
        tap("padlive_back")
        assertTrue("T17-08 : Pad Live ouvert de « Mes projets », « ← » ne rend pas « Mes projets » ; à l'écran : ${seen()}", on("projects"))
    }

    /** T17-08, its other half (true today, to keep): opened from the home screen, it gives the home screen back. */
    @Test
    fun t17_08_padLiveOpenedFromHomeGivesHomeBack() {
        startOnPadLiveProject()
        tap("launch_padlive")
        setup(on("padlive"), "Pad Live ne s'ouvre pas de l'accueil")
        back()
        assertTrue("T17-08 : Pad Live ouvert de l'accueil, le retour ne rend pas l'accueil ; à l'écran : ${seen()}", on("launch_page"))
    }

    /** T17-09. */
    @Test
    fun t17_09_backFromAPartOpenedOnTheTimelineGivesTheTimelineBack() {
        h.start()
        tap("tab_Structure")
        setup(on("timeline_grid"), "la Timeline n'est pas là")
        val at = h.clip(1, SongPart.DRUMS)
        val origin = compose.onNodeWithTag("timeline_grid").fetchSemanticsNode().boundsInRoot.topLeft
        compose.onNodeWithTag("timeline_grid").performTouchInput { doubleClick(at - origin) }
        settle()
        setup(on("rhythm") && !shell.has("timeline_grid"), "l'écran de la partie ne s'ouvre pas")
        back()
        assertTrue("T17-09 : écran de la partie ouvert d'un bloc de la Timeline, le retour ne rend pas la Timeline ; à l'écran : ${seen()}", on("timeline_grid"))
    }

    /** T17-09, a melody's block: its Notes are what the block opened, one Retour gives the timeline back. */
    @Test
    fun t17_09_backFromTheNotesOfABlockGivesTheTimelineBack() {
        h.start()
        openNotesFromTheTimeline()
        back()
        assertTrue("T17-09 : notes ouvertes d'un bloc de la Timeline, le retour ne rend pas la Timeline ; à l'écran : ${seen()}", on("timeline_grid"))
    }

    /** The Notes opened again by hand close first (F131), then the timeline. */
    @Test
    fun t17_09_notesReopenedByHandCloseBeforeTheTimelineComesBack() {
        h.start()
        openNotesFromTheTimeline()
        tap("mode_keyboard")
        tap("mode_notes")
        setup(NotesView.shown, "les notes ne se rouvrent pas")
        back()
        assertTrue("T17-09 : notes rouvertes à la main, le retour ne ferme pas les notes ; à l'écran : ${seen()}", !NotesView.shown && !shell.has("timeline_grid"))
        back()
        assertTrue("T17-09 : le second retour ne rend pas la Timeline ; à l'écran : ${seen()}", on("timeline_grid"))
    }

    private fun openNotesFromTheTimeline() {
        tap("tab_Structure")
        setup(on("timeline_grid"), "la Timeline n'est pas là")
        val key = "inst:" + h.vm.project.value.instrumentTracks.first().id
        val at = h.clip(1, key)
        val origin = compose.onNodeWithTag("timeline_grid").fetchSemanticsNode().boundsInRoot.topLeft
        compose.onNodeWithTag("timeline_grid").performTouchInput { doubleClick(at - origin) }
        settle()
        setup(NotesView.shown && !shell.has("timeline_grid"), "les notes du bloc ne s'ouvrent pas")
    }

    /** T17-10: « Voir le potard » of a curve of the acid line. */
    @Test
    fun t17_10_backFromTheSettingOfACurveGivesTheMixBack() {
        h.start {
            songWithTracks()
            addAutomation(AutoTarget.acid(0))
        }
        setup(h.vm.project.value.automation.size == 1, "la courbe n'est pas faite")
        tap("tab_Mix")
        play()
        tap("auto_show_0")
        setup(!shell.has("automation"), "le réglage de la courbe ne s'ouvre pas")
        back()
        assertTrue("T17-10 : réglage ouvert d'une courbe du Mix, le retour ne rend pas le Mix ; à l'écran : ${seen()}", on("automation"))
        assertPlaying("T17-10")
    }

    /** T17-11. */
    @Test
    fun t17_11_backFromTheTimelineDuringATakeGivesTheScreenOfTheTakeBack() {
        h.start()
        tap("tab_Sons")
        tap("sons_Rythme")
        setup(on("rhythm"), "le Rythme n'est pas là")
        h.vm.recordTake(TakeSource.PADS)
        setup(shell.reached(5_000) { h.vm.recording.value }, "aucune prise en cours")
        settle()
        tap("tab_Structure")
        setup(on("timeline_grid") && h.vm.recording.value, "la Timeline ne s'ouvre pas pendant la prise")
        back()
        assertTrue("T17-11 : Timeline ouverte pendant la prise, le retour ne rend pas l'écran où j'enregistrais ; à l'écran : ${seen()}", on("rhythm"))
        assertTrue("T17-11 : le retour a arrêté l'enregistrement", h.vm.recording.value)
    }

    /** T17-12. */
    @Test
    fun t17_12_backFromTheOtherFilesGivesTheScreenISharedFromBack() {
        h.start()
        tap("tab_Sons")
        tap("sons_Rythme")
        play()
        tap("thumb_share")
        setup(on("share_sheet"), "« Partager » ne s'ouvre pas")
        tap("share_other")
        setup(!shell.has("share_sheet") && !shell.has("rhythm"), "« Autres fichiers » n'ouvre pas le Mix")
        back()
        assertTrue("T17-12 : « Autres fichiers » ouvert de « Partager », le retour ne rend pas l'écran d'où j'ai partagé ; à l'écran : ${seen()}", on("rhythm"))
        assertPlaying("T17-12")
    }

    /** T17-13. */
    @Test
    fun t17_13_backClosesTheGuideThenGivesTheHelpPageBack() {
        h.start()
        tap("tab_Plus")
        tap("tool_Aide")
        setup(on("help_page"), "la page Aide n'est pas là")
        tap("help_steps")
        setup(on("guide_panel"), "le Guide ne s'ouvre pas de la page Aide")
        back()
        setup(!shell.has("guide_panel"), "le retour ne ferme pas le Guide")
        if (!shell.has("help_page")) back()
        assertTrue("T17-13 : Guide ouvert de la page Aide, le retour ne rend pas la page Aide ; à l'écran : ${seen()}", on("help_page"))
    }

    /** T17-14: Plus holds « Ma voix » in the Mode simple. */
    @Test
    fun t17_14_backFromMyVoiceOpenedInPlusGivesPlusBack() {
        h.start(simple = true)
        tap(compose.oneMore())
        tap("plus_voice")
        setup(on("audio_tracks"), "« Ma voix » ne s'ouvre pas")
        back()
        assertTrue("T17-14 : « Ma voix » ouverte de Plus, le retour ne rend pas Plus ; à l'écran : ${seen()}", on("plus"))
    }

    /** T17-15. */
    @Test
    fun t17_15_backFromMyVoiceOpenedAtHomeGivesHomeBack() {
        h.start(simple = true, launchChoice = true)
        tap("launch_voice")
        setup(on("audio_tracks"), "« Enregistrer ma voix » n'ouvre pas la voix")
        back()
        assertTrue("T17-15 : voix ouverte de l'accueil, le retour ne rend pas l'accueil ; à l'écran : ${seen()}", on("launch_page"))
    }

    /** T17-16. */
    @Test
    fun t17_16_closingTheShareSheetGivesMyProjectsBack() {
        h.start(launchChoice = true)
        tap("launch_projects")
        tap("project_share_song")
        setup(on("share_sheet"), "« Partager mon morceau » n'ouvre pas la feuille")
        tap("share_close")
        setup(!shell.has("share_sheet"), "la feuille ne se ferme pas")
        assertTrue("T17-16 : partage ouvert de « Mes projets », la feuille fermée ne rend pas « Mes projets » ; à l'écran : ${seen()}", on("projects"))
    }

    /** T17-20. */
    @Test
    fun t17_20_backFromTheLibraryGivesChangeTheSoundBack() {
        startOnPadLiveProject()
        h.appViewModelsOfThisTest()
        tap("launch_padlive")
        setup(on("padlive"), "Pad Live ne s'ouvre pas")
        tap("padlive_pad_0")
        setup(on("padlive_pick"), "« Changer le son » ne s'ouvre pas")
        val pad = shell.textOf("padlive_pick").let { t -> Regex("pad(?: live)? \\d+", RegexOption.IGNORE_CASE).find(t)?.value }
        tap("padlive_pick_more")
        setup(on("library") && !shell.has("padlive_pick"), "la bibliothèque ne s'ouvre pas")
        // The library is a window of its own: the phone gives it Retour, not the studio under it.
        compose.runOnUiThread { (ShadowDialog.getLatestDialog() as androidx.activity.ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        settle()
        assertTrue("T17-20 : de la bibliothèque, le retour ne rend pas « Changer le son » ; à l'écran : ${seen()}", on("padlive_pick"))
        assertTrue("T17-20 : « Changer le son » n'est plus celui du même pad ($pad)", pad != null && Regex(Regex.escape(pad) + "(?!\\d)", RegexOption.IGNORE_CASE).containsMatchIn(shell.textOf("padlive_pick")))
    }

    /** The app on the activity of now, as MainActivity shows it: opening another song rebuilds the activity. */
    private fun show() {
        val app = RuntimeEnvironment.getApplication()
        val made = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T = modelClass.getConstructor(Application::class.java).newInstance(app)
        }
        compose.runOnUiThread {
            val here = compose.activity
            ViewModelProvider(here, made)[RhythmViewModel::class.java]
            ViewModelProvider(here, made)[ProjectsViewModel::class.java]
            here.setContent { PocketStudioTheme { LearnLayer { AppRoot() } } }
        }
        settle()
    }

    /** [act] opens another song: the activity is rebuilt, and the app shown on the new one. */
    private fun opensAnotherSong(what: String, act: () -> Unit) {
        val old = compose.activity
        act()
        val end = System.currentTimeMillis() + 15_000
        while (compose.activity === old && System.currentTimeMillis() < end) {
            ShadowLooper.idleMainLooper(50, TimeUnit.MILLISECONDS)
            Thread.sleep(5)
        }
        check(compose.activity !== old) { "mise en place : $what n'ouvre pas un autre morceau" }
        show()
    }

    /** T17-59: a song opened from « Mes projets » (not the newest one there), then Pad Live, then home again. */
    @Test
    fun t17_59_continueAfterPadLiveGivesTheLastSongBack() {
        val app = RuntimeEnvironment.getApplication()
        h.start(launchChoice = true)
        show()
        val song = projectCatalog(app).create(Project(name = "Ma chanson d'hier"))
        projectCatalog(app).create(Project(name = "Un brouillon"))
        tap("launch_projects")
        val card = "project_$song"
        // The list is « loading » while the install's first project is checked: up to 2 × 10 s (ProjectsViewModel).
        setup(shell.reached(30_000) { shell.has(card) }, "la carte de « Ma chanson d'hier » est absente")
        compose.onNodeWithTag(card).performScrollTo()
        val at = checkNotNull(shell.bounds(card))
        opensAnotherSong("la carte de « Ma chanson d'hier »") {
            compose.onNodeWithTag(card).performTouchInput { click(Offset(at.width * 0.25f, at.height * 0.15f)) }
        }
        setup(CurrentProject.get(app) == song, "« Ma chanson d'hier » n'est pas le morceau ouvert")
        tap(if (shell.has("thumb_more")) "thumb_more" else "tab_Plus")
        tap("plus_home")
        setup(shell.reached(5_000) { "Ma chanson d'hier" in shell.textOf("launch_name") }, "avant Pad Live, « Continuer » dit « ${shell.textOf("launch_name")} »")
        opensAnotherSong("la carte Pad Live") { shell.tap("launch_padlive") }
        setup(on("padlive") && CurrentProject.get(app) != song, "Pad Live ne s'ouvre pas")
        val padLive = compose.activity
        compose.runOnUiThread { padLive.onBackPressedDispatcher.onBackPressed() }
        val left = System.currentTimeMillis() + 5_000
        while (compose.activity === padLive && !(shell.has("launch_name") && "Ma chanson d'hier" in shell.textOf("launch_name")) && System.currentTimeMillis() < left) {
            ShadowLooper.idleMainLooper(50, TimeUnit.MILLISECONDS)
            Thread.sleep(5)
        }
        if (compose.activity !== padLive) show()  // a way to keep the promise: the song open again as Pad Live is left
        setup(shell.reached(10_000) { shell.has("launch_name") }, "le retour de Pad Live ne mène pas à l'accueil")
        settle()
        val name = shell.textOf("launch_name")
        assertTrue("T17-59 : après Pad Live, « Continuer » n'a pas le nom du dernier morceau écrit dessus ; il dit « $name »", "Ma chanson d'hier" in name)
        shell.tap("launch_continue")
        val end = System.currentTimeMillis() + 15_000
        while (CurrentProject.get(app) != song && System.currentTimeMillis() < end) {
            ShadowLooper.idleMainLooper(50, TimeUnit.MILLISECONDS)
            Thread.sleep(5)
        }
        assertEquals("T17-59 : « Continuer » n'ouvre pas le dernier morceau", song, CurrentProject.get(app))
    }

    /** T17-79. */
    @Test
    fun t17_79_backHidesTheLabelsAndKeepsThePage() {
        h.start()
        tap("tab_Plus")
        tap("tool_Latence")
        setup(on("plus_back"), "la page « Latence » n'est pas là")
        tap("help_labels_button")
        setup(on("help_labels"), "les étiquettes ne s'affichent pas")
        back()
        assertTrue("T17-79 : après le retour, la page n'est plus là ; à l'écran : ${seen()}", shell.has("plus_back"))
        assertTrue("T17-79 : après le retour, les étiquettes sont encore là", !shell.has("help_labels"))
    }

    private fun top(tag: String): Float = checkNotNull(shell.bounds(tag)) { "mise en place : « $tag » absent ; à l'écran : ${seen()}" }.top

    /** T17-22. */
    @Test
    fun t17_22_backFromAPageOfPlusKeepsTheHeightOfTheList() {
        h.start()
        tap("tab_Plus")
        setup(on("tool_Recette"), "Plus n'est pas là")
        val atTop = compose.onNodeWithTag("plus_projects").fetchSemanticsNode().positionInRoot.y
        // Down the list, as a finger does: « Latence » on the screen, the list's start above it.
        compose.onNodeWithTag("plus").performTouchInput {
            down(Offset(centerX, height * 0.8f))
            repeat(8) { moveBy(Offset(0f, -height * 0.06f)); advanceEventTime(50) }
            advanceEventTime(400)
            up()
        }
        settle()
        // The harness brings a half-hidden row up before it touches it: done first, the height is the one left.
        compose.onNodeWithTag("tool_Latence").performScrollTo()
        settle()
        val before = compose.onNodeWithTag("plus_projects").fetchSemanticsNode().positionInRoot.y
        setup(before < atTop - 50f, "la liste de Plus ne descend pas ($atTop, puis $before)")
        tap("tool_Latence")
        setup(on("plus_back"), "« Latence » ne s'ouvre pas")
        val opened = before
        back()
        setup(on("tool_Latence"), "le retour ne rend pas Plus")
        val after = compose.onNodeWithTag("plus_projects").fetchSemanticsNode().positionInRoot.y
        assertEquals("T17-22 : de retour de « Latence », la liste de Plus n'est plus à la même hauteur (elle est remontée)", opened, after, 4f)
        // Opened again from the bar, it starts at its top.
        tap("tab_Mix")
        tap("tab_Plus")
        assertEquals("T17-22 : rouverte, la liste de Plus n'est pas en haut", atTop, compose.onNodeWithTag("plus_projects").fetchSemanticsNode().positionInRoot.y, 4f)
    }

    /** T17-72. */
    @Test
    fun t17_72_theSettingsHoldTheDeviceSettingsToo() {
        h.start()
        tap("tab_Plus")
        tap("tool_Reglages")
        setup(on("settings"), "Réglages n'est pas là")
        val said = words().map { it.lowercase() }
        val missing = listOf("Latence", "Lecture en arrière-plan", "Son de test", "Clavier MIDI").filter { w -> said.none { it.startsWith(w.lowercase()) } }
        assertEquals("T17-72 : absents de Réglages", emptyList<String>(), missing)
    }

    // --- Found by the fresh review of the lot -------------------------------------------------------

    /** T17-10, its other ways in: the Mode simple's own link of a voice (its row in « Mon morceau »). */
    @Test
    fun t17_10_backFromAVoiceOpenedInTheModeSimpleGivesTheSongBack() {
        h.start(simple = true) { songWithTracks(); addAudioTrack() }
        tap("tab_simple_Morceau")
        val row = "simple_track_audio:" + h.vm.project.value.audioTracks.last().id
        setup(shell.has(row), "la voix n'a pas sa ligne dans « Mon morceau »")
        play()
        compose.onNodeWithTag(row).performScrollTo()
        tap(row)
        setup(!shell.has(row), "la piste de la voix ne s'ouvre pas")
        back()
        assertTrue("T17-10 : voix ouverte de « Mon morceau » en Mode simple, le retour ne le rend pas ; à l'écran : ${seen()}", on(row))
        assertPlaying("T17-10")
    }

    /** T17-12, shared from « Mes projets » in the Mode simple: them again, and the mode with them. */
    @Test
    fun t17_12_backFromTheOtherFilesGivesMyProjectsBackInTheModeSimple() {
        h.start(simple = true, launchChoice = true)
        tap("launch_projects")
        tap("project_share_song")
        setup(on("share_sheet"), "« Partager mon morceau » n'ouvre pas la feuille")
        tap("share_other")
        setup(!SettingsStore.state.value.simpleMode, "« Autres fichiers » ne passe pas en mode complet")
        back()
        assertTrue("T17-12 : « Autres fichiers » ouvert de « Mes projets », le retour ne les rend pas ; à l'écran : ${seen()}", on("projects"))
        assertTrue("T17-12 : de retour à « Mes projets », le Mode simple est perdu", SettingsStore.state.value.simpleMode)
    }

    /** T17-12, « Envoyer » of the Mode simple: its « Modifier le morceau » is a button too. */
    @Test
    fun t17_12_backFromChangeTheSongGivesTheSendPageBack() {
        h.start(simple = true) { songWithTracks(); session.edit { it.copy(song = emptyList()) } }
        tap("tab_simple_Envoyer")
        setup(on("share_fix_structure"), "« Modifier le morceau » n'est pas offert")
        compose.onNodeWithTag("share_fix_structure").performScrollTo()
        tap("share_fix_structure")
        setup(!shell.has("share_fix_structure"), "« Modifier le morceau » n'ouvre rien")
        back()
        assertTrue("T17-12 : « Modifier le morceau » touché dans « Envoyer », le retour ne rend pas « Envoyer » ; à l'écran : ${seen()}", on("share_fix_structure"))
    }

    /** T17-08: the music of Pad Live stops with it, as it did on the way home. */
    @Test
    fun t17_08_theMusicOfPadLiveStopsOnTheWayToMyProjects() {
        padLiveFromMyProjects()
        play()
        tap("padlive_back")
        setup(on("projects"), "« ← » ne rend pas « Mes projets »")
        assertTrue("T17-08 : de retour à « Mes projets », la musique de Pad Live joue encore", shell.reached(5_000) { !h.vm.transport.value.playing })
    }

    // --- Found by the second fresh review -----------------------------------------------------------

    /** T17-11, the « ● »: « Pads » and « Clavier » open their screen for the take, Retour gives back where « ● » was touched. */
    @Test
    fun t17_11_backFromTheTakeOfThePadsGivesTheSongBack() = backFromTheTake("tab_simple_Morceau", "record_choice_pads", "simple_tracks")

    @Test
    fun t17_11_backFromTheTakeOfTheKeysGivesTheSongBack() = backFromTheTake("tab_simple_Morceau", "record_choice_keys", "simple_tracks")

    private fun backFromTheTake(tab: String, choice: String, screen: String) {
        h.start(simple = true) { songWithTracks() }
        tap(tab)
        setup(on(screen), "« Mon morceau » n'est pas là")
        tap("top_record")
        tap(choice)
        setup(!shell.has(screen) && shell.reached(5_000) { h.vm.recording.value }, "« ● » n'ouvre pas la prise")
        back()
        assertTrue("T17-11 : prise ouverte par « ● » depuis « Mon morceau », le retour ne le rend pas ; à l'écran : ${seen()}", on(screen))
        assertTrue("T17-11 : le retour a arrêté l'enregistrement", h.vm.recording.value)
    }

    /** T17-10, « Ce qui joue » › « Modifier » of a curve: the Mix, then the song again. */
    @Test
    fun t17_10_backFromWhatPlaysGivesTheSongBack() {
        h.start { addAutomation(AutoTarget.acid(0)) }
        tap("tab_Structure")
        tap("structure_parts")
        compose.onNodeWithTag("song_what_plays").performScrollTo()
        tap("song_what_plays")
        setup(on("what_plays"), "« Ce qui joue » ne s'ouvre pas")
        val row = "act_lane_0_go"
        setup(shell.has(row), "la courbe n'a pas son « Modifier »")
        compose.onNodeWithTag(row).performScrollTo()
        tap(row)
        setup(on("automation"), "« Modifier » n'ouvre pas le Mix")
        back()
        assertTrue("T17-10 : « Modifier » touché dans « Ce qui joue », le retour ne rend pas Structure ; à l'écran : ${seen()}", on("song_what_plays"))
    }

    /** T17-10, « Jouer ce pad au clavier ». */
    @Test
    fun t17_10_backFromThePadOnTheKeyboardGivesTheRythmeBack() {
        h.start { session.edit { it.copy(drums = it.drums.withSample(0, PadSample(file = "absent.wav", name = "Clap"))) } }
        tap("tab_Sons")
        tap("sons_Rythme")
        h.vm.selectPad(0)
        settle()
        compose.onNodeWithTag("pad_to_keyboard").performScrollTo()
        tap("pad_to_keyboard")
        setup(!shell.has("rhythm"), "« au clavier » n'ouvre pas le Synthé")
        back()
        assertTrue("T17-10 : pad ouvert au clavier, le retour ne rend pas le Rythme ; à l'écran : ${seen()}", on("rhythm"))
    }

    /** T17-13: the Guide over a page opened by a link closes before the page. */
    @Test
    fun t17_13_backClosesTheGuideBeforeTheVoicePage() {
        h.start {
            session.edit { it.copy(song = emptyList(), audioTracks = listOf(AudioTrack(0, "Voix", clip = AudioClip("absent.wav", "Voix", seconds = 2.0, song = true)))) }
        }
        tap("tab_Structure")
        tap("laid_audio_" + h.vm.project.value.audioTracks.last().id)
        setup(on("audio_tracks"), "la voix ne s'ouvre pas")
        tap("guide_bar")
        setup(on("guide_panel"), "le Guide ne s'ouvre pas")
        back()
        assertTrue("T17-13 : Guide ouvert sur la voix, le retour ne le ferme pas", !shell.has("guide_panel"))
        assertTrue("T17-13 : le retour a quitté la voix avec le Guide ; à l'écran : ${seen()}", on("audio_tracks"))
    }
}
