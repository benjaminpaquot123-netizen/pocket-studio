package com.pocketstudio.app

import com.pocketstudio.app.recette.LocalizedAssets
import com.pocketstudio.app.sounds.familyOfTrack
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * C18T-N5. AIL-36: « Un basson n'est pas traité comme une basse, nulle part dans l'appli. » (the sound browser).
 * V1-268: « Le numéro de version est le même partout. » The `control…` ones were green before the fix.
 */
@RunWith(RobolectricTestRunner::class)
class C18tN5NamesTest {
    private fun track(name: String, pitch: Int) = InstrumentTrack(1, name, notes = NoteClip(notes = listOf(Note(0, 24, pitch))))

    @Test
    fun aBassoonsSoundsDoNotOpenOnTheBasses() {
        assertNull(familyOfTrack("Basson"))
        assertNull(familyOfTrack("Bassoon 2"))
        listOf("Basson", "Bassoon 2", "Contrebasson", "Fagott", "Fagotto").forEach { assertEquals(it, "Leads", familyOfTrack(track(it, 36))) }
    }

    @Test
    fun control_aBassStillOpensOnTheBasses() {
        listOf("Basse", "Bass 2", "808", "Contrebasse", "Basse et basson").forEach { assertEquals(it, "Basses", familyOfTrack(it)) }
        assertEquals("Basses", familyOfTrack(track("Piste 2", 36)))
        assertEquals("Leads", familyOfTrack(track("Piste 2", 72)))
    }

    /** The number Android shows (« À propos », the installer) is the one the app says. */
    @Test
    fun androidSaysTheAppsNumber() = assertEquals(AppInfo.versionName, BuildConfig.VERSION_NAME)

    @Test
    fun theEngineAloneReportReadsTheAppsNumber() {
        val body = File("src/benTest/java/com/pocketstudio/bentest/BenTestActivity.kt").readText()
            .substringAfter("fun versionMoteurSeul()").substringBefore("\n    }")
        assertTrue(body, "AppInfo.versionName" in body)
        assertFalse(body, "getPackageInfo" in body)
    }

    private fun asset(name: String) = File("src/main/assets", name).takeIf { it.isFile }?.readText()
    private fun number(text: String) = Regex("""v\d+\.\d+""").find(text)!!.value

    @Test
    fun theHindiNewsIsThisVersions() {
        val fr = asset("changelog.txt")!!
        val hi = asset("changelog.hi.txt")!!
        assertEquals("v${AppInfo.NUMBER}.${AppInfo.FIX}", number(fr))
        assertEquals(number(fr), number(hi))
        assertEquals("the same lines", fr.lines().count { it.isNotBlank() }, hi.lines().count { it.isNotBlank() })
        assertEquals("the Hindi file is the one shown", hi.trim(), LocalizedAssets.changelog("hi", ::asset))
    }
}
