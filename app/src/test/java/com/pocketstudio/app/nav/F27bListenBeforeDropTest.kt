package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.FirstListen
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Lot F27-B, SEA-32 (tour 3, it, Structure: « Ascolta : juste avant le premier grand moment » played from the Intro).
 * Guard: on a song just made, in French and in Italian, the card's « Écouter » starts the song on the part just before
 * its first Drop (not its first part), and that part is the one the play strip will start from.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class F27bListenBeforeDropTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() {
        h.finish()
        I18n.lang = Lang.FR
    }

    private fun song(style: String): Project {
        val s = StarterWizard.style(style)!!
        val p = StarterWizard.build(s, s.lines.associate { it.role to null as PadSample? }, s.melody.mood,
            StarterWizard.defaultParts(s).associateWith { StarterWizard.soundsFor(it, s).first() })
        return GuideStart.begin(p.copy(name = "Essai"), GuideStart.SONG,
            listOf(com.pocketstudio.model.guide.GuidePageText("Prêt", listOf("Intro, Drop."))))
    }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun listensBeforeTheDrop(lang: Lang, style: String) {
        h.start(lang = lang) { session.edit { song(style) } }
        h.vm.playStartsForTest = ArrayList()
        await("ready card") { shown("guide_option_drop") }
        val p = h.vm.project.value
        val start = FirstListen.startPart(p)
        assertTrue("$style: « Écouter » would start on the first part", start > 0)
        val node = compose.onNodeWithTag("guide_option_drop")
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
        assertEquals("$style (${lang.code}): what « Écouter » played", listOf("listen $start"), h.vm.playStartsForTest)
        val label = { i: Int -> "part $i (scene ${p.song[i].scene})" }
        assertEquals("$style (${lang.code}): the play strip starts on ${label(start)}, not ${label(0)}", start, h.vm.playFrom.value)
    }

    @Test
    fun houseInFrench() = listensBeforeTheDrop(Lang.FR, "house")

    @Test
    fun technoInItalian() = listensBeforeTheDrop(Lang.IT, "techno")
}
