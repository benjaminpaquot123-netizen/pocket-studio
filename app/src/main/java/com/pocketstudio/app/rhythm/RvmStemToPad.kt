package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.STEM_LABELS
import com.pocketstudio.app.rhythm.RhythmViewModel.RemixCut
import com.pocketstudio.app.rhythm.RhythmViewModel.StemPadAsk
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeStems
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.RemixVoice
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// A piece of the song on a pad. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * [bars] bars of one stem, from the remix start, onto a free pad: the selected one when it is
 * free, else the first one no beat uses ([RemixVoice.padFor]). Every pad used: the screen asks
 * before covering the selected one ([stemPadAsk]). Never a kick silently replaced.
 */
internal fun RhythmViewModel.stemToPadBody(stem: Int, bars: Int) {
    // Audit ultra round 3, zone 1, n° 4: every drum pad holds a kit sound (a free one is a Tom médium nobody plays):
    // never covered unasked, the pads' names shown first, the free one proposed.
    val lane = RemixVoice.padFor(project.value, _transport.value.selectedPad)
    _stemPadAsk.value = StemPadAsk(stem, bars, lane ?: _transport.value.selectedPad)
}

/**
 * The pad picked in the question (audit ultra round 1, n° 2: a pad picker, not « replace the
 * selected pad? »): the cut goes on pad [lane] after all (null: the one first proposed).
 */
internal fun RhythmViewModel.confirmStemPadBody(lane: Int?) {
    val ask = _stemPadAsk.value ?: return
    _stemPadAsk.value = null
    cutToPad(ask.stem, ask.bars, lane?.takeIf { it in 0 until DrumPattern.PAD_COUNT } ?: ask.lane)
}

internal fun RhythmViewModel.dismissStemPadAskBody() {
    _stemPadAsk.value = null
}

/** The stems of the project's own song, once read (null: not yet, or another song's are still there). */
internal fun RhythmViewModel.songStems(): NativeStems? = stems?.takeIf { stemsId == project.value.remix.setId }

/** C18-remix-147: asked while the song is being read: [then] runs once it is ready, and the wait is shown. */
internal fun RhythmViewModel.whenSongRead(then: () -> Unit) {
    val id = project.value.remix.setId ?: return
    if (stemsJob == null) pushRemix()  // nothing reads it (its last reading failed): once more
    if (stemsJob == null) {
        _sampleTask.value = SampleTask.Failed(tr("Les pistes de cette chanson ne sont plus sur l'appareil : sépare-la à nouveau."))
        return
    }
    _sampleTask.value = SampleTask.Busy(tr("Chargement des pistes…"), false)
    viewModelScope.launch {
        while (songStems() == null) (stemsJob ?: break).join()
        _sampleTask.value = SampleTask.Idle
        // Not read: the loading said why. Another song chosen meanwhile: nothing of it is cut.
        if (project.value.remix.setId == id && songStems() != null) then()
    }
}

internal fun RhythmViewModel.cutToPad(stem: Int, bars: Int, lane: Int) {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
    val source = songStems() ?: return whenSongRead { cutToPad(stem, bars, lane) }
    _remixCut.value = null  // the answer about the sound sent before
    val r = project.value.remix
    val count = r.barFrames(OfflineExport.SAMPLE_RATE) * bars
    if (count <= 0) return
    if (count > AudioDecoder.MAX_SECONDS * OfflineExport.SAMPLE_RATE) {
        _sampleTask.value = SampleTask.Failed(tr("Trop long pour un pad : choisis moins de mesures."))
        return
    }
    val french = STEM_LABELS.getOrElse(stem) { "Piste" }
    val name = RemixVoice.cutName(project.value, french)
    // Audit ultra round 2, zone 1, n° 5: the drum sound the cut takes the place of, said with it.
    val replaced = padName(project.value, lane)
    sampleJob(tr("%s vers le pad…", tr(STEM_LABELS.getOrElse(stem) { "Piste" })), lane = lane, done = { cutDone(lane, replaced) }) {
        val audio = source.extract(stem, r.startFrame(OfflineExport.SAMPLE_RATE), count)
        if (audio.isEmpty()) throw UserMessage(tr("Ce passage est après la fin du morceau."))
        val (sample, prepared) = padSamples.add(Pcm(audio, 2, OfflineExport.SAMPLE_RATE), name)  // French, shown translated
        sample.copy(attack = RemixVoice.CUT_ATTACK, release = RemixVoice.CUT_RELEASE) to prepared
    }
}

/** PRISES-RYTHME: the Mode simple calls the drums' page « Rythme »: the words that send there say so. */
internal fun RhythmViewModel.simpleMode(): Boolean = com.pocketstudio.app.settings.SettingsStore.state.value.simpleMode

/** The cut is on pad [lane]: selected (the drums open on it), and said on the Remix page. */
internal fun RhythmViewModel.cutDone(lane: Int, replaced: String) {
    selectPad(lane)
    val name = project.value.drums.lanes.getOrNull(lane)?.sample?.name ?: return
    val shown = com.pocketstudio.model.DefaultNames.shownSample(name)
    _remixCut.value = RemixCut(
        lane,
        if (simpleMode()) tr("« %1\$s » remplace « %2\$s » sur le pad %3\$d (la flèche retour le remet). Pose-le dans Rythme, sur la partie de ton choix.", shown, replaced, lane + 1)
        else tr("« %1\$s » remplace « %2\$s » sur le pad %3\$d (la flèche retour le remet). Pose-le dans Batterie, sur la partie de ton choix.", shown, replaced, lane + 1),
    )
}

/**
 * C18-remix-85: the card of the last cut speaks of one sound: it leaves as soon as its pad holds another one
 * (a new sound, « Annuler », another project version), so it never sets a sound it does not name.
 */
internal fun RhythmViewModel.watchCutCard() {
    viewModelScope.launch {
        _remixCut.collectLatest { card ->
            fun file() = card?.let { if (it.live >= 0) project.value.live.at(it.live)?.file else project.value.drums.lanes.getOrNull(it.lane)?.sample?.file }
            if (card == null) return@collectLatest
            val own = file()
            project.first { file() != own }
            _remixCut.compareAndSet(card, null)
        }
    }
}

/** The last cut's start, end and fades ([remixCut]'s pad), one undo step per drag. */
internal fun RhythmViewModel.editCutBody(key: String?, transform: (PadSample) -> PadSample) {
    val lane = _remixCut.value?.lane?.takeIf { it >= 0 } ?: return
    editPadSampleOf(lane, key, transform)
}

/** Plays the last cut once, as its pad does. */
internal fun RhythmViewModel.playCutBody() {
    val lane = _remixCut.value?.lane?.takeIf { it >= 0 } ?: return
    if (NativeEngine.isAvailable) NativeEngine.triggerPad(lane, 0.9f)
}
