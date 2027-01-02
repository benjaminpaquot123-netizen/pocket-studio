package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.NAME_MAX
import com.pocketstudio.app.rhythm.RhythmViewModel.KeptAsk
import com.pocketstudio.app.rhythm.RhythmViewModel.KeptNameClash
import com.pocketstudio.model.Favorites
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.NamedSound
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.longFxLimitNotice
import com.pocketstudio.model.longFxOverLimit
import com.pocketstudio.model.track
import com.pocketstudio.model.withKeptFx
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock

// Keep a synth, Plaits or 303 sound and take it back. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** « Garder ce son dans mes favoris » for track [id]: a synth's or a Plaits sound (the others cannot be kept), said. */
internal fun RhythmViewModel.saveFavoriteOfBody(id: Int) {
    if (!hasTrack(id)) return
    val t = project.value.track(id)
    when (t.engine) {
        InstrumentTrack.ENGINE_SYNTH -> if (t.instrument == null) { keepSynthSound(id); return }
        InstrumentTrack.ENGINE_PLAITS -> { keepPlaitsSound(id); return }
    }
    _notice.value = tr("Seuls les sons du synthé et de Plaits se gardent en favori.")
}

/** C18-rythme-129: what track [id] plays is not its synth's (or [plaits]') sound: it cannot be kept, said; nothing else is kept. */
internal fun RhythmViewModel.refusedUnkeepable(id: Int, plaits: Boolean): Boolean {
    val t = project.value.track(id)
    // The Plaits sound of a track gone back to the synth may be kept (only Plaits' own controls ask for it).
    if (t.instrument == null && (t.engine == InstrumentTrack.ENGINE_SYNTH || plaits && t.engine == InstrumentTrack.ENGINE_PLAITS)) return false
    _notice.value = tr("Seuls les sons du synthé et de Plaits se gardent en favori.")
    return true
}

/**
 * Track [id]'s sound, kept before « kept without effects » was written down, is kept again without any: written down now
 * (C18-rythme-151), or nothing but deleting it could make it come back dry. True when it was written down (S-89-3).
 */
private fun RhythmViewModel.markedDry(id: Int, plaits: Boolean): Boolean {
    if (keptFxOf(id) != null) return false
    val t = project.value.track(id)
    fun <T> marked(l: List<NamedSound<T>>, now: (T) -> Boolean) = l.map { if (it.fx == null && !it.dry && now(it.sound)) it.copy(dry = true) else it }
    val f = _favorites.value
    val next = if (plaits) f.copy(plaits = marked(f.plaits) { it.sanitized() == t.plaits.sanitized() })
    else f.copy(synth = marked(f.synth) { it.sanitized() == t.synth.sanitized() })
    if (next == f) return false
    editFavorites { next }
    return true
}

/** « Garder ce son » on a sound kept already as [name]: what it did, kept without effects from now on, or nothing. */
private fun RhythmViewModel.keptAgain(id: Int, plaits: Boolean, name: String) {
    _notice.value = if (markedDry(id, plaits)) tr("Son gardé dans tes favoris sans effets : « %s ».", name) else tr("Ce son est déjà dans tes favoris : « %s ».", name)
}

/** « Garder ce son » for track [id]'s synth sound, its effects with it, named [name] (else « Mon son N »); twice: said. */
internal fun RhythmViewModel.keepSynthSoundBody(id: Int, name: String?) {
    if (!hasTrack(id) || refusedUnkeepable(id, plaits = false)) return
    keptSynthName(id)?.let { keptAgain(id, plaits = false, it); return }
    val f = _favorites.value
    val named = keptNameFrom(name, f.synth.map { it.name }, "synth", id) ?: return
    addFavorite(f.synth, keptSaid(named, keptFxOf(id) != null)) { f.copy(synth = f.synth + NamedSound(named, SoundCategories.FAVORITES, project.value.track(id).synth.sanitized(), keptFxOf(id), dry = keptFxOf(id) == null)) }
}

/** « Garder ce son » for track [id]'s Plaits sound, as [keepSynthSound]. */
internal fun RhythmViewModel.keepPlaitsSoundBody(id: Int, name: String?) {
    if (!hasTrack(id) || refusedUnkeepable(id, plaits = true)) return
    keptPlaitsName(id)?.let { keptAgain(id, plaits = true, it); return }
    val f = _favorites.value
    val named = keptNameFrom(name, f.plaits.map { it.name }, "plaits", id) ?: return
    addFavorite(f.plaits, keptSaid(named, keptFxOf(id) != null)) { f.copy(plaits = f.plaits + NamedSound(named, SoundCategories.FAVORITES, project.value.track(id).plaits, keptFxOf(id), dry = keptFxOf(id) == null)) }
}

