package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.GIVEN_MAX
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.GIVEN_NAMES
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.NAME_MAX
import com.pocketstudio.app.rhythm.RhythmViewModel.KeptNameClash
import com.pocketstudio.app.synth.TURNED_KNOBS
import com.pocketstudio.app.synth.nearLibrarySound
import com.pocketstudio.app.synth.turnedKnobs
import com.pocketstudio.model.Favorites
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.NamedSound
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.keptFx
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.map

// Names of the kept sounds and the messages about them. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Audit ultra round 2 (n° 17, seat B d: a track's sound changed or a track deleted said nothing): said as « Fait : … »
 * is, with « Annuler » beside it ([done], [com.pocketstudio.app.ui.DoneBar]).
 */
internal fun RhythmViewModel.saidDone(text: String) {
    _done.value = text
}

/**
 * Audit ultra round 2 (n° 17, seats B d and B c: « Synthé » after « Basse sub », « Piste 2 » after « Sub House Ben »):
 * a track still under a name the app gave it (« Synthé », « Piste 2 », a sound's name) takes its new sound's; a name
 * the user typed stays.
 */
// Round 3 (n° 26, seat C c): a role's name (« Mélodie », « Basse ») stays: the melody is still found as the melody.
internal fun RhythmViewModel.followingName(t: InstrumentTrack, sound: String): String {
    val given = com.pocketstudio.model.DefaultNames.isDefault(t.name) || t.name in keptSoundNames() || t.name in givenNames() ||
        t.name in listOfNotNull(t.sampled.name, t.instrument?.name, t.multi.name).map { it.take(NAME_MAX) }
    if (sound.isBlank() || !given || com.pocketstudio.model.DefaultNames.isRole(t.name)) return t.name
    return sound.take(NAME_MAX).also { rememberGiven(listOf(it)) }
}

internal fun RhythmViewModel.keptSoundNames(): Set<String> = keptNames(_favorites.value)

internal fun RhythmViewModel.keptNames(f: Favorites): Set<String> = (f.synth.map { it.name } + f.plaits.map { it.name }).toSet()

/**
 * C18-rythme-133, 169: the names the app gave to tracks (a General MIDI instrument since left, a kept sound since
 * deleted), the latest last: such a track still takes its next sound's name, the app closed and opened again included.
 */
internal fun RhythmViewModel.givenNames(): List<String> = givenPrefs.getString(GIVEN_NAMES, null)?.split('\n').orEmpty()

internal fun RhythmViewModel.rememberGiven(names: Collection<String>) {
    val fresh = names.map { it.replace('\n', ' ') }.filter { it.isNotBlank() && !com.pocketstudio.model.DefaultNames.isDefault(it) }
    if (fresh.isEmpty()) return
    val had = givenNames()
    if (had.containsAll(fresh)) return
    givenPrefs.edit().putString(GIVEN_NAMES, (had - fresh.toSet() + fresh).takeLast(GIVEN_MAX).joinToString("\n")).apply()
}

internal fun RhythmViewModel.dismissNoticeBody() {
    _notice.value = null
    _noticeLengthen.value = null
    favoritesDelete = null
}

// --- G3: a track's sheet, « Ailleurs ? » -------------------------------------------------------

/**
 * « Copier cette chaîne sur… »: the effects and sends of track [from] on track [to] (Guide track
 * keys: "inst:3", "pad:0"…), one undo step, kept in [to]'s history; refused and said when it is
 * already the same or past the engine's long effects.
 */
internal fun RhythmViewModel.copyChainBody(from: String, to: String) {
    val out = com.pocketstudio.model.guide.GuideActions.tryCopyChain(project.value, from, to, System.currentTimeMillis())
    out.problem?.let { _notice.value = it }
    if (out.project === project.value) return
    session.edit { out.project }
    pushMixer()
    pushAutomation()
    _notice.value = tr("Chaîne copiée. Annuler, ou « Ramener » dans la fiche, la retire.")
}

// --- Audit ultra round 1, n° 35 (seat D c): a kept sound with its effects, a name of its own, never twice ---

/** Track [id]'s effects, as a kept sound takes them along (null: none). */
internal fun RhythmViewModel.keptFxOf(id: Int): com.pocketstudio.model.Channel? =
    project.value.mixer.channels.getOrNull(InstrumentTrack.mixerChannel(id))?.keptFx()

