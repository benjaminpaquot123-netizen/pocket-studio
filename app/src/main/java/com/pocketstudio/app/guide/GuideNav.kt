package com.pocketstudio.app.guide

import com.pocketstudio.app.mixer.Where
import com.pocketstudio.app.ui.AppTab
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.Note
import com.pocketstudio.model.Project
import com.pocketstudio.model.TrackRoles
import com.pocketstudio.model.guide.GuideRoles
import com.pocketstudio.model.guide.GuideTrack
import com.pocketstudio.model.guide.guideTracks
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.songSections

/**
 * Where « Voir le réglage » goes (an option of a card that opens a screen,
 * [com.pocketstudio.model.guide.GuideAction.OPEN]): a screen of the app, then the control lit
 * ([spots], ids of [com.pocketstudio.app.learn.spot], the first one on the screen), or a sheet
 * that is the control itself (the tempo, a track's sounds).
 */
sealed class GuideGo {
    /** Space [tab]; [partsView]: Structure's list of parts; [audioPage]: the Audio tab's page; [mixer]: the mixer's card. */
    data class Tab(
        val tab: AppTab,
        val spots: List<String> = emptyList(),
        val partsView: Boolean = false,
        val audioPage: Int? = null,
        val mixer: Where? = null,
    ) : GuideGo()

    data object Tempo : GuideGo()

    /** « Accords du morceau » (the key is changed there). */
    data object Chords : GuideGo()

    /** « Changer le son » of instrument track [track]. */
    data class Sound(val track: Int) : GuideGo()

    /** G3: the layers of instrument track [track] (its [LayersEditor]). */
    data class Layers(val track: Int) : GuideGo()

    /** The drum kit's sheet. */
    data object Kit : GuideGo()

    /** Audit final: the sheet of drum pad [lane] (its sound only: the rest of the kit stays). */
    data class Pad(val lane: Int) : GuideGo()

    /** Audit final: a 303 line made in the song's key (when it has none), then its sounds (« Générer une ligne Acid 303 »). */
    data object AcidGenerate : GuideGo()

    /** The 303's sounds. */
    data object AcidSound : GuideGo()

    /** Instrument track [track]'s notes (Sons › its piano roll). */
    data class Notes(val track: Int) : GuideGo()

    /** « Ce qui joue », for the whole song. */
    data object WhatPlays : GuideGo()

    /** « Prêt à partager ? ». */
    data object Share : GuideGo()

    data object Video : GuideGo()

    /** G5: the song plays, from about 8 bars before its first Drop ([fromDrop]) or from its start. */
    data class Play(val fromDrop: Boolean) : GuideGo()

    /** G5: the guide the assistant wrote for this song (its pages). */
    data object SongGuide : GuideGo()

    /** G5: the assistant, to choose a style (« Mon premier morceau »'s first step). */
    data object NewStyle : GuideGo()

    /** G5: the Remix (Sons › Remix). */
    data object Remix : GuideGo()

    /** G5: instrument track [track] on the keyboard, « ● Enregistrer ma mélodie » lit ([simple]: the Mode simple's Clavier). */
    data class Record(val track: Int) : GuideGo()
}

object GuideNav {
    /** Every screen the parcours' options can open ([com.pocketstudio.model.guide.GuideAction.spot]). */
    val SPOTS = setOf(
        "tempo", "key", "song.parts", "sounds.track", "sounds.favorite", "sounds.layers", "rhythm.kit", "rhythm.pattern", "rhythm.swing", "song.automation",
        "record.voice", "mixer.master", "mixer.whatplays", "notes.track", "mixer.strip", "share.check", "share.export", "share.video", "acid", "acid.generate",
        // G5: the common cards (« Pour commencer », the Remix) and « Écouter ».
        "new.style", "song.guide", "sounds.main", "record.melody", "remix", GuideViewModel.PLAY,
        // The tutorial: the song's « Ajouter : » buttons.
        "song.add",
        // The tutorial's « Montre-moi » of a part to make: « Ajouter : » first, else where "song.parts" goes.
        "song.make",
    )

    /** The place « touche une partie » lights on « Mon morceau » (an empty song: the first part's, to come). */
    private fun firstPartSpot(p: Project): String {
        val sections = p.songSections()
        sections.take(TOP_LINES).firstOrNull { it.count() == 1 }?.let { return "part_play_${it.first}" }
        return sections.firstOrNull()?.let { "song_section_open_${it.first}" } ?: "part_play_0"
    }

    /** How many lines of the song count as its top: seen together, on a small phone too. */
    private const val TOP_LINES = 2

