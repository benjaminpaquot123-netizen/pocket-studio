package com.pocketstudio.bentest

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Lot sondes (S1 to S6): the engine's probes read by the robot (at most 4 times a second), folded into each listen's
 * bilan, written in the logbook and shown in the report, with the indicative orange (v27) and the two checks.
 */
class SondesTest {
    @Before
    fun setUp() = Ecoute.Registre.oublier()

    @After
    fun tearDown() {
        Ecoute.Registre.oublier()
        Ecoute.Registre.publier = null
    }

    private val flux = Ecoute.Flux(
        exclusif = true, mmap = true, bloc = 96, tampon = 192, tamponDepart = 192, tamponMax = 192, frequence = 48_000,
        sortie = "haut-parleur", reouvertures = 0, xruns = 0,
    )
    private val tel = Ecoute.Telephone(Appli.Chaleur(31.5f, 0, 0.4f), batteriePct = 80, enCharge = false, economie = false)

    private fun sondage(ms: Long, parts: List<Long>, pire: Float = 0.3f, cpu: Float = 0.2f, min: Int = 96, max: Int = 96, f: Ecoute.Flux = flux, t: Ecoute.Telephone? = tel) =
        Ecoute.Sondage(ms, parts, pire, cpu, min, max, f, t)

    private fun lus(from: Long, n: Int) = (1..n).map { Ecoute.Lu(from + it * 250L, 0, 0.2f, 0.5f) }

    /** A listen of 2 s: the robot's reading before it (ms 1000), then one with each of its 8 reads. */
    private fun ecoute(fin: List<Long>, pireFin: Float = 0.6f, fluxFin: Ecoute.Flux = flux, xruns: Int = 0): Ecoute.Bilan {
        Ecoute.Registre.noter(sondage(1000, listOf(100, 0, 0, 0, 0, 0)))
        for (k in 1..7) Ecoute.Registre.noter(sondage(1000 + k * 250L, listOf(100L + k, 0, 0, 0, 0, 0), pire = 0.3f, min = 64, max = 128))
        Ecoute.Registre.noter(sondage(3000, fin, pire = pireFin, cpu = 0.45f, min = 96, max = 384, f = fluxFin))
        return Ecoute.bilan(lus(1000, 8).map { it.copy(xruns = xruns) }, 0)
    }

    @Test
    fun aListenCarriesItsProbes() {
        val b = ecoute(listOf(1000, 50, 20, 0, 0, 0))
        val s = assertNotNull(b.sondes).let { b.sondes!! }
        assertEquals("the bins are the listen's own (end minus the reading before it)", listOf(900L, 50L, 20L, 0L, 0L, 0L), s.parts)
        assertEquals(0.6f, s.pire, 1e-6f)
        assertEquals("the worst block's thread CPU share", 0.45f, s.pireCpu, 1e-6f)
        assertEquals(64, s.framesMin)
        assertEquals(384, s.framesMax)
        assertEquals(20f / 970f, s.lourds(), 1e-6f)
        val text = s.lignes().joinToString("\n")
        for (word in listOf("< 25 %", "≥ 150 %", "exclusif", "MMAP", "haut-parleur", "48000 Hz", "réouvertures 0", "Téléphone au début", "Téléphone à la fin", "batterie 31.5 °C", "batterie 80 %", "en charge non", "économie d'énergie non")) {
            assertTrue("« $word » in the probes' lines:\n$text", text.contains(word))
        }
        assertFalse("no « ; » inside the logbook's text fields", s.ligne().substringAfter("texte=").contains(';'))
    }

    @Test
    fun withoutProbesNothingChanges() {
        val b = Ecoute.bilan(lus(1000, 8), 0)
        assertNull(b.sondes)
    }

    @Test
    fun overOnePercentHeavyIsAnIndicativeOrange() {
        val heavy = ecoute(listOf(900, 80, 15, 5, 0, 0)).sondes!!
        assertEquals("20 heavy blocks out of 900", 20f / 900f, heavy.lourds(), 1e-6f)
        assertNotNull(heavy.orange())
        assertTrue(heavy.orange()!!.startsWith(Ecoute.INDICATIF_V27))
        Ecoute.Registre.oublier()
        val light = ecoute(listOf(1000, 100, 1, 0, 0, 0)).sondes!!
        assertNull("1 heavy block out of 1000: green", light.orange())
    }