/** The name of the kept synth sound that is track [id]'s sound with its effects now, every setting the same (C18-rythme-128); null: none is. */
internal fun RhythmViewModel.keptSynthNameBody(id: Int): String? {
    if (!hasTrack(id)) return null
    val t = project.value.track(id)
    val fx = keptFxOf(id)
    return _favorites.value.synth.firstOrNull { k -> k.fx == fx && k.sound.sanitized() == t.synth.sanitized() }?.name
}

/** The name of the kept Plaits sound that is track [id]'s sound with its effects now (null: none is). */
internal fun RhythmViewModel.keptPlaitsNameBody(id: Int): String? {
    if (!hasTrack(id)) return null
    val t = project.value.track(id)
    val fx = keptFxOf(id)
    return _favorites.value.plaits.firstOrNull { k -> k.fx == fx && k.sound.sanitized() == t.plaits.sanitized() }?.name
}

/**
 * DIALOG-82: the name track [id]'s sound was kept under, synth or Plaits (null: not a kept sound). V2-345: a few settings
 * turned since, it is still said, marked « modifié » by [EDITED] ([nearKeptName]); [keptSynthNameBody] stays the exact sound's.
 */
internal fun RhythmViewModel.keptSoundNameBody(id: Int): String? {
    if (!hasTrack(id)) return null
    val t = project.value.track(id)
    if (t.instrument != null) return null
    return when (t.engine) {
        InstrumentTrack.ENGINE_SYNTH -> keptSynthName(id) ?: nearKeptName(t, _favorites.value.synth) { k ->
            // A library sound, whatever its volume, is that one: only a kept sound no further from it than its volume is near.
            val same = turnedKnobs(k.tone(), t.synth.tone()) == 0
            if (!same && SoundLibrary.SYNTH.any { turnedKnobs(it.sound.tone(), t.synth.tone()) == 0 }) Int.MAX_VALUE
            else turnedKnobs(k.sanitized().values, t.synth.sanitized().values)
        }
        // Another Plaits model is another sound.
        InstrumentTrack.ENGINE_PLAITS -> keptPlaitsName(id) ?: nearKeptName(t, _favorites.value.plaits) { k ->
            if (k.model != t.plaits.model) Int.MAX_VALUE else turnedKnobs(k.sanitized().engineValues(), t.plaits.sanitized().engineValues())
        }
        else -> null
    }
}

/** A synth sound's settings, its volume aside. */
private fun SynthPatch.tone(): List<Float> = sanitized().with(SynthPatch.LEVEL, 0.5f).with(SynthPatch.GAIN, 0.5f).values

/**
 * V2-345: the kept sound track [t]'s is but for [TURNED_KNOBS] settings at most ([turned]: how many differ), [EDITED]
 * before its name; other effects count as one of them. None for a sound never set, nor when a library sound is nearer
 * (that one is said, as before; always when it is that very sound), unless the track has the kept sound's own effects, set otherwise.
 */
private fun <T> RhythmViewModel.nearKeptName(t: InstrumentTrack, kept: List<NamedSound<T>>, turned: (T) -> Int): String? {
    if (kept.isEmpty()) return null
    val library = nearLibrarySound(t)?.second ?: if (t.engine == InstrumentTrack.ENGINE_PLAITS && t.plaits != PlaitsPatch()) Int.MAX_VALUE else return null
    if (library == 0) return null
    val fx = keptFxOf(t.id)
    return kept.mapNotNull { k ->
        val knobs = turned(k.sound)
        if (knobs > TURNED_KNOBS) return@mapNotNull null
        val far = knobs + if (k.fx != fx) 1 else 0
        val sameChain = fx != null && k.fx?.inserts?.map { it.type } == fx.inserts.map { it.type }
        if (far > TURNED_KNOBS || (far > library && !sameChain)) null else k.name to far
    }.minByOrNull { it.second }?.let { (name, _) -> EDITED + name }
}

/** V2-345: the mark of a kept sound with settings turned since, before its name: a tab cuts the end of what is too long. */
internal const val EDITED = "✎ "

/** The name of the kept 303 sound that is the acid's now (null: none is). */
internal fun RhythmViewModel.keptAcidNameBody(): String? = _favorites.value.acid.firstOrNull { it.sound.sanitized() == project.value.acid.sound.sanitized() }?.name