/** « Garder ce son » for the acid's sound, as [keepSynthSound] (its effects stay on its own strip). */
internal fun RhythmViewModel.keepAcidSoundBody(name: String?) {
    keptAcidName()?.let { _notice.value = tr("Ce son est déjà dans tes favoris : « %s ».", it); return }
    val f = _favorites.value
    val named = keptNameFrom(name, f.acid.map { it.name }, "acid", -1) ?: return
    addFavorite(f.acid, keptSaid(named, false)) { f.copy(acid = f.acid + NamedSound(named, SoundCategories.FAVORITES, project.value.acid.sound)) }
}

/** « Renommer » kept sound [i] of [list] ([kind]: "synth", "plaits", "acid"): said when the name is taken or blank. */
internal fun RhythmViewModel.renameKept(kind: String, i: Int, typed: String) {
    val f = _favorites.value
    val list = when (kind) { "synth" -> f.synth; "plaits" -> f.plaits; else -> f.acid }
    val old = list.getOrNull(i) ?: return
    val clean = Favorites.cleanName(typed) ?: return
    if (clean == old.name) return
    favoritesDelete = null  // C18-rythme-135: « Annuler » next to what is said here must not bring back a sound deleted before
    if (list.withIndex().any { (k, it) -> k != i && it.name == clean }) {
        _notice.value = tr("Un son gardé s'appelle déjà « %s » : choisis un autre nom.", clean)
        _keptNameClash.value = KeptNameClash(kind, clean, -1, i)
        return
    }
    editFavorites {
        when (kind) {
            "synth" -> it.copy(synth = it.synth.mapIndexed { k, s -> if (k == i) s.copy(name = clean) else s })
            "plaits" -> it.copy(plaits = it.plaits.mapIndexed { k, s -> if (k == i) s.copy(name = clean) else s })
            else -> it.copy(acid = it.acid.mapIndexed { k, s -> if (k == i) s.copy(name = clean) else s })
        }
    }
    _notice.value = tr("Son renommé : « %s ».", clean)
}

internal fun RhythmViewModel.confirmKeptAskBody() {
    val a = _keptAsk.value ?: return
    _keptAsk.value = null
    when (a.kind) {
        "plaits" -> applyPlaitsFavorite(a.index, confirmed = true)
        "acid" -> applyAcidFavorite(a.index, confirmed = true)
        else -> applySynthFavorite(a.index, confirmed = true)
    }
}

internal fun RhythmViewModel.tunedUnkept(id: Int, plaits: Boolean): Boolean {
    if (!hasTrack(id)) return false
    val t = project.value.track(id)
    if (t.instrument != null) return false
    return if (plaits) tunedPlaits[id]?.contains(t.plaits) == true && keptPlaitsName(id) == null
    else tunedSynth[id]?.contains(t.synth) == true && keptSynthName(id) == null
}

/**
 * Relecture tour 1 (mineur): kept effects past the long effects' limit refuse the whole kept
 * sound, said, before its sound goes on (it went on alone: half a kept sound).
 */
internal fun RhythmViewModel.keptFxRefused(id: Int, fx: com.pocketstudio.model.Channel?): Boolean {
    val edited = withKeptFx(id, fx) ?: return false
    val over = edited.mixer.longFxOverLimit(project.value.mixer) ?: return false
    _notice.value = longFxLimitNotice(over)
    return true
}

internal fun RhythmViewModel.putKeptFx(id: Int, fx: com.pocketstudio.model.Channel?, key: String) {
    val before = project.value
    val edited = withKeptFx(id, fx) ?: return
    edited.mixer.longFxOverLimit(before.mixer)?.let { _notice.value = longFxLimitNotice(it); return }
    session.edit(key) { edited }
    pushMixer()
    pushAutomation()
}

/**
 * The effects kept sound [k] puts on its track: its own, none at all when it was kept from a track without effects
 * (C18-rythme-151), null (the track's stay) for one kept before that was written down.
 */
private fun fxOf(k: NamedSound<*>): com.pocketstudio.model.Channel? = k.fx ?: com.pocketstudio.model.Channel().takeIf { k.dry }

