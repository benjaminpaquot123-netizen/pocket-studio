package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.library.libraryCategories
import com.pocketstudio.app.library.soundCategories
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideSheets
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext

/** Lot REP-T17-SONS: the names of the sounds, their packs and the song's parts, as they are written. */
@RunWith(RobolectricTestRunner::class)
class RepT17SonsNamesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val others = Lang.entries - Lang.FR

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun eachLanguage(check: (Lang) -> Unit) = others.forEach { I18n.lang = it; check(it) }

    private fun track(name: String) = InstrumentTrack(id = 0, name = "x", engine = 2, sampled = SampledPatch(file = "a.wav", name = name))

    /** T17-109: « Dans les 14 langues, un son de la famille « Sélection… » porte le mot de la langue partout. » The track's name. */
    @Test
    fun aTracksPackSoundSaysItsPackInTheLanguage() {
        assertEquals("Kick 1 · Sélection Hard", GuideSheets.soundName(track("Kick 1 · Sélection Hard")))
        eachLanguage {
            val shown = GuideSheets.soundName(track("Kick 1 · Sélection Hard"))
            assertTrue("$it: $shown", tr("Sélection Hard") in shown && "Sélection" !in shown)
        }
    }

    /** T17-109: a song made before, its name cut at 40 letters in the middle of the pack's: no half French word. */
    @Test
    fun aNameCutInItsPackDropsThePiece() {
        val old = "Une basse tres longue vraiment · Sélection Boom bap".take(40)
        assertEquals(old, GuideSheets.soundName(track(old)))
        eachLanguage {
            val shown = GuideSheets.soundName(track(old))
            assertTrue("$it: $shown", shown.isNotBlank() && "Sélec" !in shown)
        }
    }

    /** T17-109: a new song's name is never cut in the middle of its pack's. */
    @Test
    fun aNewSongsSoundIsNotCutInItsPacksName() {
        val long = "Une basse tres longue vraiment"
        val pack = PackManifest("sel", "Sélection Boom bap", sounds = listOf(PackSound("b.flac", "bass", long)))
        val sound = StarterWizard.soundsFor(StarterWizard.Part.Bass, StarterWizard.style("techno")!!, listOf(pack)).first { it.sampled?.file?.contains("sel/") == true }
        assertEquals(long, sound.sampled!!.name)
    }

    /** T17-109: the families the library and the assistant list. */
    @Test
    fun aFamilyNamesItsPackInTheLanguage() {
        val pack = PackManifest("sel", "Sélection Hard", sounds = listOf(PackSound("k.flac", "kick", "Kick 1"), PackSound("s.flac", "stab", "Stab 1")))
        eachLanguage { lang ->
            val labels = (soundCategories(StarterWizard.Role.Kick, "techno", listOf(pack)) + libraryCategories("stab", listOf(pack))).map { it.title }.filter { " · " in it }
            assertEquals(2, labels.size)
            labels.forEach { assertTrue("$lang: $it", it.endsWith(tr("Sélection Hard"))) }
        }
    }

    /** T17-109: the note of a song made with a built-in sound instead of a pack's. */
    @Test
    fun theNoteOfAReplacedSoundNamesItsPackInTheLanguage() {
        val vm = SoundLibraryViewModel(app)
        val notice = SoundLibraryViewModel::class.java.getDeclaredMethod("fallbackNotice", List::class.java).apply { isAccessible = true }
        eachLanguage {
            val said = notice.invoke(vm, listOf("Kick 1 · Sélection Hard", "Clap 1 · Sélection Trap")) as String
            assertTrue("$it: $said", "Sélection" !in said && tr("Sélection Hard") in said && tr("Sélection Trap") in said)
        }
    }

    /** T17-112: « Le nom « Caisse claire (snare) + » est dans la langue de l'appli. » */
    @Test
    fun theLayersPadIsNamedInTheLanguage() {
        val vm = SoundLibraryViewModel(app)
        (0 until 16).forEach { vm.kitCache[it] = Pcm(FloatArray(960) { 0.1f }, 2, 48_000) }
        val techno = StarterWizard.style("techno")!!
        val role = StarterWizard.Role.Snare
        val line = techno.lines.first().copy(role = role, layers = listOf("kit:3"))
        val style = techno.copy(id = "rep_t17_sons", lines = listOf(line))
        val extras = SoundLibraryViewModel::class.java.declaredMethods.first { it.name == "bodyExtras" }.apply { isAccessible = true }
        fun name(): String {
            val out = extras.invoke(vm, style, mapOf<StarterWizard.Role, PadSample?>(role to null), HashMap<String, Pcm>(), Continuation<Any?>(EmptyCoroutineContext) {})
            return (out as StarterWizard.Extras).layers.values.single().name
        }
        assertEquals("Caisse claire (snare) +", name())
        eachLanguage {
            // S-t17sons-3: the name is saved in French; the pad shows it in the language.
            val said = com.pocketstudio.model.DefaultNames.shownSample(name())
            assertTrue("$it: $said", said.startsWith(tr(role.title).take(30)) && said.endsWith(" +"))
        }
    }
}