    /**
     * Where [open] goes in [p], in the Mode simple ([simple]: its four tabs, no mixer: the tracks'
     * volumes are on « Mon morceau », the master on « Envoyer ») or in the full app.
     */
    fun go(open: GuideOpen, p: Project, simple: Boolean): GuideGo {
        val track = trackOf(p, open.target)
        val structure = GuideGo.Tab(AppTab.Morceau, if (simple) listOf("simple_track_*") else listOf("timeline_name_*"))
        return when (open.spot) {
            "tempo" -> GuideGo.Tempo
            "key" -> GuideGo.Chords
            // n° 19: in the Mode simple no switch; an empty song: where parts are added.
            // T12-20: the first part with a line of its own. The first of the song may be folded in its section's line (« Intro ×2 »),
            // that has no ▶ of a part: the Guide then lit the « Ajouter : » buttons for « touche une partie ».
            // REP-CI-42: that one part only, never every part of the song: once the first had scrolled away, the next one, half
            // under the page's head, became the place a tuto step and « Montre-moi »'s finger pointed at (17 courses red).
            // T12-20-SUITE: that part only at the top of the song (its first or second line). Else the song's first line, folded or
            // not: a song with every part folded lit « Ajouter : » again, another a part far below the one just under the eyes.
            "song.parts" -> GuideGo.Tab(AppTab.Morceau, listOf(firstPartSpot(p), "structure_switch", "song_add", "timeline_ruler"), partsView = !simple)
            "song.add" -> GuideGo.Tab(AppTab.Morceau, listOf("song_add"), partsView = !simple)
            "song.make" -> GuideGo.Tab(AppTab.Morceau, listOf("song_add", "part_play_0", "structure_switch", "timeline_ruler"), partsView = !simple)
            "sounds.track", "sounds.favorite" -> soundOf(track) ?: structure
            // G3: an instrument track's layers in their editor; another track's sound as before.
            "sounds.layers" -> track?.key?.takeIf { it.startsWith("inst:") }?.removePrefix("inst:")?.toIntOrNull()?.let { GuideGo.Layers(it) } ?: soundOf(track) ?: structure
            // Audit final: a drum role's card changes that pad's sound, not the whole kit.
            "rhythm.kit" -> track?.key?.takeIf { it.startsWith("pad:") }?.removePrefix("pad:")?.toIntOrNull()?.let { GuideGo.Pad(it) } ?: GuideGo.Kit
            "rhythm.pattern" -> GuideGo.Tab(AppTab.Rythme, listOf("step_cells"))
            // Round 5, B c #23: the swing step showed the grid, its setting far below and never found.
            "rhythm.swing" -> GuideGo.Tab(AppTab.Rythme, listOf(com.pocketstudio.app.rhythm.SWING_SPOT))
            "song.automation" -> if (simple) structure else GuideGo.Tab(AppTab.Mixeur, listOf("mixer_automation"), mixer = Where.Lane(-1))
            "record.voice" -> GuideGo.Tab(AppTab.Audio, listOf("record_start"), audioPage = 0)
            "mixer.master" -> if (simple) GuideGo.Tab(AppTab.Envoyer, listOf("share_go")) else GuideGo.Tab(AppTab.Mixeur, listOf("mixer_master"), mixer = Where.Master)
            "mixer.whatplays" -> GuideGo.WhatPlays
            "notes.track" -> track?.key?.removePrefix("inst:")?.takeIf { track.key.startsWith("inst:") }?.toIntOrNull()?.let { GuideGo.Notes(it) }
                ?: GuideGo.Tab(AppTab.Synthe)
            // Audit final: the volume's button lit (not the line that changes the sound).
            "mixer.strip" -> if (simple) GuideGo.Tab(AppTab.Morceau, listOf("simple_volume_*")) else GuideGo.Tab(AppTab.Mixeur, listOf("console_fader"))
            "share.check", "share.export" -> if (simple) GuideGo.Tab(AppTab.Envoyer, listOf("share_go")) else GuideGo.Share
            "share.video" -> GuideGo.Video
            "acid" -> if (simple) GuideGo.AcidSound else GuideGo.Tab(AppTab.Acide, listOf("acid_generate"))
            "acid.generate" -> if (simple) GuideGo.AcidGenerate else GuideGo.Tab(AppTab.Acide, listOf("acid_generate"))
            GuideViewModel.PLAY -> GuideGo.Play(fromDrop = open.target == "drop")
            "song.guide" -> GuideGo.SongGuide
            "new.style" -> GuideGo.NewStyle
            "remix" -> GuideGo.Remix
            // The acid styles' tune is the 303 (TUTOA-47): with no tune track, its sound is the melody's.
            "sounds.main" -> mainTrackOf(p)?.let { GuideGo.Sound(it) } ?: GuideGo.AcidSound.takeIf { !needsAcidLine(p) } ?: structure
            "record.melody" -> GuideGo.Record(recordTrackOf(p))
            else -> structure
        }
    }

