package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.app.tuto.TutoTestHooks
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot BARRE-1, LP-77: Plus › Aide › « Ouvrir le Guide de mon morceau » shows the Guide's text (a card to read under
 * its bar), not only a tab change or the panel still reading the song.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class Barre1GuideTextTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    private val ears = object : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean = true
        override fun stop() = Unit
    }

    @After
    fun back() {
        TutoTestHooks.kitOffer = true
        TutoTestHooks.player = null
        h.finish()
    }

    private fun guideTextShows(simple: Boolean, tuto: Boolean) {
        TutoTestHooks.kitOffer = false
        TutoTestHooks.player = ears
        val target = TutoTarget.of("house")!!
        h.start(simple = simple, build = {
            session.edit { target.blank() }
            if (tuto) PrefsTutoStore(h.app).save(projectId, TutoProgress("house", if (simple) TutoLevel.Facile else TutoLevel.Pro, active = true))
        })
        h.vm.guideRenderForTest = { _, _ -> FloatArray(48_000) { 0.3f * kotlin.math.sin(it * 0.05f) } to FloatArray(2) }
        shell.reached(3_000) { !h.vm.guide.ui.value.loading }
        shell.idle(600)
        shell.tap(if (simple) "thumb_more" else "tab_Plus")
        shell.tap("tool_Aide")
        shell.tap("help_steps")
        assertTrue("no Guide on screen after « Ouvrir le Guide de mon morceau »", shell.reached(5_000) { shell.has("guide_panel") })
        assertTrue("the Guide is still reading the song", shell.reached(5_000) { !shell.has("guide_loading") })
        val bar = shell.textOf("guide_bar")
        val panel = shell.textOf("guide_panel")
        val body = panel.replace(bar, "").trim()
        assertTrue("the Guide shows no text under its bar: « $panel »", body.length >= 20)
        assertFalse("the tutorial's panel still covers the Guide", shell.has("tuto_panel"))
    }

    @Test fun inSimpleTheGuideShowsItsText() = guideTextShows(simple = true, tuto = false)

    @Test fun inProTheGuideShowsItsText() = guideTextShows(simple = false, tuto = false)

    @Test fun duringATutorialTheGuideShowsItsText() = guideTextShows(simple = true, tuto = true)
}
