package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.app.rhythm.AloneTarget
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.guide.GuideTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-43: the app's shell (its spaces, « Mes pistes », ●, the tracks' names), one acceptance sentence per test. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-xhdpi")
class C18t43ShellTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun end() {
        NativeEngine.sink = null
        h.finish()
    }

    private fun edit(build: RhythmViewModel.() -> Unit): RhythmViewModel.() -> Unit = { songWithTracks(); build() }

    private fun tap(tag: String) {
        shell.tap(tag)
        shell.idle(400)
    }

    /** « Mes pistes » › the settings of [key]. */
    private fun sheetOf(key: String) {
        tap("simple_volume_$key")
        assertTrue("the sheet of $key", shell.reached(5_000) { shell.has("simple_track_sheet") })
    }

    /** V1-095: « En Pro, je touche l'onglet « Plus » : son menu s'ouvre, même si j'avais laissé une page de réglages ouverte. » */
    @Test
    fun plusOpensItsMenuAfterAPageLeftOpen() {
        h.start()
        tap("tab_Plus")
        tap("tool_Reglages")
        assertFalse("a page is open", shell.has("tool_Midi"))
        tap("tab_Sons")
        tap("tab_Plus")
        assertTrue("Plus shows its menu", shell.has("tool_Midi"))
    }

    /** V1-019: « Je touche « + » sur un pad vide de Pad Live : « Enregistrer ma voix » est proposé. » */
    @Test
    fun anEmptyPadOffersMyVoice() {
        NativeEngine.sink = BenchEngine()
        h.start(launchChoice = true) { session.edit { PadLive.newProject() } }
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        assertTrue("Pad Live opens", shell.reached(30_000) { shell.has("padlive_more") })
        shell.idle(600)
        compose.runOnIdle { h.vm.clearLive(15) }
        assertTrue(shell.reached(5_000) { h.vm.project.value.live.at(15) == null })
        shell.tap("padlive_pad_15")
        assertTrue("the chooser opens", shell.reached(10_000) { shell.has("padlive_pick") })
        assertTrue("« Enregistrer ma voix » is not offered", shell.has("padlive_pick_voice"))
        tap("padlive_pick_voice")
        assertTrue("the microphone's page", shell.reached(5_000) { shell.has("audio_tracks") })
        assertFalse("Pad Live is over it", shell.has("padlive"))
    }

    /** V1-093: « En mode Simple, j'ouvre une piste : je choisis les parties où elle joue, ou un mot m'envoie vers le mode Pro. » */
    @Test
    fun aTracksSheetSaysWhereItsPartsAreChosen() {
        h.start(simple = true)
        sheetOf(h.inst("Basse"))
        assertTrue("nothing about the parts", shell.has("simple_track_parts"))
        tap("simple_track_parts")
        assertFalse("the sheet stays", shell.has("simple_track_sheet"))
        assertTrue("the way to the mode Pro", shell.has("mode_switch"))
    }

    /** V1-072: « Depuis Partager, j'ouvre « Mes pistes » : la voix y est, ou un message dit où la trouver. » */
    @Test
    fun mesPistesSaysWhereTheRemixsVoiceIs() {
        h.start(simple = true, build = edit { session.edit { it.copy(remix = it.remix.copy(setId = "set")) } })
        assertTrue("« Mes pistes » says nothing of the Remix", shell.has("simple_tracks_remix"))
        assertTrue(shell.textOf("simple_tracks_remix"), "voix" in shell.textOf("simple_tracks_remix"))
        tap("simple_tracks_remix")
        assertFalse("still on the song", shell.has("simple_tracks_remix"))
    }

    @Test
    fun controlWithoutARemixMesPistesSaysNothingMore() {
        h.start(simple = true)
        assertTrue(shell.has("simple_tracks"))
        assertFalse(shell.has("simple_tracks_remix"))
    }

    /** V1-165: « Dans Voix, je touche ● : « Que veux-tu enregistrer ? » s'affiche, ou l'écran annonce clairement le micro avant de partir. » */
    @Test
    fun recordAsksInTheVoicePageToo() {
        h.start(simple = true)
        tap("tab_simple_Rythme")
        tap("top_record")
        tap("record_choice_mic")
        // V1-079: « Je touche Micro : je choisis d'abord l'endroit du morceau, puis je lance l'enregistrement. »
        tap("record_place_go")
        if (h.vm.audioRecording.value != null) compose.runOnIdle { h.vm.stopAudioRecording() }
        assertTrue(shell.reached(10_000) { shell.has("audio_tracks") && h.vm.audioRecording.value == null })
        shell.idle(600)
        tap("top_record")
        assertTrue("● records without a word", shell.has("record_choice"))
        assertNull("the microphone is already on", h.vm.audioRecording.value)
    }

    /** V1-165, the Pro's half: one touch still records (KeyActionsGestureTest), so the page says it before. */
    @Test
    fun theProsVoicePageSaysTheDotIsTheMicrophones() {
        h.start(simple = false)
        tap("tab_Sons")
        tap("sons_Audio")
        assertTrue("not a word of the microphone", shell.has("voice_dot_line"))
        assertTrue(shell.textOf("voice_dot_line"), "micro" in shell.textOf("voice_dot_line"))
        val line = shell.bounds("voice_dot_line")!!
        val page = shell.bounds("audio_tracks")!!
        assertTrue("the line $line over the page $page", line.bottom <= page.top + 1f)
        assertNull(h.vm.audioRecording.value)
    }

    /** V1-135: « J'ajoute « Acid 303 » alors qu'elle existe : un message dit qu'elle est déjà là, et sa page s'ouvre. » */
    @Test
    fun addingThe303ThatIsThereSaysSo() {
        h.start(simple = true)
        tap("tab_simple_Clavier")
        tap("track_add")
        tap("track_add_acid")
        assertTrue("its page", shell.has("acid"))
        assertTrue("no word", shell.has("notice"))
        assertTrue(shell.textOf("notice"), "déjà là" in shell.textOf("notice"))
        tap("notice_close")
        assertFalse(shell.has("notice"))
        assertTrue("still its page", shell.has("acid"))
    }

    /** V1-164: « Un seul tambour joue : la liste des pistes dit lequel est écouté seul. » */
    @Test
    fun theListSaysWhichDrumIsHeardAlone() {
        NativeEngine.sink = BenchEngine()
        h.start(simple = true)
        val pad = simpleTracks(h.vm.project.value).first { it.key == "drums" }.pads.first()
        compose.runOnIdle { h.vm.toggleAlone(AloneTarget.ofKey(GuideTrack.pad(pad.lane))) }
        shell.idle(600)
        assertNotNull("a pad is heard alone", h.vm.alone.value)
        val said = shell.textOf("simple_track_drums")
        assertTrue("the drums' line: $said", "Écouté seul : ${pad.name}" in said)
    }

    /** V1-160: « J'ouvre la fiche de la batterie : une ligne explique pourquoi on ne peut ni la renommer ni la supprimer. » */
    @Test
    fun theDrumsSheetSaysWhyItsNameIsFixed() {
        h.start(simple = true)
        sheetOf("drums")
        assertTrue("not a word", shell.has("simple_track_fixed"))
        assertFalse(shell.has("simple_track_delete"))
    }

    /** V1-235: « Je touche « Renommer » : le curseur est dans le champ et le clavier s'ouvre. » (the keyboard: C18t43NameFieldTest) */
    @Test
    fun renamingATrackPutsTheCursorInTheField() {
        h.start(simple = true)
        sheetOf(h.inst("Basse"))
        tap("simple_track_rename")
        assertCursor("simple_track_name_field")
    }

    private fun assertCursor(tag: String) {
        shell.idle(600)
        val field = shell.nodes().first { n -> generateSequence(n) { it.parent }.any { Tour6Shell.tagOf(it) == tag } && n.config.contains(SemanticsProperties.EditableText) }
        assertEquals("the cursor is not in $tag", true, field.config.getOrNull(SemanticsProperties.Focused))
    }

    /** AIL-02: « Je supprime une piste pendant qu'elle enregistre : ma prise n'est pas perdue sans qu'on me le demande. » */
    @Test
    fun aTrackThatRecordsIsNotDeletedWithoutAQuestion() {
        NativeEngine.sink = BenchEngine()
        h.start(simple = true, build = edit { session.edit { it.copy(audioTracks = listOf(AudioTrack(0, "Voix"))) } })
        compose.runOnIdle { h.vm.recordAudio(0) }
        assertTrue("a take runs", shell.reached(5_000) { h.vm.audioRecording.value != null })
        sheetOf("audio:0")
        tap("simple_track_delete")
        assertNotNull("the running take was thrown away without a question", h.vm.audioRecording.value)
        assertTrue("the question", shell.has("delete_take"))
        tap("delete_take_cancel")
        assertNotNull("« Annuler » lets it run", h.vm.audioRecording.value)
        assertEquals(1, h.vm.project.value.audioTracks.size)
        sheetOf("audio:0")
        tap("simple_track_delete")
        tap("delete_take_delete")
        // The take is written first, so that « Annuler » gives it back (C18-morceau-18): the track goes just after.
        assertTrue("then the track goes", shell.reached(10_000) { h.vm.project.value.audioTracks.isEmpty() })
    }

    /** A take that ends while the question shows takes the question away: nothing records any more. */
    @Test
    fun theQuestionGoesWithItsTake() {
        NativeEngine.sink = BenchEngine()
        h.start(simple = true, build = edit { session.edit { it.copy(audioTracks = listOf(AudioTrack(0, "Voix"))) } })
        compose.runOnIdle { h.vm.recordAudio(0) }
        assertTrue("a take runs", shell.reached(5_000) { h.vm.audioRecording.value != null })
        sheetOf("audio:0")
        tap("simple_track_delete")
        assertTrue("the question", shell.has("delete_take"))
        compose.runOnIdle { h.vm.stopAudioRecording() }
        assertTrue("the take ends", shell.reached(10_000) { h.vm.audioRecording.value == null })
        assertTrue("the question stays, and is false", shell.reached(3_000) { !shell.has("delete_take") })
        assertEquals(1, h.vm.project.value.audioTracks.size)
    }

    @Test
    fun controlATrackAtRestIsDeletedAtOnce() {
        h.start(simple = true, build = edit { session.edit { it.copy(audioTracks = listOf(AudioTrack(0, "Voix"))) } })
        sheetOf("audio:0")
        tap("simple_track_delete")
        assertFalse(shell.has("delete_take"))
        assertTrue(h.vm.project.value.audioTracks.isEmpty())
    }

    /** V1-125: « Je lis la visite : elle place ⋮ là où il est et cite seulement ce que son menu contient. » */
    @Test
    fun theVisitSaysTheMenuWhereItIsWithWhatItHolds() {
        h.start(simple = true)
        val more = shell.bounds("thumb_more")!!
        val tabs = shell.bounds("tab_simple_Rythme")!!
        assertTrue("« juste au-dessus des onglets »: $more, the tabs $tabs", more.bottom <= tabs.top + 1f && tabs.top - more.bottom < more.height * 2)
        tap("thumb_more")
        val missing = listOf("plus_projects", "plus_live", "plus_remix", "tool_Reglages", "tool_Aide").filterNot(shell::has)
        assertEquals("the visit names what the menu does not hold", emptyList<String>(), missing)
    }
}