/** A name typed for a kept sound of [names], or the next « Mon son N »; null (said) when another one has it. */
// COQUILLE-6, DIALOG-90: the clash is also offered as « Remplacer » with the typed name kept ([keptNameClash]).
internal fun RhythmViewModel.keptNameFrom(typed: String?, names: List<String>, kind: String = "", id: Int = track): String? {
    val clean = typed?.let(Favorites::cleanName) ?: return Favorites.nextName(names)
    if (clean in names) {
        _notice.value = tr("Un son gardé s'appelle déjà « %s » : choisis un autre nom.", clean)
        if (kind.isNotEmpty()) _keptNameClash.value = KeptNameClash(kind, clean, id, null)
        return null
    }
    return clean
}

internal fun RhythmViewModel.keptSaid(name: String, fx: Boolean): String =
    if (fx) tr("Son gardé dans tes favoris avec ses effets : « %s ».", name) else tr("Son gardé dans tes favoris : « %s ».", name)

internal fun RhythmViewModel.dismissKeptAskBody() { _keptAsk.value = null }

internal fun RhythmViewModel.resolveKeptNameClashBody(name: String) {
    val c = _keptNameClash.value ?: return
    _keptNameClash.value = null
    dismissNotice()
    val clean = Favorites.cleanName(name) ?: return
    val f = _favorites.value
    val list = when (c.kind) { "synth" -> f.synth; "plaits" -> f.plaits; else -> f.acid }
    val i = c.rename
    if (i != null) {
        val other = list.withIndex().firstOrNull { (k, it) -> k != i && it.name == clean }?.index
        // Only the name the dialog offered to replace swaps; another taken name asks again.
        if (other == null || clean != c.name) { renameKept(c.kind, i, clean); return }
        fun <T> swap(l: List<NamedSound<T>>) = l.mapIndexed { k, s -> if (k == i) s.copy(name = clean) else s }.filterIndexed { k, _ -> k != other }
        // COQUILLE-7 (rest b of COQUILLE-6): the replaced sound comes back with the notice's « Annuler ».
        val before = _favorites.value
        editFavorites { when (c.kind) { "synth" -> it.copy(synth = swap(it.synth)); "plaits" -> it.copy(plaits = swap(it.plaits)); else -> it.copy(acid = swap(it.acid)) } }
        offerFavoritesBack(before, tr("Son renommé : « %s ».", clean))
        return
    }
    if (clean != c.name || list.none { it.name == clean }) {
        when (c.kind) { "synth" -> keepSynthSound(c.track, clean); "plaits" -> keepPlaitsSound(c.track, clean); else -> keepAcidSound(clean) }
        return
    }
    // « Remplacer »: the kept sound of that name becomes this one (its place in the list kept).
    val already = when (c.kind) { "synth" -> keptSynthName(c.track); "plaits" -> keptPlaitsName(c.track); else -> keptAcidName() }
    if (already != null) { _notice.value = tr("Ce son est déjà dans tes favoris : « %s ».", already); return }
    if (c.kind != "acid" && (!hasTrack(c.track) || refusedUnkeepable(c.track, plaits = c.kind == "plaits"))) return
    val fx = if (c.kind == "acid") null else keptFxOf(c.track)
    val before = _favorites.value
    editFavorites {
        when (c.kind) {
            "synth" -> it.copy(synth = it.synth.map { s -> if (s.name == clean) NamedSound(clean, SoundCategories.FAVORITES, project.value.track(c.track).synth.sanitized(), fx, dry = fx == null) else s })
            "plaits" -> it.copy(plaits = it.plaits.map { s -> if (s.name == clean) NamedSound(clean, SoundCategories.FAVORITES, project.value.track(c.track).plaits, fx, dry = fx == null) else s })
            else -> it.copy(acid = it.acid.map { s -> if (s.name == clean) NamedSound(clean, SoundCategories.FAVORITES, project.value.acid.sound) else s })
        }
    }
    // C18-rythme-312: the sound replaced comes back with the notice's « Annuler ».
    offerFavoritesBack(before, keptSaid(clean, fx != null))
}

internal fun RhythmViewModel.dismissKeptNameClashBody() { _keptNameClash.value = null }

internal fun RhythmViewModel.renameSynthFavoriteBody(i: Int, name: String) = renameKept("synth", i, name)

internal fun RhythmViewModel.renamePlaitsFavoriteBody(i: Int, name: String) = renameKept("plaits", i, name)

internal fun RhythmViewModel.renameAcidFavoriteBody(i: Int, name: String) = renameKept("acid", i, name)
