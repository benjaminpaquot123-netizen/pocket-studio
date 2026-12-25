package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Tour 9, series 4, T2 (seat c: pt-BR, a phone, 200 %, image 201): at the course's end « Fechar o tutorial » was cut at
 * the bottom of the panel. The end's two buttons (« Recommencer le tuto », « Fermer le tuto ») are whole in sight,
 * inside the panel, at 200 %, on a phone and on the smaller phone360.
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class T9S4EndButtonsWholeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @Before
    fun bigFont() {
        org.robolectric.RuntimeEnvironment.setFontScale(2f)
    }

    @After
    fun end() {
        org.robolectric.RuntimeEnvironment.setFontScale(1f)
        h.finish()
    }

    private fun idle() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        compose.mainClock.advanceTimeBy(50)
        compose.waitForIdle()
    }

    private fun bounds(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.boundsInRoot

    private fun endButtonsWhole(style: String, lang: Lang) {
        val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile)
        val all = chapters.flatMap { it.steps }.map { it.id }.toSet()
        h.start(simple = true, lang = lang, build = {
            session.edit { TutoTarget.of(style)!!.blank() }
            com.pocketstudio.app.tuto.PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Facile, done = all, current = chapters.last().steps.last().id))
        })
        val end = System.currentTimeMillis() + 30_000
        while (bounds("tuto_end_close") == null) { idle(); check(System.currentTimeMillis() < end) { "the end card: not in time" } }
        repeat(10) { idle() }
        val panel = bounds("tuto_panel")!!
        val least = 47 * compose.density.density
        for (tag in listOf("tuto_restart_finished", "tuto_end_close")) {
            val b = bounds(tag)!!
            assertTrue("$lang: « $tag » cut: ${b.height} px shown of 48 dp ($b, panel $panel)", b.height >= least)
            assertTrue("$lang: « $tag » out of the panel ($b, panel $panel)", b.top >= panel.top - 1 && b.bottom <= panel.bottom + 1)
        }
    }

    @Test
    @Config(qualifiers = "w392dp-h852dp-port-hdpi")
    fun portugueseOnAPhone() = endButtonsWhole("techno", Lang.PT_BR)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi")
    fun frenchOnPhone360() = endButtonsWhole("techno", Lang.FR)
}
