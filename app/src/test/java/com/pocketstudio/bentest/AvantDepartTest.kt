package com.pocketstudio.bentest

import android.media.AudioManager
import androidx.compose.ui.geometry.Rect
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot R4a (docs/audits/ultra/PLAN-ROBOT.md, D25 and D13): what the robot reads of the phone before it starts.
 * D25: the media volume at the start, at the end and at each change, the robot's own change for the
 * microphone written and put back. D13: the screen-off step reads the phone's sleep delay first.
 */
@RunWith(RobolectricTestRunner::class)
class AvantDepartTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private class Screen(val tags: Set<String> = emptySet()) : JourneyDriver {
        override fun count(tag: String, merged: Boolean) = if (tag in tags) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) = Unit
        override fun idle(ms: Long) = Thread.sleep(minOf(ms, 5))
        override fun tags(pattern: Regex) = tags.filter { pattern.matches(it) }
    }

    /** A song playing, loud enough. */
    private class Joue : Sonde {
        var playing = true
        override fun lire() = Sonde.Lecture(0, 0.2f, 0.5f, false, true, playing)
    }

    private open class Fausse(val vol: () -> Appli.Volume? = { null }, val veille: Long? = null) : Appli {
        override fun ouvrirStudio() = Unit
        override fun export() = Appli.ExportVu(false, emptyList(), null)
        override fun capture(file: File) = false
        override fun demander(question: String, maxMs: Long): Boolean? = true
        override fun volume() = vol()
        override fun veilleMs() = veille
    }

    private fun volumes(c: Carnet) = c.lines().filter { it.kind == Carnet.NOTE && it.text.startsWith("volume;") }.map { it.text }

    @Test
    fun `rouge - the volume is written at the start, at each change and at the end`() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        var v = Appli.Volume(7, 15)
        val sonde = Joue()
        val e = EssaiEclair(Journey(Screen()), sonde, Fausse({ v }), c, tmp.root, ecouteMs = 100, demarrageMs = 200)
        e.lancerLecture()
        v = Appli.Volume(10, 15)
        e.mesurer("style_house", 100)
        e.mesurer("style_house", 100)
        sonde.playing = false
        e.arreter()
        v = Appli.Volume(3, 15, muet = true)
        sonde.playing = true
        e.lancerLecture()
        c.add(Carnet.REUSSI, "style_house")
        e.question()
        assertEquals(listOf("volume;depart;7/15", "volume;change;10/15", "volume;change;3/15;coupé", "volume;fin;3/15;coupé"), volumes(c))
    }

    @Test
    fun `rouge - the robot's own volume for the microphone is written, put back, and not read as a change`() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val audio = context.getSystemService(AudioManager::class.java)
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 2, 0)
        val c = Carnet(File(tmp.root, "m.tsv"))
        val read = { Appli.Volume(audio.getStreamVolume(AudioManager.STREAM_MUSIC), max) }
        val e = EssaiEclair(Journey(Screen()), Joue(), Fausse(read), c, tmp.root, ecouteMs = 100, demarrageMs = 200)
        val hp = HautParleurReel(context, c)
        e.lancerLecture()
        hp.reglerVolume()
        val set = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        assertTrue("the robot raised it for its listening: $set", set > 2)
        e.mesurer("micro_style_house", 100)
        hp.remettreVolume()
        assertEquals("put back", 2, audio.getStreamVolume(AudioManager.STREAM_MUSIC))
        e.lancerLecture()
        assertEquals(listOf("volume;depart;2/$max", "volume;robot_regle;$set/$max;avant=2/$max", "volume;robot_remis;2/$max"), volumes(c))
    }

    @Test
    fun `a new logbook at the same place starts with the volume again, and a run opening on the microphone too`() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val audio = context.getSystemService(AudioManager::class.java)
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 4, 0)
        val file = File(tmp.root, "r.tsv")
        var clock = 1_000L
        val read = { Appli.Volume(audio.getStreamVolume(AudioManager.STREAM_MUSIC), max) }
        val first = Carnet(file) { clock }
        repeat(30) { first.add(Carnet.MESURE, "x", "a long line before the volume, to make the old logbook long") }
        EssaiEclair(Journey(Screen()), Joue(), Fausse(read), first, tmp.root, demarrageMs = 200).lancerLecture()
        // « Recommencer »: the logbook deleted, the process alive, a new run without a closing line before.
        file.delete()
        clock = 2_000L
        val again = Carnet(file) { clock }
        repeat(40) { again.add(Carnet.MESURE, "x", "a longer logbook than the first one at its volume line") }
        val hp = HautParleurReel(context, again)
        hp.reglerVolume()
        hp.remettreVolume()
        assertEquals("volume;depart;4/$max", volumes(again).first())
    }

    @Test
    fun `rouge - a sleep of 10 min longer than the wait is not played, with its reason`() {
        val c = Carnet(File(tmp.root, "v.tsv"))
        var kept = 0
        val t = ToutTester(Journey(Screen()), Joue(), object : Fausse(veille = 600_000) {
            override fun garderEcran(on: Boolean) { kept++ }
        }, c, tmp.root, attenteEteintMs = 300_000)
        val started = System.currentTimeMillis()
        assertEquals("pas joué : veille réglée à 10 min", t.ecranEteint())
        assertTrue("no wait for nothing", System.currentTimeMillis() - started < 10_000)
        assertEquals("the screen setting is not touched", 0, kept)
        assertEquals(Feu.GRIS.mot + ";pas joué : veille réglée à 10 min", c.lines().single { it.kind == Carnet.FEU }.text)
        assertEquals(ToutTester.NON_MESURE + ";pas joué : veille réglée à 10 min", c.lines().single { it.kind == Carnet.NOTE && it.text.startsWith(ToutTester.NON_MESURE) }.text)
    }

    @Test
    fun `rouge - a sleep of 30 s plays the screen-off step`() {
        val c = Carnet(File(tmp.root, "w.tsv"))
        var read = 0
        // The first look at the screen means the step went on to make its song.
        val going = object : JourneyDriver by Screen() {
            override fun count(tag: String, merged: Boolean): Int = error("joué")
        }
        val t = ToutTester(Journey(going), Joue(), object : Fausse() {
            override fun veilleMs(): Long { read++; return 30_000 }
        }, c, tmp.root, attenteEteintMs = 300_000)
        val err = runCatching { t.ecranEteint() }.exceptionOrNull()
        assertEquals("joué", err?.message)
        assertEquals("the sleep is read", 1, read)
        assertTrue(c.lines().none { it.kind == Carnet.FEU })
        assertTrue(c.lines().any { it.kind == Carnet.NOTE && it.text == "veille;30 s" })
    }
}