/** Kept 303 sound [i]: asked first when it would go over settings made by hand and not kept (C18-rythme-407). */
internal fun RhythmViewModel.applyAcidFavorite(i: Int, confirmed: Boolean = false) {
    val k = _favorites.value.acid.getOrNull(i) ?: return
    if (!confirmed && acidTunedUnkept()) { _keptAsk.value = KeptAsk("acid", i, k.name); return }
    applyAcidSound(k.sound)
    saidDone(tr("Nouveau son : %s", k.name))
}

/** Kept synth sound [i] on the track shown: its sound and its effects, one undo step. */
internal fun RhythmViewModel.applySynthFavoriteBody(i: Int, confirmed: Boolean) {
    val k = _favorites.value.synth.getOrNull(i) ?: return
    if (refusedFrozen(track)) return
    // COQUILLE-6, DIALOG-83: the track's hand-tuned sound, not kept, is not lost without a word.
    if (!confirmed && tunedUnkept(track, plaits = false)) { _keptAsk.value = KeptAsk("synth", i, k.name); return }
    if (keptFxRefused(track, fxOf(k))) return
    val key = "kept:" + System.nanoTime()
    applySynthPreset(k.sound, key, k.name, say = false, hear = true)
    putKeptFx(track, fxOf(k), key)
    saidDone(tr("Nouveau son : %s", k.name))
}

/** Kept Plaits sound [i] on the track shown: its sound and its effects, one undo step. */
internal fun RhythmViewModel.applyPlaitsFavoriteBody(i: Int, confirmed: Boolean) {
    val k = _favorites.value.plaits.getOrNull(i) ?: return
    if (refusedFrozen(track)) return
    if (!confirmed && tunedUnkept(track, plaits = true)) { _keptAsk.value = KeptAsk("plaits", i, k.name); return }
    if (keptFxRefused(track, fxOf(k))) return
    val key = "kept:" + System.nanoTime()
    playPlaits(k.sound, k.name, key)
    soundChosenOn(track)
    putKeptFx(track, fxOf(k), key)
    saidDone(tr("Nouveau son : %s", k.name))
}

/** [said]: told once a sound more is on the phone, never before (S-21-5: « gardé » was read first, then that it was not). */
internal fun RhythmViewModel.editFavorites(said: String? = null, transform: (Favorites) -> Favorites) {
    val had = _favorites.value.run { synth.size + plaits.size + acid.size }
    val next = transform(_favorites.value).sanitized()
    // C18-rythme-169: a sound deleted or renamed still counts as the name the app gave its tracks.
    rememberGiven(keptNames(_favorites.value) - keptNames(next))
    _favorites.value = next
    val before = _notice.value
    val done = CompletableDeferred<Boolean>()
    favoritesWritten[this] = done
    val kept = said?.takeIf { next.run { synth.size + plaits.size + acid.size } > had }
    viewModelScope.launch(Dispatchers.IO) {
        // One write at a time, always of the latest list: an older one can never land last.
        favoritesWriter.withLock {
            runCatching { favoritesFile.save(_favorites.value) }.onSuccess {
                done.complete(true)
                if (kept != null) viewModelScope.launch(Dispatchers.Main) { sayKept(kept, before) }
            }.onFailure {
                done.complete(false)
                AppLog.add("Favoris non enregistrés : ${it.message}")
                // C18-fichiers-36: « Son gardé » is no longer true (unreadable favourites, never written over, included).
                viewModelScope.launch(Dispatchers.Main) {
                    _notice.value = tr("Tes favoris n'ont pas pu être écrits sur le téléphone (la place manque peut-être) : ils seront perdus à la fermeture de l'appli.")
                }
            }
        }
    }
}

/** The last write of the favourites, by view model: true once they are on the phone, false when they could not be. */
private val favoritesWritten = java.util.WeakHashMap<RhythmViewModel, CompletableDeferred<Boolean>>()

/** The last « gardé » said, by view model: the next one may take its place. */
private val keptLastSaid = java.util.WeakHashMap<RhythmViewModel, String>()

/** [kept], unless something else than [before] or an earlier « gardé » was said while it was being written (an « Annuler » offered). */
private fun RhythmViewModel.sayKept(kept: String, before: String?) {
    if (_notice.value.let { it != null && it != before && it != keptLastSaid[this] }) return
    keptLastSaid[this] = kept
    _notice.value = kept
}

internal fun <T> RhythmViewModel.addFavorite(list: List<T>, said: String, add: () -> Favorites) {
    if (list.size >= Favorites.MAX) {
        _notice.value = tr("Tu as déjà %d favoris de ce son : supprime-en un pour en garder un nouveau.", Favorites.MAX)
        return
    }
    favoritesBackSaid.remove(this)  // what is said next is of this sound, the same words as before included
    editFavorites(said) { add() }
}

