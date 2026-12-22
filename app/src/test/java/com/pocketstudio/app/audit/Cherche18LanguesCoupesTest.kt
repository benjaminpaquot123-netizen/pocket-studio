package com.pocketstudio.app.audit

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.junit.runners.model.TestClass
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.lang.reflect.InvocationTargetException

/**
 * Searcher round 18, zone « langues »: words an app screen cuts on a small phone (360 × 780 dp), in French at the normal
 * size, in French with Android's « large text » (130 %), or in another language at the normal size. Each test draws a real
 * registry screen and asks that the named words are whole. Red on the frozen commit 3d7ac8d15.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class Cherche18LanguesCoupesTest {

    private val screens by lazy { ScreenRegistry.screens().associateBy { it.id } }

    private val golden = listOf("record", "compare", "verify").map { "roborazzi.test.$it" }
    private val before = golden.associateWith { System.getProperty(it) }

    @After
    fun french() {
        before.forEach { (k, v) -> if (v == null) System.clearProperty(k) else System.setProperty(k, v) }
        SettingsStore.forgetForTests()
        I18n.lang = Lang.FR
        I18n.everyday = false
    }

    // ---- Pad Live

    @Test
    fun thePadSaysHowItPlays_french() = whole("PadLiveScreenshotTest.padLive", "fr", 1f, "boucle", "coup", "coup · #")

    @Test
    fun thePadSaysHowItPlays_otherLanguages() {
        whole("PadLiveScreenshotTest.padLive", "de", 1f, "coup", "tenir", "coup · #")
        whole("PadLiveScreenshotTest.padLive", "nl", 1f, "tenir", "coup · #")
        whole("PadLiveScreenshotTest.padLive", "it", 1f, "coup · #")
    }

    @Test
    fun theRecordButtonOfThePadsIsWhole() {
        whole("PadLiveScreenshotTest.padLive", "de", 1f, "Enregistrer ce que je joue")
        whole("PadLiveScreenshotTest.padLive", "it", 1f, "Enregistrer ce que je joue")
        whole("PadLiveScreenshotTest.padLive", "id", 1f, "Enregistrer ce que je joue")
    }

    @Test
    fun theRunningTakeSaysHowToFinish_french() = whole("PadLiveScreenshotTest.padLiveRecording", "fr", 1f, "%d mesures · touche pour finir")

    @Test
    fun theRunningTakeSaysHowToFinish_german() = whole("PadLiveScreenshotTest.padLiveRecording", "de", 1f, "%d mesures · touche pour finir")

    // ---- Cutting a sound

    @Test
    fun theCuttingToolsAreWhole_german() = whole("CutScreenshotTest.cutScreen", "de", 1f, "Couper ici", "Enlever", "Au temps")

    @Test
    fun theCuttingToolsAreWhole_frenchLargeText() = whole("CutScreenshotTest.cutScreen", "fr", 1.3f, "Couper ici", "Enlever", "Boucle", "Au temps")

    // ---- Live

    @Test
    fun resetEverythingIsWhole_german() = whole("ScreenshotTest.livePadsFullFx", "de", 1f, "Tout remettre")

    @Test
    fun resetEverythingIsWhole_frenchLargeText() = whole("ScreenshotTest.livePadsFullFx", "fr", 1.3f, "Tout remettre")

    @Test
    fun stopEverythingIsWholeWhileRecording() = whole("RecordScreenshotTest.livePadsFullRec", "fr", 1f, "Tout couper")

    @Test
    fun theLiveHintKeepsItsLongPress() = whole("RecordScreenshotTest.livePadsFullRec", "fr", 1.3f, "Touche : jouer · appui long : changer")

    @Test
    fun recordingACellSaysHowToStop_german() = whole("ScreenshotTest.liveCellRecording", "de", 1f, "%1\$s · brique %2\$s : joue, puis retouche la case pour arrêter.")

    @Test
    fun recordingACellSaysHowToStop_frenchLargeText() = whole("ScreenshotTest.liveCellRecording", "fr", 1.3f, "%1\$s · brique %2\$s : joue, puis retouche la case pour arrêter.")

    @Test
    fun copyingACellSaysWhereToPutIt() = whole("ScreenshotTest.liveCellCopy", "de", 1f, "Touche la case à copier dans %1\$s · brique %2\$s.")

    @Test
    fun thePolishRecordingAdviceIsWhole() = whole("RecordScreenshotTest.livePadsFullRec", "pl", 1f, "Pads enregistrés, pas M : pour un break, utilise ■.")

    @Test
    fun aWaitingPadSaysSo_frenchLargeText() = whole("ScreenshotTest.livePadsFull12", "fr", 1.3f, "en attente")

    @Test
    fun theHeldEffectsKeepTheirNames_frenchLargeText() = whole("ScreenshotTest.liveFxLock", "fr", 1.3f, "Rembobiner", "Demi-tempo", "Sans graves", "Sans médiums")

    // ---- Everything else

    @Test
    fun theSongPiecesAreNotSpelledLetterByLetter_frenchLargeText() = whole("ScreenshotTest.remixInProject", "fr", 1.3f, "Voix", "Batterie")

    @Test
    fun theSongPiecesAreNotSpelledLetterByLetter_polish() = whole("ScreenshotTest.remixInProject", "pl", 1f, "Batterie")

    @Test
    fun theBinKeepsItsCountAndItsDays_frenchLargeText() = whole("ScreenshotTest.projectsTrash", "fr", 1.3f, "Corbeille (%d)", "gardés 30 jours")

    @Test
    fun theTakeWarningIsWhole_frenchLargeText() = whole("RecordScreenshotTest.recordStates", "fr", 1.3f, "La prise commence après le décompte.", "Enregistrement")

    @Test
    fun theRecordButtonOfMySoundsIsOneWord() = whole("MySoundsScreenshotTest.mySoundsEdit", "fr", 1f, "Enregistrer")

    @Test
    fun theOkOfThePartLengthIsOneWord() = whole("ScreenshotTest.partSheet", "fr", 1f, "OK")

    @Test
    fun thePluggedKeyboardKeepsItsName_frenchLargeText() = whole("ScreenshotTest.midi", "fr", 1.3f, "=Arturia MiniLab 3", "=Clavier Bluetooth")

    @Test
    fun theSamplerButtonsSayWhereTheSoundComesFrom_french() = whole("ScreenshotTest.sampledInstrument", "fr", 1f, "  Bibliothèque", "  Un fichier")

    @Test
    fun theSamplerButtonsSayWhereTheSoundComesFrom_dutch() = whole("ScreenshotTest.sampledInstrument", "nl", 1f, "  Bibliothèque", "  Un fichier")

    @Test
    fun theOctaveOfTheChordPadsIsWhole_frenchLargeText() = whole("ScreenshotTest.synthChordPads", "fr", 1.3f, "Octave %d")

    @Test
    fun theModulationKeepsItsName_frenchLargeText() = whole("ScreenshotTest.playPanel", "fr", 1.3f, "Modul.")

    @Test
    fun whatPlaysKeepsItsEnd_frenchLargeText() = whole("ScreenshotTest.foldedCards", "fr", 1.3f, "Ce qui joue dans le morceau")

    @Test
    fun theSixteenPadsKeepTheirNames_french() = whole("ScreenshotTest.allPads", "fr", 1f, "Charley ouvert", "Tom médium")

    @Test
    fun theNotificationTitleIsNotSplit_german() = whole("ScreenshotTest.background", "de", 1f, "=1. WIEDERGABE-BENACHRICHTIGUNG")

    // ---- A phone lying down

    @Test
    fun lyingDownThePadLiveRecordButtonSaysWhatItDoes() = whole("PadLiveScreenshotTest.padLive", "fr", 1f, "Enregistrer ce que je joue", qualifiers = LYING)

    @Test
    fun lyingDownThePadSaysWhatItsHeightDoes() = whole("PadLiveScreenshotTest.padLive", "fr", 1f, "grave ↔ aigu", qualifiers = LYING)

    @Test
    fun lyingDownThePadSaysHowItPlays() = whole("PadLiveScreenshotTest.padLive", "fr", 1f, "boucle", "coup · #", qualifiers = LYING)

    @Test
    fun lyingDownAWaitingPadSaysSo() = whole("ScreenshotTest.livePadsFullFx", "fr", 1f, "en attente", qualifiers = LYING)

    /** Fails when a finding of kind CUT on [screen] is one of [french] (keys; `%…` and `#` stand for a value, « = » opens a name shown as it is). */
    private fun whole(screen: String, code: String, font: Float, vararg french: String, qualifiers: String? = null) {
        qualifiers?.let { RuntimeEnvironment.setQualifiers(it) }
        val lang = Lang.entries.first { it.code == code }
        val wanted = french.map { key ->
            if (key.startsWith("=")) return@map Regex(Regex.escape(key.drop(1)))
            val word = key.removeSuffix(" · #")
            if (lang != Lang.FR) assertTrue("« $word » is no longer a key of the catalogue", I18n.table(lang).containsKey(word))
            val said = (I18n.table(lang)[word] ?: word) + if (key.endsWith(" · #")) " · %d" else ""
            Regex(said.trim().split(Regex("""%(?:\d\$)?[ds]""")).joinToString(".*") { Regex.escape(it) })
        }
        val cut = cuts(screens.getValue(screen), lang, font).filter { f ->
            val text = f.what.trim().removePrefix("▾").removePrefix("▸").trim()
            wanted.any { it.matches(text) }
        }
        assertEquals("$screen, $code, ×$font", emptyList<String>(), cut.map { "« ${it.what} » ${it.detail}" }.distinct())
    }

    /** Draws registry screen [s] with its own rules in [lang] at [font] and returns what it cuts. */
    private fun cuts(s: ScreenRegistry.Screen, lang: Lang, font: Float): List<LayoutScan.Finding> {
        RuntimeEnvironment.setFontScale(font)
        golden.forEach { System.setProperty(it, "false") } // measured, never compared to an image
        val cls = Class.forName(s.className, true, javaClass.classLoader)
        I18n.lang = lang
        val target = cls.getConstructor().newInstance()
        val tc = TestClass(cls)
        val rules = tc.getAnnotatedMethodValues(target, Rule::class.java, TestRule::class.java) +
            tc.getAnnotatedFieldValues(target, Rule::class.java, TestRule::class.java)
        val compose = rules.filterIsInstance<ComposeTestRule>().first()
        var found: List<LayoutScan.Finding>? = null
        var statement: Statement = object : Statement() {
            override fun evaluate() {
                tc.getAnnotatedMethods(Before::class.java).forEach { it.invokeExplosively(target) }
                I18n.lang = lang
                try {
                    // Some screens end on a check of their French words: the screen is drawn all the same.
                    try { ScreenRegistry.method(cls, s).invoke(target) } catch (_: InvocationTargetException) { }
                    val density = ApplicationProvider.getApplicationContext<android.content.Context>().resources.displayMetrics.density
                    found = LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CUT)).filterNot { "edge (" in it.detail }
                } finally {
                    tc.getAnnotatedMethods(After::class.java).forEach { runCatching { it.invokeExplosively(target) } }
                }
            }
        }
        for (r in rules) statement = r.apply(statement, Description.createTestDescription(cls, s.method))
        statement.evaluate()
        return checkNotNull(found) { "${s.id} was not measured" }
    }

    private companion object {
        const val LYING = "w780dp-h360dp-land-xxhdpi"
    }
}
