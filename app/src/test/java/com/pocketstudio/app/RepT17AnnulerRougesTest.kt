package com.pocketstudio.app

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Note
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowToast
import org.robolectric.util.ReflectionHelpers

/**
 * Lot REP-T17-ANNULER, the reds written ahead (docs/lots/REP-ROUGES-APPROOT.md): what takes something away says so and
 * offers « Annuler », one acceptance phrase of the owner's list each, read on the screen (any window). The setups are
 * checked with `check` (« mise en place »): only an assertion that quotes the defect's number is the defect.
 * What each one says today: docs/audits/ultra/rep-rouges-approot-rapport.md.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)  // the texts take their real width
@Config(qualifiers = "w360dp-h780dp")
class RepT17AnnulerRougesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @Before
    fun quiet() = ShadowToast.reset()

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
    }

    // --- What the user sees -----------------------------------------------------------------------

    private fun settle() = repeat(10) { shell.idle(100) }

    private fun setup(ok: Boolean, what: String) = check(ok) { "mise en place : $what ; à l'écran : ${words().take(40)}" }

    private fun tap(tag: String) {
        setup(shell.reached(10_000) { shell.has(tag) }, "« $tag » absent")
        shell.tap(tag)
        settle()
    }

    private fun all(): List<SemanticsNode> {
        val out = mutableListOf<SemanticsNode>()
        fun walk(n: SemanticsNode) { out += n; n.children.forEach(::walk) }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out
    }

    /** Every text on the screen, the windows over it too, and the system's short messages. */
    private fun words(): List<String> =
        all().flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }.filter { it.isNotBlank() } +
            listOfNotNull(ShadowToast.getTextOfLatestToast())

    /** The buttons « Annuler » (and « ↶ Annuler »), not a help sentence that names it (the curve's card has one, gone with it). */
    private fun undos(w: List<String>) = w.count { "Annuler" in it && it.length <= 12 }

    /** After [act]: the texts that were not there before. */
    private fun newWords(before: List<String>): List<String> {
        val left = before.toMutableList()
        return words().filter { !left.remove(it) }
    }

    /** [act] is said by a new text that has every one of [says] (any case), with a new « Annuler » on the screen. */
    private fun assertSaidWithUndo(id: String, what: String, vararg says: Regex, act: () -> Unit) {
        val before = words()
        act()
        fun said() = newWords(before).any { t -> says.all { it.containsMatchIn(t) } }
        val ok = shell.reached(3_000) { said() }
        val new = newWords(before)
        assertTrue("$id : $what : aucune phrase ne le dit ; nouveau à l'écran : ${new.take(8)}", ok)
        assertTrue("$id : $what : la phrase est là, sans « Annuler » ; nouveau à l'écran : ${new.take(8)}", undos(words()) > undos(before))
    }

    private fun re(s: String) = Regex(s, RegexOption.IGNORE_CASE)

    /** Touches the button that carries (or contains) the text or the description [label]. */
    private fun tapLabel(label: String) {
        fun reads(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text == label } ||
            label in n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
        fun find(): SemanticsNode? = all().firstOrNull(::reads)?.let { n ->
            generateSequence(n) { it.parent }.firstOrNull { it.config.getOrNull(SemanticsActions.OnClick) != null }
        }
        setup(shell.reached(5_000) { find() != null }, "« $label » absent")
        compose.runOnUiThread { find()!!.config[SemanticsActions.OnClick].action!!.invoke() }
        settle()
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> flow(name: String): MutableStateFlow<T> =
        RhythmViewModel::class.java.getDeclaredField(name).apply { isAccessible = true }.get(h.vm) as MutableStateFlow<T>

    private fun tone() = Pcm(FloatArray(2 * 9_600) { if (it % 80 < 40) 0.3f else -0.3f }, 2, 48_000)

    // --- The defects ------------------------------------------------------------------------------

    /** T17-38: one touch on a block of the Timeline silences that track in that part. */
    @Test
    fun t17_38_aBlockTouchedSaysTheTrackIsOffInThatPart() {
        h.start()
        tap("thumb_more".takeIf { !shell.has("tab_Structure") } ?: "tab_Structure")
        setup(shell.reached(5_000) { shell.has("timeline_grid") }, "la ligne du temps n'est pas là")
        val key = h.inst("Lead")
        val part = h.vm.project.value.song[1]
        setup(part.plays(key), "la piste joue déjà éteinte")
        assertSaidWithUndo("T17-38", "bloc « Lead » de « Refrain » touché, la piste est éteinte dans cette partie", re("Lead|Refrain"), re("éteint|coup|muet|joue (pas|plus)|retir")) {
            val at = h.clip(1, key)
            val node = compose.onNodeWithTag("timeline_grid")
            val origin = node.fetchSemanticsNode().boundsInRoot.topLeft
            node.performTouchInput { click(at - origin) }
            settle()
            setup(!h.vm.project.value.song[1].plays(key), "le toucher n'a pas éteint la piste")
        }
        // The next touch plays it again, and says that, not « éteinte ».
        compose.runOnUiThread { h.vm.dismissNotice(); h.vm.dismissDone() }
        ShadowToast.reset()
        settle()
        assertSaidWithUndo("T17-38", "bloc « Lead » de « Refrain » touché encore, la piste joue de nouveau", re("Lead|Refrain"), re("rallum|rejou|remis|joue(?!\\w| pas| plus)|plus (éteint|coupé|muet)"), re("^(?!.*(?<!plus )(éteint|coupé|muet)).*$")) {
            val at = h.clip(1, key)
            val node = compose.onNodeWithTag("timeline_grid")
            val origin = node.fetchSemanticsNode().boundsInRoot.topLeft
            node.performTouchInput { click(at - origin) }
            settle()
            setup(h.vm.project.value.song[1].plays(key), "le second toucher n'a pas rallumé la piste")
        }
    }

    /** T17-39: « Effacer » of the Notes page. */
    @Test
    fun t17_39_clearSaysHowManyNotesWent() {
        h.start()
        val lead = h.trackId("Lead")
        compose.runOnUiThread {
            h.vm.selectTrack(lead)
            h.vm.session.edit { p ->
                val clip = p.track(lead).notes.copy(notes = listOf(Note(0, 24, 60), Note(48, 24, 64), Note(96, 24, 67)))
                p.withTrack(p.track(lead).copy(notes = clip))
            }
        }
        settle()
        tap("tab_Sons"); tap("track_$lead"); tapLabel("Notes")
        setup(h.vm.project.value.track(lead).notes.notes.size == 3, "les trois notes ne sont pas là")
        assertSaidWithUndo("T17-39", "« Effacer » dans les Notes, trois notes parties", re("3|trois"), re("note")) {
            tapLabel("Effacer")
            setup(h.vm.project.value.track(lead).notes.notes.isEmpty(), "« Effacer » n'a rien effacé")
        }
    }

    /** T17-40: the trash of a curve. */
    @Test
    fun t17_40_theTrashOfACurveSaysSo() {
        h.start { songWithTracks(); addAutomation(AutoTarget.acid(0)) }
        tap("tab_Mix")
        setup(h.vm.project.value.automation.size == 1, "pas de courbe")
        assertSaidWithUndo("T17-40", "poubelle d'une courbe", re("courbe"), re("retir|supprim|enlev|effac")) {
            tapLabel("Supprimer")
            setup(h.vm.project.value.automation.isEmpty(), "la courbe est toujours là")
        }
    }

    /** T17-40: « Vider » in the lane a knob opened: said over the screen, no sheet left in front of it. */
    @Test
    fun t17_40_emptyingACurveOpenedFromAKnobIsSaidWithNoSheetInFront() {
        h.start { songWithTracks() }
        tap("tab_Mix")
        compose.runOnUiThread { h.vm.automateKnob(AutoTarget.acid(0)); h.vm.setAutomationSongPoint(0, 0, 0.5f); h.vm.setAutomationPoint(0, 0, 0.5f) }
        settle()
        setup(has("automate_sheet"), "la fiche « Automatiser » n'est pas ouverte")
        val curve = h.vm.project.value.automation
        assertSaidWithUndo("T17-40", "« Vider » d'une courbe ouverte depuis un bouton", re("courbe"), re("effac|vid")) {
            tapLabel("Vider")
            setup(h.vm.project.value.automation != curve, "« Vider » n'a rien vidé")
        }
        assertTrue("T17-40 : la fiche reste devant le message et son « Annuler »", !has("automate_sheet"))
        compose.runOnUiThread { h.vm.undo() }
        settle()
        assertEquals("T17-40 : « Annuler » ne rend pas la courbe", curve, h.vm.project.value.automation)
    }

    /** T17-42: a new pattern over the line already written. */
    @Test
    fun t17_42_aNewPatternSaysItTookTheLinesPlace() {
        h.start()
        tap("tab_Sons"); tap("sons_Acide")
        val was = h.vm.project.value.acid
        setup(was.steps.any { it.gate }, "la ligne est vide")
        assertSaidWithUndo("T17-42", "« Génère-moi un pattern » sur une ligne écrite", re("remplac|à la place")) {
            tap("acid_generate")
            setup(h.vm.project.value.acid != was, "la ligne n'a pas changé")
        }
    }

    /** T17-43: a kept sound removed from the sheet of sounds: « Annuler » in that sheet's window, or over it. */
    @Test
    fun t17_43_aKeptSoundRemovedShowsUndoOverTheSheet() {
        h.start()
        compose.runOnUiThread { h.vm.saveAcidFavorite("Ma basse du soir") }
        settle()
        setup(h.vm.favorites.value.acid.any { it.name == "Ma basse du soir" }, "le son n'est pas gardé")
        compose.runOnUiThread { h.vm.dismissNotice(); h.vm.dismissDone() }
        openAcidSounds()
        fun remove() = all().firstNotNullOfOrNull { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.takeIf { "_remove_" in it } }
        if (!shell.has("acid_sounds_shelf_mine")) tap("acid_sounds_back")
        tap("acid_sounds_shelf_mine")
        setup(shell.reached(5_000) { remove() != null }, "pas de « Retirer » sur le son gardé")
        tap(remove()!!)
        setup(h.vm.favorites.value.acid.none { it.name == "Ma basse du soir" }, "le son gardé est toujours là")
        setup(shell.has("acid_sound_sheet"), "la fiche s'est fermée")
        fun rootOf(n: SemanticsNode) = generateSequence(n) { it.parent }.last().id
        val sheet = all().first { it.config.getOrNull(SemanticsProperties.TestTag) == "acid_sound_sheet" }
        val undo = all().filter { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { "Annuler" in it.text } }
        // The windows come in their order: what is in the sheet's window or a later one is not behind it.
        val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().map { it.id }
        setup(roots.indexOf(rootOf(sheet)) > 0, "la fiche n'est pas une fenêtre par-dessus l'appli")
        assertTrue(
            "T17-43 : son gardé supprimé, « Annuler » ne se voit pas sans fermer la fiche (${undo.size} « Annuler », derrière elle)",
            undo.any { roots.indexOf(rootOf(it)) >= roots.indexOf(rootOf(sheet)) },
        )
    }

    private fun openAcidSounds() {
        tap("tab_Structure"); tap("timeline_name_${SongPart.ACID}")
        setup(shell.reached(5_000) { shell.has("acid_sound_sheet") }, "la fiche des sons de l'acide ne s'ouvre pas")
    }

    /** T17-44: « Poser » of the library, on pad 1 that has a sound of mine. */
    @Test
    fun t17_44_poserSaysWhichPadAndWhatItReplaced() {
        NativeEngine.sink = BenchEngine()
        h.appViewModelsOfThisTest()
        h.start()
        compose.runOnUiThread { h.vm.selectPad(0); h.vm.placeOnPad(tone(), "Mon cri") }
        fun sound() = h.vm.project.value.drums.lanes[0].sample?.name
        setup(shell.reached(20_000) { sound() == "Mon cri" }, "mon son n'est pas sur le pad 1")
        compose.runOnUiThread { h.vm.dismissNotice(); h.vm.dismissDone() }
        tap("tab_Sons"); tap("sons_Rythme"); tap("open_library")
        tap("library_folder_Sons intégrés")
        setup(shell.reached(10_000) { shell.has("library_sound_use_0") }, "pas de « Poser »")
        assertSaidWithUndo("T17-44", "« Poser » de la bibliothèque sur le pad 1 (« Mon cri » y était)", re("pad 1(?!\\d)|Kick"), re("Mon cri")) {
            tap("library_sound_use_0")
            setup(shell.reached(20_000) { sound() != "Mon cri" && sound() != null && !shell.has("library") }, "le son n'est pas posé (${sound()})")
            settle()
        }
    }

    /** T17-51: « ■ Tout » of the Live while only the live pads sound. */
    @Test
    fun t17_51_stopAllStopsTheLivePadsWithoutTheTransport() {
        h.start()
        tap("tab_Live")
        setup(shell.reached(5_000) { shell.has("live_stop_all") }, "pas de « ■ Tout »")
        var stopped = false
        h.vm.livePadsSoundingForTest = setOf(1)
        h.vm.liveStoppedForTest = { stopped = true }
        setup(!h.vm.transport.value.playing, "la lecture tourne")
        tap("live_stop_all")
        assertTrue("T17-51 : lecture arrêtée, un pad live joue : « ■ Tout » ne l'arrête pas", shell.reached(3_000) { stopped })
    }

    /** T17-31: Lead plays only in « Drop »; « Intro » is shown. */
    @Test
    fun t17_31_listeningAloneSaysThePartItWentTo() {
        h.start(simple = true)
        val key = h.inst("Lead")
        compose.runOnUiThread { listOf(0, 1).forEach { h.vm.togglePartTrack(it, key) } }
        settle()
        setup(h.vm.project.value.scene == 0 && h.vm.project.value.song.map { it.plays(key) } == listOf(false, false, true), "« Lead » ne joue pas seulement dans « Drop »")
        tap("tab_simple_Mix")
        val before = words()
        // The button's own action: the last strip lies off the screen sideways, a touch at its centre never reached it.
        compose.runOnUiThread { all().first { it.config.getOrNull(SemanticsProperties.TestTag) == "mix_alone_$key" }.config[SemanticsActions.OnClick].action!!.invoke() }
        settle()
        setup(h.vm.project.value.scene == 2, "l'appli n'a pas changé de partie (${h.vm.project.value.scene})")
        shell.reached(3_000) { newWords(before).any { "Drop" in it && it.trim() != "Drop" } }
        val new = newWords(before)
        assertTrue(
            "T17-31 : « Lead » écouté seul, l'appli passe d'« Intro » à « Drop » sans le dire ; nouveau à l'écran : ${new.take(8)}",
            new.any { "Drop" in it && re("partie|passe|joue|écout").containsMatchIn(it) },
        )
    }

    private fun box(tag: String): Rect = all().first { it.config.getOrNull(SemanticsProperties.TestTag) == tag }.boundsInWindow

    /** The whole card of the text [part]: the widest box around it that holds none of [tags] and is not a page. */
    private fun cardOf(part: String, tags: List<String>): Rect? {
        val text = all().firstOrNull { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { part in it.text } } ?: return null
        fun holds(n: SemanticsNode): Boolean = n.config.getOrNull(SemanticsProperties.TestTag) in tags || n.children.any(::holds)
        val page = generateSequence(text) { it.parent }.last().boundsInWindow
        return generateSequence(text) { it.parent }.takeWhile { !holds(it) && it.boundsInWindow.height < page.height / 2 }.last().boundsInWindow
    }

    /** Whatever shows the message (a card, a line): its box is measured. A system message has none: it floats over the buttons. */
    private fun assertNothingUnderTheMessage(id: String, tags: List<String>) {
        val card = cardOf("Le remix joue", tags)
        assertTrue("$id : le message n'est pas dans la page, il flotte par-dessus", card != null)
        val hidden = tags.filter { card!!.overlaps(box(it)) }
        assertTrue("$id : le message $card couvre $hidden", hidden.isEmpty())
    }

    /** T17-57, the Live: its tabs at the foot, and « Écouter » of the take just written. */
    @Test
    fun t17_57_aMessageLeavesTheTabsOfTheLiveFree() {
        h.start()
        tap("tab_Live")
        val tabs = { all().mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }.filter { it.startsWith("live_tab_") }.distinct() }
        setup(shell.reached(5_000) { tabs().size >= 3 }, "les onglets du Live ne sont pas là")
        compose.runOnUiThread { flow<TakeUi>("_take").value = TakeUi.Done(2, 1, 0); h.vm.liveRemixSays("Le remix joue avec tes blocs, dans le tempo du morceau.") }
        settle()
        setup(shell.has("live_take_listen"), "« Écouter » n'est pas là")
        setup(words().any { "Le remix joue" in it }, "le message n'est pas à l'écran")
        assertNothingUnderTheMessage("T17-57 (Live)", tabs() + "live_take_listen")
    }

    /** T17-57, Pad Live: « Écouter » and « Partager » of the take just kept, and its bar. */
    @Test
    fun t17_57_aMessageLeavesListenAndShareOfPadLiveFree() {
        h.start(launchChoice = true) {
            session.edit { p -> PadLive.newProject().let { n -> p.copy(name = n.name, tempoBpm = n.tempoBpm, live = n.live, padLive = n.padLive) } }
        }
        tap("launch_padlive")
        setup(shell.reached(10_000) { shell.has("padlive") }, "Pad Live ne s'ouvre pas")
        compose.runOnUiThread { flow<TakeUi>("_take").value = TakeUi.Done(2, 1, 0) }
        settle()
        setup(shell.has("padlive_perf_listen") && shell.has("padlive_perf_share"), "« Perf gardée » n'est pas là")
        compose.runOnUiThread { flow<String?>("_notice").value = "Le remix joue avec tes blocs, dans le tempo du morceau." }
        settle()
        setup(words().any { "Le remix joue" in it }, "le message n'est pas à l'écran")
        assertNothingUnderTheMessage("T17-57 (Pad Live)", listOf("padlive_perf_listen", "padlive_perf_share"))
    }

    /** T17-131: only the sound of a track changed. */
    @Test
    fun t17_131_undoingASoundSaysTheSound() {
        h.start()
        val lead = h.trackId("Lead")
        compose.runOnUiThread { h.vm.selectTrack(lead) }
        settle()
        val was = h.vm.project.value.track(lead)
        compose.runOnUiThread { h.vm.applySynthPreset(SoundLibrary.SYNTH[5].sound, name = SoundLibrary.SYNTH[5].name) }
        settle()
        val now = h.vm.project.value.track(lead)
        setup(now != was && now.notes == was.notes, "le son seul devait changer")
        compose.runOnUiThread { h.vm.undo() }
        settle()
        val said = h.vm.undoneSaid
        setup(said != null, "l'annulation ne dit rien")
        assertTrue("T17-131 : son d'une piste changé puis annulé, le message dit « $said »", "le son" in said.orEmpty() && "les notes" !in said.orEmpty())
    }

    /** T17-96: a kit over the 16 pads, one of which has a sound of mine. */
    @Test
    fun t17_96_aKitChosenWearsItsNameOrSaysMySoundsStayed() {
        h.start {
            songWithTracks()
            session.edit { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 3) l.copy(sample = PadSample("mine.wav", "Ma voix")) else l })) }
        }
        tap("tab_Sons"); tap("sons_Rythme"); tap("kit_chip")
        tap("kit_choice_builtin:1")
        settle()
        setup(h.vm.project.value.kitVersion == 1 && h.vm.project.value.drums.lanes[3].sample?.name == "Ma voix", "le kit n'est pas choisi")
        if (shell.has("kit_sheet")) { compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }; settle() }
        val chip = shell.textOf("kit_chip")
        val said = listOfNotNull(h.vm.done.value?.toString(), h.vm.notice.value)
        assertTrue(
            "T17-96 : kit « Classique » choisi, la puce dit « $chip » et le message $said ne dit pas que mes sons sont restés",
            "Classique" in chip || (said + words()).any { re("(\\b(tes|mes|ton|mon|propres?)\\b.*\\bsons?\\b|Ma voix).*(rest|gard)|(rest|gard).*(\\b(tes|mes|ton|mon|propres?)\\b.*\\bsons?\\b|Ma voix)").containsMatchIn(it) && !re("pas (été )?(rest|gard)").containsMatchIn(it) || re("(sons?|Ma voix).* pas (été )?(chang|touch)").containsMatchIn(it) },
        )
    }

    /** T17-81 (a doubt): the microphone refused, « Plus tard », then granted. */
    @Test
    fun t17_81_theMicGrantedAfterARefusalStartsTheTake() {
        h.start()
        shadowOf(h.app).denyPermissions(Manifest.permission.RECORD_AUDIO)
        tap("tab_Sons"); tap("sons_Audio")
        if (!has("audio_record_")) tap("audio_add")
        setup(shell.reached(5_000) { has("audio_record_") }, "pas de piste audio")
        val record = tagOf("audio_record_")
        tap(record)
        answer(granted = false)
        setup(shell.reached(5_000) { shell.has("permission_settings") }, "le refus n'ouvre pas l'aide")
        tapLabel("Plus tard")
        setup(!shell.has("permission_settings"), "« Plus tard » ne ferme pas l'aide")
        tap(record)
        setup(!shell.has("permission_settings"), "l'aide est déjà là avant la réponse du système")
        answer(granted = true)
        assertTrue("T17-81 : micro accordé après un refus, l'aide vers les réglages s'ouvre", !shell.has("permission_settings"))
        // No engine under Robolectric: the take asked for says so, and nothing else says it from here.
        assertTrue(
            "T17-81 : micro accordé après un refus, la prise n'est pas lancée ; message : ${h.vm.notice.value}",
            shell.reached(5_000) { h.vm.notice.value.orEmpty().startsWith("Le moteur audio n'a pas démarré") },
        )
        assertTrue("T17-81 : la prise lancée, l'aide vers les réglages s'ouvre", !shell.has("permission_settings"))
    }

    private fun tagOf(prefix: String) = all().firstNotNullOf { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.takeIf { it.startsWith(prefix) } }

    private fun has(prefix: String) = all().any { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(prefix) == true }

    private var answered: Any? = null

    /**
     * The system's question answered, as Android gives it to the app: the Activity first closes its question
     * (`Activity.dispatchRequestPermissionsResult`), then hears the answer. Without the first half, Android turns the
     * next question down at once with an empty answer, which the app reads as a refusal: what the bench's seat saw.
     */
    private fun answer(granted: Boolean) {
        val asked = { shadowOf(compose.activity).lastRequestedPermission }
        setup(shell.reached(5_000) { asked() != null && asked() !== answered }, "le système ne demande pas le micro")
        val req = asked()
        answered = req
        val perms = req.requestedPermissions
        if (granted) shadowOf(h.app).grantPermissions(*perms) else shadowOf(h.app).denyPermissions(*perms)
        val results = IntArray(perms.size) { if (granted) PackageManager.PERMISSION_GRANTED else PackageManager.PERMISSION_DENIED }
        @Suppress("DEPRECATION")
        compose.runOnUiThread {
            ReflectionHelpers.setField(android.app.Activity::class.java, compose.activity, "mHasCurrentPermissionsRequest", false)
            compose.activity.onRequestPermissionsResult(req.requestCode, perms, results)
        }
        settle()
    }

    /** T17-41: « ↺ Tout à zéro » of the simple Mix. */
    @Test
    fun t17_41_allToZeroSaysTheVolumesAreBack() {
        h.start(simple = true)
        compose.runOnUiThread { h.vm.setChannelVolume(0, 0.2f) }
        settle()
        tap("tab_simple_Mix")
        assertSaidWithUndo("T17-41", "« ↺ Tout à zéro » du Mix", re("volume"), re("départ|zéro|début")) {
            tap("mix_reset")
            setup(h.vm.project.value.mixer.channels[0].volume != 0.2f, "le volume n'est pas revenu")
        }
    }

    /** T17-56: the Acide's own record button. */
    @Test
    fun t17_56_recordTheKnobsSaysItIsTheirMoves() {
        h.start()
        tap("tab_Sons"); tap("sons_Acide")
        setup(shell.reached(5_000) { shell.has("record_start") }, "pas de bouton d'enregistrement")
        // Under the page's fold when it opens: into view first, else it has no place on the screen.
        compose.onNodeWithTag("record_start").performScrollTo()
        settle()
        val label = shell.textOf("record_start")
        // The sentence of « ● Enregistrer » further down the page is another button's: it does not name this one.
        val others = "Enregistre tes mouvements de bouton pendant la lecture."
        val bar = box("record_start").let { it.copy(top = it.top - 80f, bottom = it.bottom + 80f, left = 0f, right = 1_000f) }
        val said = all().filter { it.boundsInWindow.overlaps(bar) }
            .flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }.filter { it != others }.distinct()
        assertTrue(
            "T17-56 : sur l'Acide, « $label » ne dit pas que ce sont les mouvements de réglage, pas les notes ; autour du bouton : $said",
            said.any { re("mouvement|réglage").containsMatchIn(it) },
        )
    }
}