internal fun RhythmViewModel.saveSynthFavoriteBody(name: String?) = keepSynthSound(track, name)

internal fun RhythmViewModel.savePlaitsFavoriteBody(name: String?) = keepPlaitsSound(track, name)

internal fun RhythmViewModel.saveAcidFavoriteBody(name: String?) = keepAcidSound(name)

internal fun RhythmViewModel.deleteFavorite(name: String, transform: (Favorites) -> Favorites) {
    val before = _favorites.value
    editFavorites(transform = transform)
    offerFavoritesBack(before, tr("Favori « %s » supprimé.", name))
}

/** The notice whose « Annuler » brings the favourites back, by view model: another notice come over it offers nothing. */
private val favoritesBackSaid = java.util.WeakHashMap<RhythmViewModel, String>()

/** [said], with « Annuler » giving back what the favourites were [before]. */
internal fun RhythmViewModel.offerFavoritesBack(before: Favorites, said: String) {
    val after = _favorites.value
    favoritesDelete = before to after
    favoritesBackSaid[this] = said
    val writing = favoritesWritten[this]
    // The same names with another sound: « Remplacer », which says « gardé », so only once it is written (S-21-5).
    fun names(f: Favorites) = listOf(f.synth.map { it.name }, f.plaits.map { it.name }, f.acid.map { it.name })
    if (writing == null || before == after || names(before) != names(after)) { _notice.value = said; return }
    val was = _notice.value
    viewModelScope.launch(Dispatchers.Main) { if (writing.await()) sayKept(said, was) }
}

/** « Annuler » is shown with [said] only when it undoes what [said] tells (C18-rythme-135). */
internal fun RhythmViewModel.favoritesBackWith(said: String?): Boolean = canUndoFavoriteDelete && said != null && favoritesBackSaid[this] == said

internal fun RhythmViewModel.deleteSynthFavoriteBody(i: Int) = _favorites.value.synth.getOrNull(i)?.let { deleteFavorite(it.name) { f -> f.copy(synth = f.synth.filterIndexed { k, _ -> k != i }) } }

internal fun RhythmViewModel.deletePlaitsFavoriteBody(i: Int) = _favorites.value.plaits.getOrNull(i)?.let { deleteFavorite(it.name) { f -> f.copy(plaits = f.plaits.filterIndexed { k, _ -> k != i }) } }

internal fun RhythmViewModel.deleteAcidFavoriteBody(i: Int) = _favorites.value.acid.getOrNull(i)?.let { deleteFavorite(it.name) { f -> f.copy(acid = f.acid.filterIndexed { k, _ -> k != i }) } }

/**
 * Takes the last delete back, and only it (L-C3): what was kept or renamed since stays. A full list loses none of
 * its sounds: the deleted one stays out, and it is said.
 */
internal fun RhythmViewModel.undoFavoriteDeleteBody() {
    val (before, after) = favoritesDelete ?: return
    favoritesDelete = null
    val now = _favorites.value
    val back = Favorites(
        undoneDelete(before.synth, after.synth, now.synth),
        undoneDelete(before.plaits, after.plaits, now.plaits),
        undoneDelete(before.acid, after.acid, now.acid),
    )
    if (maxOf(back.synth.size, back.plaits.size, back.acid.size) > Favorites.MAX) {
        _notice.value = tr("Tu as déjà %d favoris de ce son : supprime-en un pour en garder un nouveau.", Favorites.MAX)
        return
    }
    editFavorites { back }
    _notice.value = null
}

/** [now] with what went from [before] to [after] back at its place, under a free name when its own was taken since. */
internal fun <T> RhythmViewModel.undoneDelete(before: List<NamedSound<T>>, after: List<NamedSound<T>>, now: List<NamedSound<T>>): List<NamedSound<T>> {
    // A replacing rename put its new sound in [after]: it goes as the two come back.
    val out = (now - (after - before.toSet()).toSet()).toMutableList()
    before.forEachIndexed { i, s ->
        if (s in after) return@forEachIndexed
        val names = out.map { it.name }
        // Short enough for the number to stay within a kept sound's name.
        val name = if (s.name in names) com.pocketstudio.model.MySounds.freeName(s.name.take(Favorites.NAME_MAX - 4), names) else s.name
        out.add(i.coerceAtMost(out.size), s.copy(name = name))
    }
    return out
}
