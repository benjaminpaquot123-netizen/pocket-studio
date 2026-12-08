package com.pocketstudio.app.guide

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * F56, DIALOG-10: « Quand je change de langue, toute l'interface passe dans la nouvelle langue,
 * barre du guide comprise. » The Guide's bar (its step line) is written again in the new language.
 */
@RunWith(RobolectricTestRunner::class)
class F56GuideLanguageTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After fun back() { I18n.lang = Lang.FR }

    private fun jumpUp(): Project {
        val style = StarterWizard.style("jump_up")!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    @Test
    fun theGuideBarFollowsANewLanguage() {
        File(app.filesDir, "projects").deleteRecursively()
        I18n.lang = Lang.KO
        val vm = RhythmViewModel(app).also { v -> v.session.edit { jumpUp() } }
        val guide = vm.guide
        guide.setLanguage(Lang.KO)
        await("first analysis") { !guide.ui.value.loading && guide.ui.value.next != null }
        val korean = guideStepLine(guide.ui.value)
        val id = guide.ui.value.next!!.id

        I18n.lang = Lang.EN
        // At once, before the Guide has written its step again: never the old language on the bar.
        val meanwhile = guideStepLine(guide.ui.value)
        assert(meanwhile.none { it in '\uAC00'..'\uD7A3' }) { "the bar stays Korean meanwhile: $meanwhile" }
        guide.setLanguage(Lang.EN)
        await("the bar in English") { guide.ui.value.lang == Lang.EN && guideStepLine(guide.ui.value).isNotEmpty() }
        assertEquals(id, guide.ui.value.next!!.id)
        val english = guideStepLine(guide.ui.value)
        assert(english.isNotEmpty()) { "the bar stays empty" }
        assertNotEquals(korean, english)
        assert(english.none { it in '가'..'힣' }) { "still Korean: $english" }
    }
}