    @Test
    fun aBufferThatGrewWithoutDropoutIsAWrongCount() {
        val s = ecoute(listOf(1000, 0, 0, 0, 0, 0), fluxFin = flux.copy(tamponMax = 384)).sondes!!
        assertTrue(s.compteFaux())
        assertTrue(s.lignes().any { it.startsWith("Compte faux") })
        Ecoute.Registre.oublier()
        val ok = ecoute(listOf(1000, 0, 0, 0, 0, 0), fluxFin = flux.copy(tamponMax = 384, xruns = 2), xruns = 2).sondes!!
        assertFalse(ok.compteFaux())
    }

    @Test
    fun aBufferGrownBeforeTheListenIsNoWrongCount() {
        Ecoute.Registre.noter(sondage(500, listOf(0, 0, 0, 0, 0, 0), f = flux.copy(tamponMax = 384)))
        val s = Ecoute.Registre.run {
            noter(sondage(1000, listOf(100, 0, 0, 0, 0, 0), f = flux.copy(tamponMax = 384)))
            noter(sondage(3000, listOf(1000, 0, 0, 0, 0, 0), f = flux.copy(tamponMax = 384)))
            Ecoute.bilan(lus(1000, 8), 0).sondes!!
        }
        assertFalse("the buffer grew in an earlier listen, not in this one", s.compteFaux())
    }

    /** The robot's readings and the listens' reads are stamped with the same clock (else no listen ever finds its probes). */
    @Test
    fun theProbesUseTheListensClock() {
        val now = System.currentTimeMillis()
        assertTrue(kotlin.math.abs(Ecoute.Registre.maintenant() - now) < 5_000L)
    }

    @Test
    fun aReopenedStreamLeavesTheDropoutsUnjudged() {
        val s = ecoute(listOf(1000, 0, 0, 0, 0, 0), fluxFin = flux.copy(reouvertures = 1)).sondes!!
        assertTrue(s.reouverture())
        assertTrue(s.lignes().any { it.contains("coupures non jugées") })
    }

    @Test
    fun theRobotReadsAtMostFourTimesASecond() {
        assertTrue(Ecoute.Registre.aLire(1250, 1000))
        assertFalse(Ecoute.Registre.aLire(1249, 1000))
        assertTrue("the first read", Ecoute.Registre.aLire(5, 0))
    }

    @Test
    fun eachListenIsWrittenAndReportedWithItsLight() {
        val written = ArrayList<String>()
        Ecoute.Registre.publier = { written += it.ligne() }
        ecoute(listOf(900, 80, 15, 5, 0, 0))
        assertEquals("one line per listen", 1, written.size)
        val step = "lecture"
        val lines = listOf(
            Carnet.Ligne(1, Carnet.DEBUT, step, ""),
            Carnet.Ligne(2, Carnet.MESURE, step, "xruns=0;cpu=0.20"),
            // Written with no step's name (the robot's own logbook): it follows the listen's readings.
            Carnet.Ligne(3, Carnet.MESURE, "", written.single()),
            Carnet.Ligne(4, Carnet.REUSSI, step, "ok"),
        )
        val etapes = listOf(Etape(step, "Lecture du morceau", 1_000) { "ok" })
        assertEquals(Feu.ORANGE, Rapport.feux(lines, etapes)[step])
        val md = Rapport.markdown(lines, etapes, emptyList(), tout = true)
        assertTrue(md, md.contains("## Sondes du moteur"))
        assertTrue(md, md.contains("Lecture du morceau"))
        assertTrue(md, md.contains(Ecoute.INDICATIF_V27))
        // A light listen stays green.
        val green = listOf(lines[0], lines[1], Carnet.Ligne(3, Carnet.MESURE, "", "sondes;lourds=0.0010;compteFaux=0;reouverture=0;texte=x"), lines[3])
        assertEquals(Feu.VERT, Rapport.feux(green, etapes)[step])
    }
}
