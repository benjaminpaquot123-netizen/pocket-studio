package com.pocketstudio.app.remix

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.MySound
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.trCount
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-48, what the board knows of the pads and what it says: S-42-2, S-42-5, S-t17remix-2, S-t17remix-4, S-46-2, S-42-9. */
@RunWith(RobolectricTestRunner::class)
class P48RouterTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private lateinit var store: CutShelfStore
    private lateinit var host: Host
    private lateinit var router: StemBoardRouter

    /** The real app's host: every sound put on a pad is a file of its own; [mute]: the frames of the song nothing plays on. */
    private class Host(val real: WorkshopTestKit.RouterHost) : StemBoardHost by real {
        private var made = 0
        var mute = LongRange.EMPTY
        var keeps = false
        override suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T? {
            val song = WorkshopTestKit.Source()
            return block(object : StemSource by song {
                override fun read(stem: Int, start: Long, count: Long, fitted: Boolean): FloatArray =
                    song.read(stem, start, count, fitted).also { if (start in mute) it.fill(0f) }
            })
        }

        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) = putOnLivePad(pcm, name, pad, bpm, 0)
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) {
            real.putOnLivePad(pcm, name, pad, bpm, color)
            real.p = real.p.copy(live = real.p.live.with(pad, LiveClip("made${made++}.wav", name, color = color)))
        }

        override suspend fun putOnPads(cuts: List<PadCut>) {
            real.p = real.p.copy(drums = cuts.fold(real.p.drums) { d, c -> d.withSample(c.lane, PadSample("made${made++}.wav", c.name)) })
        }

        override suspend fun keepInLibrary(pcm: Pcm, name: String, kind: String, bpm: Double, setId: String, start: Long, end: Long): MySound? =
            if (keeps) MySound(id = "s", name = name, kind = kind, file = "s.wav") else null

        override fun songName(setId: String) = if (keeps) "" else "Chanson A"
    }

    @Before
    fun start() {
        SettingsStore.forgetForTests()
        I18n.lang = Lang.FR
        store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 4)
        host = Host(WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"), store))
        router = board(host)
    }

    @After
    fun end() {
        scope.cancel()
        I18n.lang = Lang.FR
        SettingsStore.forgetForTests()
    }

    private val phrases = object : StemEdits {
        override fun cut(stem: Pcm, sel: StemSelection) = WorkshopTestKit.Edits().cut(stem, sel)
        override fun phrases(stem: Pcm, beatFrames: Long?, max: Int) = listOf(6_000L until 12_000L, 30_000L until 42_000L)
    }

    private fun board(h: StemBoardHost) = StemBoardRouter(scope, h, phrases, WorkshopTestKit.Player())
    private fun sels() = store.pieces("a", VOCALS_STEM).map { StemSelection("a", it.stem, it.start, it.end, piece = it.id) }
    private fun said() = router.state.value.message.orEmpty()

    /** S-42-2: « Je change de morceau, ou seulement les fondus d'un bout : « déjà sur le pad » reste juste. » */
    @Test
    fun theSamePadOfAnotherSongDoesNotHideThisOne() {
        val sel = sels().first()
        val blank = host.real.p
        router.songId = "one"
        router.send(sel, StemDestination.LivePad(0))
        val first = host.real.p
        router.songId = "two"
        host.real.p = blank.copy(name = "Deux")
        router.send(sel, StemDestination.LivePad(0))
        router.songId = "one"
        host.real.p = first
        router.send(sel, StemDestination.Pad())
        assertTrue(said(), "déjà sur le pad A1" in said())
        assertEquals("pads taken", 1, host.real.p.live.clips.count { it != null })
        assertTrue("the board still knows the pad", router.isOnPad(sel))
    }

    /** S-42-5: « J'envoie plusieurs bouts dont un muet : il n'est pas marqué « Morceau ». » */
    @Test
    fun aSilentPieceAmongOthersIsNotMarkedInTheSong() {
        val three = sels().take(3)
        host.mute = three[1].startFrame until three[1].endFrame
        router.sendPieces(three, StemDestination.Track())
        val marks = three.map { s -> store.shelf.value.piece("a", s.piece)!!.uses.count { it.kind == PieceUse.TRACK } }
        assertEquals(listOf(1, 0, 1), marks)
        assertTrue(said(), said().startsWith("2 bouts sur la nouvelle piste audio"))
    }

    /** S-t17remix-2: « J'envoie des bouts sur les pads : l'appli nomme les sons qu'ils remplacent. » */
    @Test
    fun theSoundsReplacedOnThePadsAreNamed() {
        val p = host.real.p
        val (a, b) = listOf(8, 9).map { com.pocketstudio.app.rhythm.padName(p, it) }
        router.chop("a", VOCALS_STEM, 8)
        assertEquals("2 phrases sur les pads 9 à 10. À la place de : $a, $b. À jouer dans Sons › Batterie.", said())

        host.real.p = p.copy(live = (0 until 16).fold(p.live) { l, i -> l.with(i, LiveClip("full$i.wav", "Son $i")) })
        val tom = com.pocketstudio.app.rhythm.padName(host.real.p, 3)
        router.sendPieces(sels().take(2), StemDestination.Pad())
        assertNotNull("asked which pad", router.state.value.pick)
        router.pickPad(3)
        assertEquals("1 bout sur le pad 4. À la place de : $tom. À jouer dans Sons › Batterie. Plus de pad libre pour le dernier bout.", said())
    }

    /** S-t17remix-4: « Un passage envoyé depuis une piste que je regarde se pose sous un nom que je reconnais. » */
    @Test
    fun aPassageOfATrackOnlyLookedAtLandsUnderItsWorkshopName() {
        val sel = StemSelection("a", 1, WorkshopTestKit.BAR, 3 * WorkshopTestKit.BAR)
        store.expect(sel, "Chanson A", WorkshopTestKit.FRAMES)
        router.send(sel, StemDestination.Pad())
        val piece = store.pieces("a", 1).single()
        assertEquals(piece.name, host.real.livePuts.single().second)
        assertTrue(said(), piece.name in said())
    }

    /** S-46-2: « Le même bout est sur deux pads et je retire le dernier : l'appli me dit encore qu'il est sur le premier. » */
    @Test
    fun aPieceTakenOffItsLastPadIsStillSaidOnTheFirst() {
        val sel = sels().first()
        router.send(sel, StemDestination.Pad(2))
        val one = host.real.p
        router.send(sel, StemDestination.Pad(3))
        host.real.p = one
        assertTrue("still on drum pad 3", router.isOnPad(sel))
        host.real.p = one.copy(drums = one.drums.withSample(2, null))
        assertFalse("on no pad", router.isOnPad(sel))

        router.send(sel, StemDestination.LivePad(0))
        val live = host.real.p
        router.send(sel, StemDestination.LivePad(1))
        router.undoLast()
        host.real.p = live
        assertTrue("still on live pad A1", router.isOnPad(sel))
    }

    /** S-42-9: « Les phrases qui comptent des bouts ou des briques s'accordent au singulier et au pluriel dans toutes les langues. » */
    @Test
    fun theCountedPiecesAgreeInEveryLanguage() {
        val p: Project = host.real.p
        val faults = ArrayList<String>()
        fun agrees(what: String, text: String, n: Int) {
            val count = trCount(n, "1 bout", "%d bouts")
            if (count !in text) faults += "${I18n.lang} $what, $n: « $text » does not hold « $count »"
        }
        for (lang in Lang.entries) for (n in listOf(1, 2, 3, 5, 11)) {
            I18n.lang = lang
            agrees("at its part", StemRouting.piecesSaid(p, n, "Voix", 16), n)
            agrees("past the song", StemRouting.piecesSaid(p.copy(song = emptyList()), n, "Voix", 16), n)
        }
        host.keeps = true
        for (lang in Lang.entries) {
            I18n.lang = lang
            router.sendPieces(sels().take(3), StemDestination.Mine)
            agrees("in the library", said(), 3)
            router.sendPieces(sels().take(3), StemDestination.Pad())
            host.real.undos = 0
            router.undoLast()
            agrees("undone", said(), 3)
            host.real.p = p
        }
        I18n.lang = Lang.FR
        router.sendPieces(sels().take(2), StemDestination.Mine)
        assertEquals("2 bouts gardés dans Ma bibliothèque.", said())
        assertEquals(faults.joinToString("\n"), 0, faults.size)
    }
}