    /**
     * F01 (TUTOB-22): where a tutorial step's « Montre-moi » / « Où ? » goes. Same as [go], but the
     * 303 always opens its own screen (the line is written there), never only its sounds' sheet.
     */
    fun tutoGo(open: GuideOpen, p: Project, simple: Boolean): GuideGo =
        if (open.spot == "acid") GuideGo.Tab(AppTab.Acide, listOf("acid_generate")) else go(open, p, simple)

    /** F01 (SEA-72): the song has no 303 line yet (« Générer une ligne Acid 303 » writes one). */
    fun needsAcidLine(p: Project): Boolean = p.allScenes.none { s -> s.acid.steps.take(s.acid.length).any { it.gate } }

    /** Notes below this pitch (C3) make a track a bass line. */
    private const val BASS_BELOW = 48

    /** The default names of the tracks that carry the tune (the assistant's lead, its counter-melody). */
    private val TUNE_NAMES = setOf("Lead", "Mélodie", "Contre-chant")

    /** The assistant's effect tracks (riser, sub drop, texture): never the tune (TUTOA-47). */
    private val FX_NAMES = setOf(
        com.pocketstudio.model.StarterWizard.RISER_TRACK, com.pocketstudio.model.StarterWizard.OLD_RISER_TRACK,
        com.pocketstudio.model.StarterWizard.SUB_DROP_TRACK, com.pocketstudio.model.StarterWizard.TEXTURE_TRACK,
    )

    /** A track that plays: its French name, its notes in each scene. */
    private class Playing(val id: Int, val name: String, val scenes: List<List<Note>>) {
        val notes: List<Note> = scenes.flatten()

        /** Mostly several notes at once: chords, not a tune (scene by scene: the same tune in two scenes is not played at once). */
        val chords: Boolean get() = notes.size > 2 * scenes.sumOf { s -> s.map { it.start }.distinct().size } - 1
    }

    /** The instrument tracks that play, but the effects' ([FX_NAMES]). */
    private fun playing(project: Project): List<Playing> {
        val scenes = project.allScenes
        return project.instrumentTracks.map { t ->
            Playing(t.id, DefaultNames.french(t.name) ?: t.name, scenes.map { s -> (if (t.id == 0) s.synthNotes else s.trackNotes[t.id])?.notes.orEmpty() })
        }.filter { it.notes.isNotEmpty() && it.name !in FX_NAMES }
    }

    private fun median(notes: List<Note>) = notes.map { it.pitch }.sorted()[notes.size / 2]

    /** Not as low as a bass; a « Basson » may be (C18T-N9, AIL-36: a low bassoon can carry the tune). */
    private fun highEnough(t: Playing) = TrackRoles.isBassoonName(t.name) || median(t.notes) >= BASS_BELOW

    /**
     * The track « Le son de la mélodie » opens (« Ton morceau est prêt », « Change un son »): the
     * instrument track that carries the tune. The one named for it (« Lead », « Mélodie »…) first; else
     * the highest line that is neither a bass nor chords, by its name or its notes; null when no
     * melody plays (C18T-08, V1-068: a pad or a bass opened as « the melody »).
     */
    fun mainTrackOf(project: Project): Int? {
        val tracks = playing(project)
        tracks.firstOrNull { it.name in TUNE_NAMES }?.let { return it.id }
        return tracks.filter { !TrackRoles.isPadName(it.name) && !TrackRoles.isBassName(it.name) && highEnough(it) && !it.chords }
            .maxByOrNull { median(it.notes) }?.id
    }

    /** A melody plays: a track's ([mainTrackOf]), or the 303's line (the acid styles' tune). */
    fun hasTune(p: Project): Boolean = mainTrackOf(p) != null || !needsAcidLine(p)

    /** Where a melody is recorded: on the tune's track; else, as before, the track playing highest, or the first one. */
    private fun recordTrackOf(p: Project): Int {
        mainTrackOf(p)?.let { return it }
        val tracks = playing(p)
        return (tracks.filter { highEnough(it) }.maxByOrNull { median(it.notes) } ?: tracks.maxByOrNull { it.notes.size })?.id
            ?: p.instrumentTracks.firstOrNull()?.id ?: 0
    }

    /** The track [role] is about ([GuideRoles]): the first one of that role, null for the whole song or none. */
    fun trackOf(p: Project, role: String): GuideTrack? =
        if (role.isEmpty() || role == GuideRoles.SONG) null else p.guideTracks().firstOrNull { it.role == role }

    /** The sheet that changes [track]'s sound. */
    private fun soundOf(track: GuideTrack?): GuideGo? {
        val key = track?.key ?: return null
        return when {
            key.startsWith("inst:") -> key.removePrefix("inst:").toIntOrNull()?.let { GuideGo.Sound(it) }
            key == GuideTrack.DRUMS || key.startsWith("pad:") -> GuideGo.Kit
            key == GuideTrack.ACID -> GuideGo.AcidSound
            key.startsWith("audio:") -> GuideGo.Tab(AppTab.Audio, listOf("record_start"), audioPage = 0)
            else -> null
        }
    }
}
