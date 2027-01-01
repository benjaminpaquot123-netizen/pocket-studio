package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** T12-86, T15-R13, REV-L1074: what the board says and names once a stretch has gone somewhere. */
@RunWith(RobolectricTestRunner::class)
class RepPlancheRouterTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val host = Host()
    private val router = StemBoardRouter(scope, host, Edits(), Player())

    @Before
    fun start() {
        SettingsStore.forgetForTests()
        I18n.lang = Lang.FR
    }

    @After
    fun end() {
        scope.cancel()
        SettingsStore.update(app) { it.copy(simpleMode = false) }
        SettingsStore.forgetForTests()
        I18n.lang = Lang.FR
    }

    private class Source : StemSource {
        override val frames = 48_000L * 30
        override val songBpm = 120.0
        override val firstBeatFrame = 0L
        override val fittedBpm = 120.0
        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean) =
            FloatArray(maxOf(0L, minOf(count, frames - start)).toInt() * 2) { 0.3f }
    }

    private class Host(val p: Project = beat()) : StemBoardHost {
        val tracks = ArrayList<String>()
        var unreadable = false
        override fun project() = p
        override suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T? = if (unreadable) null else block(Source())
        override fun busy() = false
        override suspend fun putOnPads(cuts: List<PadCut>) {}
        override suspend fun putOnNewInstrument(pcm: Pcm, name: String): Int? = 1
        override suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double): Int? {
            tracks += name
            return 2
        }
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) {}
        override fun songStepNow() = -1
        override fun pauseMusic() {}
    }

    private class Edits : StemEdits {
        override fun cut(stem: Pcm, sel: StemSelection): Pcm =
            Pcm(stem.data.copyOfRange((sel.startFrame * stem.channels).toInt(), (sel.endFrame * stem.channels).toInt()), stem.channels, stem.sampleRate)
        override fun phrases(stem: Pcm, beatFrames: Long?, max: Int): List<LongRange> = listOf(6_000L until 12_000L, 30_000L until 42_000L)
    }

    private class Player : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit) = true
        override fun stop() {}
        override fun heard() = 0L
    }

    private fun sel(stem: Int) = StemSelection("song", stem, 96_000, 120_000)

    private fun chopSaid(simple: Boolean, lang: Lang): String {
        SettingsStore.update(app) { it.copy(simpleMode = simple) }
        I18n.lang = lang
        router.chop("song", 3)
        return router.state.value.message!!
    }

    /** T12-86: in the Mode simple the drums' tab is « Rythme »: « Sons › Batterie » is not on screen. */
    @Test
    fun theWayToThePadsIsTheOneOfTheModeSimple() {
        // Lot P-48, S-t17remix-2 « J'envoie des bouts sur les pads : l'appli nomme les sons qu'ils remplacent. »
        assertEquals("2 phrases sur les pads 9 à 10. À la place de : Tom médium, Tom aigu. À jouer dans Rythme.", chopSaid(simple = true, Lang.FR))
        val es = chopSaid(simple = true, Lang.ES)
        assertTrue(es, es.endsWith("Para tocar en Ritmo."))
    }

    /** T12-86: every language names the Mode simple's tab as the tab itself is written. */
    @Test
    fun everyLanguageNamesTheTabOfTheModeSimple() {
        Lang.entries.forEach { lang ->
            val said = chopSaid(simple = true, lang)
            assertTrue("$lang: $said", com.pocketstudio.model.i18n.tr("Rythme") in said)
            assertFalse("$lang: $said", "›" in said)
        }
    }

    /** T12-86, the same for the board's other way there, when no pad is free. */
    @Test
    fun noPadFreeSaysTheTabOfTheModeSimpleToo() {
        val full = Host(beat { d, i -> d.withSample(i, PadSample("s$i.wav", "S")) })
        fun said(simple: Boolean, lang: Lang): String {
            SettingsStore.update(app) { it.copy(simpleMode = simple) }
            I18n.lang = lang
            return StemBoardRouter(scope, full, Edits(), Player()).run { chop("song", 3); state.value.message!! }
        }
        Lang.entries.forEach { lang -> said(true, lang).let { assertTrue("$lang: $it", com.pocketstudio.model.i18n.tr("Rythme") in it) } }
        // C18-rythme-467 replaces « Tous les pads ont déjà un son »: « Quand les pads 9 à 16 servent tous, le message le dit et dit comment en libérer un ; je le fais et la voix se coupe ; les pads 1 à 8 ne changent pas. »
        assertEquals("Pads 9 à 16 tous pris : dans Rythme, vide un de ces pads (son et coups, partout).", said(true, Lang.FR))
        assertEquals("Pads 9 à 16 tous pris : dans Batterie, vide un de ces pads (son et coups, partout).", said(false, Lang.FR))
    }

    /** T12-86: the Mode Pro keeps its way, « Sons › Batterie ». */
    @Test
    fun theModeProKeepsItsWay() {
        // Lot P-48, S-t17remix-2 « J'envoie des bouts sur les pads : l'appli nomme les sons qu'ils remplacent. »
        assertEquals("2 phrases sur les pads 9 à 10. À la place de : Tom médium, Tom aigu. À jouer dans Sons › Batterie.", chopSaid(simple = false, Lang.FR))
    }

    /** T12-86: « Plus » is « Diğer » on the Turkish bar: the take on a brick names that word. */
    @Test
    fun theTurkishWayToTheBricksNamesTheTabShown() {
        I18n.lang = Lang.TR
        val said = com.pocketstudio.model.i18n.tr("Ta prise est dans une brique du Live (Plus › Briques).")
        assertTrue(said, com.pocketstudio.model.i18n.tr("Plus") + " ›" in said)
    }

    /** T15-R13: « → Piste » names the track after its own stem, whatever stem went before. */
    @Test
    fun aStretchOnATrackTakesItsOwnStemsName() {
        listOf(3, 0, 1, 2).forEach { router.send(sel(it), StemDestination.Track(atStep = 0)) }
        assertEquals(listOf("Voix 1", "Batterie 1", "Basse 1", "Reste 1"), host.tracks)
        router.sendPieces(listOf(sel(0), sel(0).copy(startFrame = 200_000, endFrame = 210_000)), StemDestination.Track())
        assertEquals("Batterie 1", host.tracks.last())
    }

    /** REV-L1074: the first free pad stays one touch away; « Choisir le pad » asks, even with free pads. */
    @Test
    fun choosingThePadAsksEvenWithFreePads() {
        router.send(sel(0), StemDestination.Pad())
        assertEquals(null, router.state.value.pick)
        router.send(sel(0), StemDestination.Pad(ask = true))
        assertEquals(16, router.state.value.pick!!.names.size)
    }

    /** T12-51: « Voir » goes with the piece just put, never with « Ce passage n'a pas pu être lu. ». */
    @Test
    fun aPassageThatCannotBeReadOffersNoWayToTheLive() {
        router.send(sel(0), StemDestination.Pad())
        assertEquals(Landing.Kind.PAD, router.state.value.landed!!.kind)
        host.unreadable = true
        router.play(sel(1))
        assertEquals("Ce passage n'a pas pu être lu.", router.state.value.message)
        assertEquals(null, router.state.value.landed)
    }

    private companion object {
        fun beat(pad: (DrumPattern, Int) -> DrumPattern = { d, _ -> d }): Project =
            Project(tempoBpm = 120.0, remix = Remix("song", "Ma chanson", songBpm = 120.0)).let { p -> p.copy(drums = (0 until 16).fold(p.drums, pad)) }.sanitized()
    }
}
