package com.pocketstudio.bentest

import com.pocketstudio.bentest.SonsFabriques.Biquad
import com.pocketstudio.bentest.SonsFabriques.Chaine
import com.pocketstudio.bentest.SonsFabriques.RATE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.math.abs

/**
 * « Écoute au micro » (T1b) from end to end with a made-up phone: its speaker is a known filter, each style a known
 * filter on pink noise, the room a little white noise. The run must find the speaker's curve and each style's
 * fingerprint, write them in mesures.json and rapport.md, put the volume back, and keep no sound.
 */
class EcouteMicroTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val log = ArrayList<String>()
    private val speaker = Chaine(Biquad.highPass(400.0), Biquad.peak(3000.0, 6.0))
    private val styleFilters = mapOf(
        "jump_up" to Chaine(Biquad.highPass(60.0), Biquad.peak(150.0, 6.0)),
        "house" to Chaine(Biquad.highPass(40.0)),
        "trap" to Chaine(Biquad.lowPass(5000.0)),
        "techno" to Chaine(Biquad.peak(1000.0, -6.0)),
    )
    private var sweep: FloatArray? = null
    private var sweepAt = 0
    private var song: String? = null

    private val prep = object : Preparateur {
        override fun ouverture() { log += "ouverture" }
        override fun morceau(style: String) { log += "morceau:$style"; song = style }
        override fun rejouer() = Unit
        override fun arreter() { log += "arreter"; song = null }
        override fun ouvrirPads() = Unit
        override fun ouvrirBatterie() = "pad_0"
        override fun batterieOuverte() = true
    }

    private val hp = object : HautParleur {
        override fun jouer(pcm: FloatArray) { log += "jouer:${pcm.size}"; sweep = speaker.filtrer(pcm); sweepAt = 0 }
        override fun arreter() { log += "hp_arreter"; sweep = null }
        override fun reglerVolume() { log += "volume" }
        override fun remettreVolume() { log += "volume_remis" }
        // The song has played 32 steps (2 bars) when the microphone starts.
        override fun pasJoues() = if (song != null) 32 else -1
    }

    private fun micro(granted: Boolean) = object : Micro {
        override val rate = RATE
        override fun autorise() = granted
        override fun ecouter(ms: Long, avant: () -> Unit, recevoir: (FloatArray, Int) -> Unit) {
            log += "ecoute:$ms"
            avant()
            val n = (ms * RATE / 1000).toInt()
            val room = SonsFabriques.blanc(n, 0.0005, seed = ms)
            val music = song?.let { speaker.filtrer(styleFilters.getValue(it).filtrer(SonsFabriques.rose(n, 0.1, seed = it.hashCode().toLong()))) }
            val x = FloatArray(n) { i ->
                val s = sweep?.let { sw -> sw.getOrElse(sweepAt + i) { 0f } } ?: 0f
                room[i] + s + (music?.get(i) ?: 0f)
            }
            sweepAt += n
            var i = 0
            while (i < n) {
                val k = minOf(960, n - i)
                recevoir(x.copyOfRange(i, i + k), k)
                i += k
            }
        }
    }

    private fun run(granted: Boolean, ailleurs: String? = null): Pair<Carnet, List<Etape>> {
        val carnet = Carnet(File(tmp.root, "carnet.tsv"))
        val e = EcouteMicro(prep, micro(granted), hp, carnet, File(tmp.root, "sons"), ecouteMs = 6_000, bruitMs = 3_000, balayageS = 6.0, ailleurs = { ailleurs }).etapes()
        Passage(carnet, e).run()
        return carnet to e
    }

    @Test
    fun theRunFindsTheSpeakersCurveAndEachSongsFingerprint() {
        val (carnet, etapes) = run(granted = true)
        val lines = carnet.lines()
        assertEquals(
            listOf("micro_ouverture", "micro_bruit", "micro_courbe", "micro_jump_up", "micro_house", "micro_trap", "micro_techno"),
            etapes.map { it.name },
        )
        assertEquals("every step done", etapes.map { it.name }, lines.filter { it.kind == Carnet.REUSSI }.map { it.step })
        assertTrue("the sweep the robot makes, 6 s at 48 kHz: $log", "jouer:${6 * RATE}" in log)
        assertEquals("the volume put back each time", log.count { it == "volume" }, log.count { it == "volume_remis" })
        assertTrue(log.count { it == "volume" } >= 5)

        val curve = EcouteMicro.courbe(lines)
        val want = SonsFabriques.courbeAttendue(speaker::power)
        assertEquals(Tiers.NOMS.size, curve.size)
        for (k in curve.indices) {
            if (Tiers.CENTRES[k] < 125 || Tiers.CENTRES[k] > 12_000) continue
            assertNotNull(Tiers.NOMS[k], curve[k])
            assertTrue("${Tiers.NOMS[k]} Hz: ${curve[k]} against ${want[k]}", abs(curve[k]!! - want[k]) <= 1.0)
        }

        val prints = EcouteMicro.empreintes(lines)
        assertEquals(EcouteMicro.STYLES.toSet(), prints.keys)
        for ((style, filter) in styleFilters) {
            val expected = SonsFabriques.octavesAttendues { f -> filter.power(f) * speaker.power(f) }
            val got = prints.getValue(style)
            for (k in 2 until got.size) assertTrue("$style ${Empreinte.OCTAVES[k]} Hz: ${got[k]} against ${expected[k]}", got[k] != null && abs(got[k]!! - expected[k]) <= 1.5)
        }
        assertEquals("each step's light", listOf("micro_courbe", "micro_jump_up", "micro_house", "micro_trap", "micro_techno"),
            lines.filter { it.kind == Carnet.FEU }.map { it.step }.distinct())

        val about = listOf("Version" to "test")
        val json = Rapport.json(lines, about)
        assertTrue(json, json.contains("\"micro\":{"))
        assertTrue(json, json.contains("\"courbe_db\":["))
        assertTrue(json, Regex("\"empreintes\":\\{\"jump_up\":\\{").containsMatchIn(json))
        val md = Rapport.markdown(lines, etapes, about, tout = true)
        assertTrue(md, md.contains("## Écoute au micro"))
        assertTrue(md, md.contains("Courbe du haut-parleur"))
        assertFalse("no sound kept without an anomaly", File(tmp.root, "sons").list()?.isNotEmpty() == true)
    }

    /** The microphone records before the sweep plays: its first, lowest notes are heard, not lost to the microphone's start. */
    @Test
    fun theMicrophoneListensBeforeTheSweepStarts() {
        run(granted = true)
        val listen = log.indexOf("ecoute:${6_000 + EcouteMicro.QUEUE_MS}")
        val play = log.indexOfFirst { it.startsWith("jouer:") }
        assertTrue("listening ($listen) before playing ($play): $log", listen in 0 until play)
    }

    /** The Linux bench is read where the phone's song was when the microphone started (2 bars in, at the style's tempo). */
    @Test
    fun theWindowComparedStartsWhereTheSongIs() {
        val (carnet, _) = run(granted = true)
        val json = EcouteMicro.json(carnet.lines())!!
        val debut = Regex("\"house\":\\{[^}]*\"debut_s\":([0-9.]+)").find(json)?.groupValues?.get(1)?.toDouble()
        val bpm = com.pocketstudio.model.StarterWizard.style("house")!!.bpm
        assertEquals(json, 32 * 15.0 / bpm, debut!!, 0.01)
    }

    /** The answer to the system's question starts the run once, even if the screen was made again meanwhile (the phone turned). */
    @Test
    fun theMicrophonesAnswerStartsTheRunOnce() {
        EcouteMicro.demarrer(autorise = false, demander = {}, lancer = {})
        assertTrue("waiting for the answer", EcouteMicro.reponseMicro())
        assertFalse("once only (the notifications' answer comes the same way)", EcouteMicro.reponseMicro())
        EcouteMicro.demarrer(autorise = true, demander = {}, lancer = {})
        assertFalse("granted already: nothing waits", EcouteMicro.reponseMicro())
    }

    @Test
    fun aRefusedMicrophoneSkipsEveryStep() {
        val (carnet, etapes) = run(granted = false)
        val lines = carnet.lines()
        assertEquals("the same 7 steps, each skipped", 7, etapes.size)
        assertEquals(etapes.size, lines.count { it.kind == Carnet.REUSSI && it.text == EcouteMicro.REFUSE })
        assertTrue("nothing played, nothing listened to: $log", log.isEmpty())
        val feux = Rapport.feux(lines, etapes)
        assertTrue("not a green light for a step not done: $feux", feux.values.all { it == Feu.GRIS })
    }

    @Test
    fun inTheCarEveryMicrophoneStepIsGreyAndSaysWhy() {
        // FABLE-PADS-V20, 4: Benjamin's phone played through the car; the microphone hears nothing of the phone there.
        val why = SortieSon.VOITURE + " (sortie : Bluetooth (A2DP))"
        val (carnet, etapes) = run(granted = true, ailleurs = why)
        val lines = carnet.lines()
        assertEquals(etapes.size, lines.count { it.kind == Carnet.REUSSI && it.text == "passée : $why" })
        assertEquals("each step says why, in grey", etapes.size, lines.count { it.kind == Carnet.FEU && it.text == Feu.GRIS.mot + ";" + why })
        assertEquals("the reason is kept for the report's summary", etapes.size, lines.count { it.kind == Carnet.NOTE && it.text == ToutTester.NON_MESURE + ";" + why })
        assertTrue("nothing played, nothing listened to: $log", log.isEmpty())
        assertTrue("never red, never green", Rapport.feux(lines, etapes).values.all { it == Feu.GRIS })
        assertTrue(lines.none { it.kind == Carnet.ECHEC })
    }

    @Test
    fun theMicrophoneIsAskedForWhenItIsNeeded() {
        val calls = ArrayList<String>()
        EcouteMicro.demarrer(autorise = true, demander = { calls += "demander" }, lancer = { calls += "lancer" })
        assertEquals(listOf("lancer"), calls)
        calls.clear()
        EcouteMicro.demarrer(autorise = false, demander = { calls += "demander" }, lancer = { calls += "lancer" })
        assertEquals("asked first; the run starts on the answer, whatever it is", listOf("demander"), calls)
    }
}
