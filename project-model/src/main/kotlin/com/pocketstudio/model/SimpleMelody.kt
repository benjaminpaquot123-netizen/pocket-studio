package com.pocketstudio.model

/**
 * The Mode simple's « ● Enregistrer ma mélodie » (audit final, 01 M3 and 05 #5): the melody goes on
 * a track of its own, « Ma mélodie » (saved in French, translated at display), never over the
 * assistant's riff nor into the bass of a song without a lead. It sounds as the song's melody track
 * when there is one, else as a new melody track of the style. Once a take is written, it plays
 * through the whole song: every part where the track has nothing of its own plays the part it was
 * recorded in ([spread]).
 */
object SimpleMelody {
    const val NAME = "Ma mélodie"

    /** The project's « Ma mélodie » track (the last one), null when there is none yet. */
    fun trackOf(p: Project): Int? = p.tracks.lastOrNull { it.name == NAME }?.id

    /**
     * [p] with a new, empty « Ma mélodie » track: the sound (and effects) of track [like] when it
     * exists, else a melody sound for [style]. It does not follow the song's chords (its notes are
     * the user's). Null when the eight tracks are taken.
     */
    fun add(p: Project, like: Int?, style: StarterWizard.Style?): Project? {
        val model = like?.takeIf { p.instrumentTracks.any { t -> t.id == it } }
        // C18-rythme-137: only the deleted first track's place is left, where no copy goes: a new track, then the model's sound.
        val next = model?.let { p.duplicateTrack(it) }
            ?: NewTracks.add(p, TrackKind.Melody, style)?.let { q -> if (model == null) q else withSoundOf(q, model, newIn(p, q)) }
            ?: return null
        val id = newIn(p, next)
        val t = next.track(id)
        // C18-rythme-139: no longer than the part shown (the first track added has 16 steps, more than a 3/4 bar).
        val steps = p.currentSceneContent().emptyClip(t.notes.steps).steps
        val ch = InstrumentTrack.mixerChannel(id)
        return next.withTrack(t.copy(name = NAME, notes = NoteClip(steps = steps), followChords = false))
            .copy(
                // C18-rythme-139: each part stays as long as it was before the track (the copy of a track without notes there has 16 steps, more than a 3/4 bar).
                scenes = next.scenes.mapIndexed { i, s ->
                    val of = p.scenes.getOrNull(i) ?: s
                    if (id == 0) s.copy(synthNotes = of.emptyClip(s.synthNotes.steps)) else s.copy(trackNotes = s.trackNotes + (id to of.emptyClip(s.trackNotes[id]?.steps ?: steps)))
                },
                // Lot C18T-61 (C18-rythme-286): the song's melody muted to play one's own: this one is heard at once.
                mixer = next.mixer.copy(channels = next.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(mute = false) else c }),
            )
    }

    /** The track of [next] that [p] has not: 0, the first one, when it took a deleted first track's place. */
    private fun newIn(p: Project, next: Project): Int = next.tracks.firstOrNull { t -> p.tracks.none { it.id == t.id } }?.id ?: 0

    /**
     * [p] with track [to] sounding as track [from] (its engine, patches, instrument and layers);
     * its name, notes and effects stay. DIALOG-131: the sound chosen on the melody track after
     * « Ma mélodie » was made is the one the next take plays.
     */
    fun withSoundOf(p: Project, from: Int, to: Int): Project {
        if (from == to) return p
        val src = p.instrumentTracks.firstOrNull { it.id == from } ?: return p
        val dst = p.instrumentTracks.firstOrNull { it.id == to } ?: return p
        val next = dst.copy(engine = src.engine, synth = src.synth, plaits = src.plaits, instrument = src.instrument,
            sampled = src.sampled, multi = src.multi, voice808 = src.voice808, layers = src.layers)
        return if (next == dst) p else p.withTrack(next)
    }

    /**
     * After a take on track [id] in scene [scene]: each song part where the track has no notes to
     * play takes them from [scene] (« ma mélodie » heard through the song, not only where its part
     * comes back). Parts where the track has notes of its own, or mutes it, stay as they are. The part
     * recorded in plays its own take, even when an earlier take's [spread] made it play another's
     * (lot C18T-61, C18-rythme-82).
     */
    fun spread(p: Project, id: Int, scene: Int): Project {
        if (p.instrumentTracks.none { it.id == id } || scene !in p.allScenes.indices) return p
        fun silent(s: Int) = s !in p.allScenes.indices || p.sceneView(s).track(id).notes.notes.isEmpty()
        if (silent(scene)) return p
        val key = SongPart.inst(id)
        val song = p.song.map { part ->
            val plays = part.sceneFor(key)
            when {
                plays == scene -> part
                part.scene == scene -> part.copy(play = part.play - key)
                !silent(plays) -> part
                else -> part.copy(play = part.play + (key to scene))
            }
        }
        return if (song == p.song) p else p.copy(song = song)
    }
}
