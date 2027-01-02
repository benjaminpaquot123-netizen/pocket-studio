package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Project
import com.pocketstudio.model.StudioDrums
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sampleFiles

// Kit put in place. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * The 16 pads with [pads]' sounds (pad, sound), the others back to the kit's voices: one undo step. The kit named [name] said done.
 * S02: no pad keeps the voice of the kit before, but the song's own bass (C18-rythme-364): the 808 the song plays stays on
 * its pad, and a rumble the song plays on a pad the kit leaves free; both said (S-87-4).
 * The sounds of a kit given up before this one leave memory (S-72-2); those of the kit replaced stay, for Annuler.
 */
internal fun RhythmViewModel.putKit(pads: List<Pair<Int, PadSample>>, name: String) {
    val before = session.undoTop
    val heardBefore = project.value.sampleFiles
    val bass = keepsBass808(project.value)
    val byLane = pads.toMap().let { if (bass) it - StudioDrums.LANE_808 else it }
    session.edit { p ->
        p.copy(
            drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> l.copy(sample = byLane[i]) }),
            padVoices = p.padVoices.filter { (lane, voice) ->
                if (lane == StudioDrums.LANE_808 && bass) true
                else voice.kind == PadVoice.RUMBLE && lane !in byLane && playsPad(p, lane)
            },
        )
    }
    pushPads()
    if (NativeEngine.isAvailable) pushPadVoices(project.value)
    padSamples.prune(project.value.sampleFiles + heardBefore + exportHold?.project?.sampleFiles.orEmpty())
    val pad808 = StudioDrums.LANE_808 + 1
    val rumble = project.value.padVoices.filterValues { it.kind == PadVoice.RUMBLE }.keys.minOrNull()?.plus(1)
    sayDone(
        when {
            bass && rumble != null ->
                tr("Fait : kit %1\$s. Ta basse 808 reste sur le pad %2\$d, ton « Rumble » sur le pad %3\$d.", name, pad808, rumble)
            bass -> tr("Fait : kit %1\$s. Ta basse 808 reste sur le pad %2\$d.", name, pad808)
            rumble != null -> tr("Fait : kit %1\$s. Ton « Rumble » reste sur le pad %2\$d.", name, rumble)
            else -> tr("Fait : kit %s sur les 16 pads", name)
        },
        before,
    )
}

/** Whether the song's bass is the 808 on its pad: its voice there, no sound over it, and hits written for it. */
private fun keepsBass808(p: Project): Boolean =
    p.padVoices[StudioDrums.LANE_808]?.kind == PadVoice.BASS_808 &&
        p.drums.lanes[StudioDrums.LANE_808].sample == null && playsPad(p, StudioDrums.LANE_808)

/** Whether a scene of [p] has a hit written on pad [lane]. */
private fun playsPad(p: Project, lane: Int): Boolean =
    p.drums.lanes[lane].hits.isNotEmpty() || p.allScenes.any { it.drums.lanes[lane].hits.isNotEmpty() }
