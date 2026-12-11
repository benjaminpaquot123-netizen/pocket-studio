package com.pocketstudio.bentest

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * AUDIO-FULL: the « Moteur seul » report says why the phone gave no MMAP / exclusive output: what the app asked, what
 * it got, the phone's own MMAP rule for the output in use, and which of the tried settings (if any) obtains MMAP.
 */
class MoteurSeulAudioTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val base = """
        sdk=37
        ask.sharing=exclusive
        ask.perf=lowlatency
        ask.rate=48000
        ask.format=float
        ask.channels=2
        got.api=aaudio
        got.sharing=shared
        got.perf=lowlatency
        got.rate=48000
        got.format=float
        got.channels=2
        got.burst=192
        got.buffer=384
        got.mmap=0
        got.device=3
        device.type=2
        mmap.supported=0
        mmap.enabled=0
    """.trimIndent()

    private fun avec(vararg plus: String) = base + "\n" + plus.joinToString("\n")

    @Test
    fun askedAndGotAreBothWritten() {
        val s = MoteurSeul.sortieAudio(base)!!
        assertTrue(s, s.contains("## Sortie audio"))
        assertTrue(s, s.contains("Demandé : AAudio exclusif, basse latence, 48000 Hz, float, 2 canaux."))
        assertTrue(s, s.contains("Obtenu : AAudio partagé, basse latence, 48000 Hz, float, 2 canaux, MMAP non, bloc 192, tampon 384."))
    }

    @Test
    fun phoneRuleNeverOnTheOutputInUseIsNamedAsTheCause() {
        val s = MoteurSeul.sortieAudio(avec("policy.2=1", "policy.4=2", "policy.11=2"))!!
        assertTrue(s, s.contains("Cause : le téléphone interdit le MMAP sur cette sortie (haut-parleur). C'est un réglage du constructeur : l'appli ne peut pas le forcer."))
        assertTrue(s, s.contains("Sorties où le téléphone autorise le MMAP : casque filaire, USB."))
    }

    @Test
    fun systemPropertyNeverIsTheCauseWhenThePerOutputRuleCannotBeRead() {
        val s = MoteurSeul.sortieAudio(avec("prop.aaudio.mmap_policy=1"))!!
        assertTrue(s, s.contains("Cause : le téléphone interdit le MMAP (aaudio.mmap_policy = 1). C'est un réglage du constructeur : l'appli ne peut pas le forcer."))
    }

    @Test
    fun allowedButNotGivenPointsAtTheSettingThatObtainsIt() {
        val s = MoteurSeul.sortieAudio(avec("policy.2=2", "probe.float-48000-media=0,shared,lowlatency,192,48000", "probe.i16-auto-media=1,exclusive,lowlatency,96,48000"))!!
        assertTrue(s, s.contains("Cause : le téléphone autorise le MMAP sur cette sortie mais ne l'a pas donné avec nos réglages. Le réglage « i16-auto-media » l'obtient."))
        assertTrue(s, s.contains("| i16-auto-media | oui | exclusif | oui | 96 | 48000 |"))
        assertTrue(s, s.contains("| float-48000-media | non | partagé | oui | 192 | 48000 |"))
    }

    @Test
    fun allowedButNoTriedSettingObtainsIt() {
        val s = MoteurSeul.sortieAudio(avec("policy.2=2", "probe.float-48000-media=0,shared,lowlatency,192,48000"))!!
        assertTrue(s, s.contains("Cause : le téléphone autorise le MMAP sur cette sortie mais ne l'a pas donné avec nos réglages. Aucun des réglages essayés ne l'obtient."))
    }

    @Test
    fun nothingRefusedSaysSo() {
        val s = MoteurSeul.sortieAudio(base.replace("got.sharing=shared", "got.sharing=exclusive").replace("got.mmap=0", "got.mmap=1"))!!
        assertTrue(s, s.contains("Rien n'est refusé : MMAP et exclusif obtenus."))
        assertFalse(s, s.contains("Cause :"))
    }

    @Test
    fun mmapWithoutExclusiveSaysSo() {
        val s = MoteurSeul.sortieAudio(base.replace("got.mmap=0", "got.mmap=1"))!!
        assertTrue(s, s.contains("Cause : MMAP obtenu, exclusif refusé : le téléphone ne donne pas l'exclusif sur cette sortie, ou une autre appli le tient."))
    }

    @Test
    fun fastPathRefusedIsSaid() {
        val s = MoteurSeul.sortieAudio(base.replace("got.perf=lowlatency", "got.perf=none"))!!
        assertTrue(s, s.contains("Chemin rapide (FAST) refusé"))
    }

    @Test
    fun phoneFactsAndRawLinesAreKept() {
        val s = MoteurSeul.sortieAudio(avec("java.rate=48000", "java.burst=192", "java.low_latency=1", "java.pro=0", "prop.ro.soc.model=XYZ"))!!
        assertTrue(s, s.contains("Téléphone : fréquence native 48000 Hz, bloc natif 192, basse latence annoncée oui, audio pro annoncé non."))
        assertTrue(s, s.contains("prop.ro.soc.model=XYZ"))
    }

    @Test
    fun emptyDiagnosticGivesNoSection() {
        assertNull(MoteurSeul.sortieAudio("  \n"))
    }

    @Test
    fun reportHeadCarriesTheAudioSection() {
        val r = MoteurSeul.Resultat("pop", 17940, 0, 0.3f, 0.2f, 0.5f, false, 30.0, null, 40.0, mediane = 0, p99 = 0, tamponDepart = 192, tamponFin = 192, total = 17940)
        val tsv = MoteurSeul.Resultat.ENTETE + "\n" + r.ligne("2026-12-11 10:00", "v31") + "\n"
        val md = MoteurSeul.markdown(tsv, avec("policy.2=1"))!!
        assertTrue(md, md.contains("## Sortie audio"))
        assertTrue(md, md.contains("le téléphone interdit le MMAP sur cette sortie (haut-parleur)"))
        assertFalse(MoteurSeul.markdown(tsv)!!.contains("## Sortie audio"))
    }

    private class Faux(val diag: String?, val demarre: Boolean = true) : MoteurSeul.Moteur {
        var t = 0L
        override fun disponible() = true
        override fun demarrer() = demarre
        override fun son(id: Int, data: FloatArray, canaux: Int, rate: Int) = Unit
        override fun poser(genre: String, index: Int, id: Int) = Unit
        override fun instrument(a: Int) = Unit
        override fun stems() = Unit
        override fun envoyer(type: Int, value: Float, a: Int, b: Int) = true
        override fun swaps() = (t / 2000).toInt()
        override fun lire() = Sonde.Lecture(0, 0.2f, 0.5f, false, true, true, cpuWorst = 0.3f, buffer = 192)
        override fun arreter() = Unit
        override fun liberer() = Unit
        override fun latence() = 30.0
        override fun diagnosticAudio() = diag
    }

    @Test
    fun aPassLeavesTheDiagnosticNextToItsLines() {
        val rapport = File(tmp.newFolder(), "moteur-seul/rapport.tsv")
        val m = Faux(base)
        runBlocking {
            MoteurSeul.passage(m, null, rapport, tmp.newFolder(), "v31", maintenant = { m.t }, attendre = { m.t += it }, io = Dispatchers.Unconfined, noms = listOf("pop"), secondes = 2)
        }
        val audio = MoteurSeul.audioDe(rapport)
        assertTrue(audio.isFile)
        assertEquals(base, audio.readText())
    }

    @Test
    fun aPassWithoutDiagnosticLeavesNoStaleFile() {
        val rapport = File(tmp.newFolder(), "moteur-seul/rapport.tsv")
        MoteurSeul.audioDe(rapport).apply { parentFile!!.mkdirs(); writeText("old") }
        val m = Faux(null)
        runBlocking {
            MoteurSeul.passage(m, null, rapport, tmp.newFolder(), "v31", maintenant = { m.t }, attendre = { m.t += it }, io = Dispatchers.Unconfined, noms = listOf("pop"), secondes = 2)
        }
        assertFalse(MoteurSeul.audioDe(rapport).exists())
    }

    @Test
    fun anUnsetSystemPropertyIsNotReadAsForbidden() {
        val s = MoteurSeul.sortieAudio(avec("prop.aaudio.mmap_policy="))!!
        assertFalse(s, s.contains("interdit"))
        assertTrue(s, s.contains("Cause : inconnue : le téléphone ne dit pas sa règle MMAP pour cette sortie (haut-parleur)."))
    }

    @Test
    fun aSettingThatObtainsMmapWinsOverTheSystemProperty() {
        val s = MoteurSeul.sortieAudio(avec("prop.aaudio.mmap_policy=1", "probe.i16-auto-media=1,exclusive,lowlatency,96,48000"))!!
        assertFalse(s, s.contains("interdit"))
        assertTrue(s, s.contains("Cause : nos réglages n'obtiennent pas le MMAP. Le réglage « i16-auto-media » l'obtient."))
    }

    @Test
    fun aPassThatDoesNotStartLeavesNoStaleDiagnostic() {
        val rapport = File(tmp.newFolder(), "moteur-seul/rapport.tsv")
        MoteurSeul.audioDe(rapport).apply { parentFile!!.mkdirs(); writeText("old") }
        val m = Faux(base, demarre = false)
        runBlocking {
            MoteurSeul.passage(m, null, rapport, tmp.newFolder(), "v31", maintenant = { m.t }, attendre = { m.t += it }, io = Dispatchers.Unconfined, noms = listOf("pop"), secondes = 2)
        }
        assertFalse(MoteurSeul.audioDe(rapport).exists())
    }
}
