package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-24, V2-354: « Guide ouvert, je vois « Fichier son » en entier et je peux le toucher. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P24GuideOuvertTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() = h.finish()

    private fun wholeAboveTheGuide(simple: Boolean, scale: Float) {
        h.start(simple = simple, scale = scale, lang = Lang.FR)
        h.awaitGuide()
        assertTrue("the Guide has read the song", shell.reached { !h.vm.guide.ui.value.loading })
        if (simple) shell.tap("tab_simple_Rythme")
        shell.tap("top_record")
        shell.tap("record_choice_mic")
        if (shell.has("record_place_go")) shell.tap("record_place_go")
        shell.idle(600)
        // The take asked for may have started (or said why not): over, the page is as one finds it.
        h.vm.cancelAudioRecording()
        h.vm.dismissNotice()
        shell.idle(600)
        if (!shell.has("audio_import_0")) h.vm.addAudioTrack()
        shell.idle(600)
        if (shell.has("guide_bar")) shell.tap("guide_bar")
        shell.idle(600)
        assertTrue("the Guide is on screen", shell.has("guide_bar") || shell.has("guide_panel"))
        compose.onNodeWithTag("audio_import_0").performScrollTo().assertIsEnabled().assertHasClickAction()
        shell.idle(600)
        val n = compose.onNodeWithTag("audio_import_0").fetchSemanticsNode()
        val whole = Tour6Shell.whole(n)
        val guide: Rect = listOfNotNull(shell.bounds("guide_panel") ?: shell.bounds("guide_bar"), shell.bounds("thumb_bar")).minBy { it.top }
        println("P24 guide simple=$simple x$scale: « Fichier son » $whole seen ${n.boundsInRoot}, Guide $guide")
        assertTrue("« Fichier son » shows ${n.boundsInRoot.height} px of ${whole.height}", n.boundsInRoot.height >= whole.height - 1f && whole.height > 40f)
        assertTrue("« Fichier son » $whole, the Guide $guide", whole.bottom <= guide.top + 1f || whole.top >= guide.bottom - 1f)
    }

    @Test fun inSimple() = wholeAboveTheGuide(true, 1f)
    @Test fun inSimpleAt130() = wholeAboveTheGuide(true, 1.3f)
}
