package com.pocketstudio.app.rhythm

import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.rhythm.RhythmViewModel.TempoSet
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Remix
import com.pocketstudio.model.Scale
import com.pocketstudio.model.hasMusicOfItsOwn
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.onlyPassage
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.remixOverrunSeconds
import com.pocketstudio.model.withRemixPlaced
import com.pocketstudio.model.withSongSections

// Choose the song of the Remix. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * The project plays a separated song along. One undo step. A project with music of its own keeps
 * its tempo and its key: the song follows the project's tempo (stretched, its pitch kept; remix
 * lot 1: Sarah's and Mehdi's jump up went from 174 to 120 BPM and changed key without a word).
 * An empty project takes the song's tempo and key. Returns true when the project took them.
 * [heard]: the parts the user kept on while listening (« Voix » alone): the others come in muted.
 */
internal fun RhythmViewModel.useSongBody(
    set: StemSet, heard: List<Boolean>?,
    choice: com.pocketstudio.model.SongImport?, sections: List<com.pocketstudio.model.SongSection>,
    /** Audit ultra round 1, n° 1: « Découper ce que je veux »: every part muted (a store of sounds, as « Dans un nouveau projet »). */
    asSource: Boolean,
): Boolean {
    val info = set.info
    val before = project.value
    // C18-remix-174: the song it plays already: its cells, volumes, cuts and place are the user's, never made anew.
    val same = set.id == before.remix.setId
    if (same && choice == null) {
        StemStore.pin(getApplication(), set.id)
        pushRemix()  // separated again after it was lost: read now
        return before.remix.followTempo
    }
    // Step 5c: « Mettre Boys dans mon projet » says it (its defaults follow the same rule).
    val adopts = choice?.takeTempo ?: !before.hasMusicOfItsOwn()
    val setKey = choice?.setKey ?: adopts
    val place = choice?.place ?: com.pocketstudio.model.SongPlace.Whole
    // Step 4e: the song sets the tempo of a project without one (« Tempo calé sur Boys »).
    val lead = if (adopts) com.pocketstudio.model.AutoTempo.leadFor(before.copy(remix = Remix()), set.name, info.bpm) else null
    // Everything in one undo step (« Annuler » takes it all back).
    session.edit("remix") { p ->
        val stems = when {
            asSource -> List(Remix.STEMS) { com.pocketstudio.model.StemMix(mute = true) }
            place == com.pocketstudio.model.SongPlace.VoiceOnly -> Remix.stemsHeard(listOf(false, false, false, true))
            else -> Remix.stemsHeard(heard)
        }
        // C18-remix-58: the cells of the Live hold sounds of their own: another song leaves them.
        var remix = if (!same) Remix(set.id, set.name, info.bpm, info.firstBeat, seconds = set.seconds, stems = stems, cells = p.remix.cells)
        else if (place == com.pocketstudio.model.SongPlace.VoiceOnly) p.remix.copy(stems = p.remix.stems.zip(stems) { mine, asked -> mine.copy(mute = asked.mute) })
        else p.remix
        if (place == com.pocketstudio.model.SongPlace.Passage && choice != null) remix = choice.inSongBars(p.beatsPerBar).let { remix.onlyPassage(it.fromBar, it.bars) }
        val keyed = if (setKey) info.root?.let { inKey(p, Harmony(it, if (info.minor) Scale.Minor else Scale.Major)) } ?: p else p
        val put = if (!adopts) keyed.copy(remix = remix.copy(followTempo = info.bpm > 0))
        else (lead?.let { com.pocketstudio.model.AutoTempo.led(keyed, it) } ?: keyed).copy(
            // A loop set the tempo already (a live pad): it stays, the song is stretched to it (unless asked).
            tempoBpm = if (info.bpm > 0 && (before.tempoLead == null || choice?.takeTempo == true)) info.bpm else p.tempoBpm,
            // It follows the tempo from then on: « − BPM + » on the Live moves it too.
            remix = remix.copy(followTempo = info.bpm > 0),
        )
        // Step 5a: in the song's structure too (a part as long as it when the song has none);
        // step 5c: or its parts as bricks.
        // Relecture tour 1, M2: « Découper ce que je veux » only keeps the song as a store of sounds,
        // a project in a loop stays a loop (no 90-bar part made for it).
        val placed = if (asSource) put.copy(remix = put.remix.copy(placed = true)) else put.withRemixPlaced()
        if (choice?.bricks == true && place != com.pocketstudio.model.SongPlace.Passage) {
            // The bricks place the song at the start themselves.
            placed.copy(remix = placed.remix.copy(anchored = false)).withSongSections(sections) ?: placed
        } else placed
    }
    if (lead != null && kotlin.math.abs(lead.bpm - before.tempoBpm) >= 0.05) _tempoSet.value = TempoSet(lead.name, lead.bpm, before.tempoBpm)
    // Lot 6, R4 (seats B a #38, G a #12): a song longer than the project is said when it is chosen, not only in
    // « Prêt à partager ? » (its end is cut in the file; that sheet offers the two fixes).
    // Control seat B a-4 (A6, screens 37-39): a loop made as long as the song (it had no song) is said too.
    val made = project.value
    if (before.song.isEmpty() && made.song.isNotEmpty() && made.remixOverrunSeconds() <= 0) {
        val steps = made.song.sumOf { made.partSteps(it).toLong() }
        _notice.value = tr("Ta boucle devient un morceau aussi long que la chanson (%s). ↶ Annuler la remet comme avant.",
            com.pocketstudio.app.export.shareClock(kotlin.math.ceil(steps * 15.0 / made.tempoBpm.coerceAtLeast(1.0)).toInt()))
    } else sayRemixPastEnd()
    StemStore.pin(getApplication(), set.id)
    if (!NativeEngine.isAvailable) return adopts
    NativeEngine.setTempo(project.value.tempoBpm)
    NativeEngine.setAcidRoot(project.value.acid.root)
    // C18-rythme-105: the loops that follow the tempo take the song's, as after « − BPM + » (pushTempo).
    val now = project.value
    if (now.tempoBpm != before.tempoBpm && (now.audioTracks.any { it.clip?.follows == true || it.clip?.once == true } || now.live.all.any { it?.follows == true })) {
        pushAudio()
        pushLive()
    }
    if (project.value.drums.lanes.any { (it.sample?.fitBeats ?: 0) > 0 }) pushPads()
    pushRemix()
    return adopts
}
