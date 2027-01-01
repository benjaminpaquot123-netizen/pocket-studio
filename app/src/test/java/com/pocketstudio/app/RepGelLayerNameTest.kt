package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.StarterWizard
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

/** S-t17sons-3: « Un ancien morceau ouvert en anglais montre les noms de ses pads en anglais. » The assistant's doubled sounds. */
@RunWith(RobolectricTestRunner::class)
class RepGelLayerNameTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val role = StarterWizard.Role.Snare

    @After
    fun french() { I18n.lang = Lang.FR }

    /** The name the assistant saves, now, for the pad that doubles the snare. */
    private fun saved(): String {
        val vm = SoundLibraryViewModel(app)
        (0 until 16).forEach { vm.kitCache[it] = Pcm(FloatArray(960) { 0.1f }, 2, 48_000) }
        val techno = StarterWizard.style("techno")!!
        val style = techno.copy(id = "rep_gel", lines = listOf(techno.lines.first().copy(role = role, layers = listOf("kit:3"))))
        val extras = SoundLibraryViewModel::class.java.declaredMethods.first { it.name == "bodyExtras" }.apply { isAccessible = true }
        val out = extras.invoke(vm, style, mapOf<StarterWizard.Role, PadSample?>(role to null), HashMap<String, Pcm>(), Continuation<Any?>(EmptyCoroutineContext) {})
        return (out as StarterWizard.Extras).layers.values.single().name
    }

    @Test
    fun theDoubledSoundsNameIsKeptInFrenchWhateverTheLanguage() {
        for (lang in Lang.entries) {
            I18n.lang = lang
            assertEquals("$lang", "${role.title} +", saved())
        }
    }

    /** Made in one language, opened in another: the pad says it in the second. */
    @Test
    fun theDoubledSoundIsSaidInTheLanguageOfTheDay() {
        for (made in Lang.entries) {
            I18n.lang = made
            val name = saved()
            I18n.lang = Lang.EN
            assertEquals("made in $made", "${tr(role.title)} +", DefaultNames.shownSample(name))
        }
        assertTrue(tr(role.title) != role.title)
    }
}
