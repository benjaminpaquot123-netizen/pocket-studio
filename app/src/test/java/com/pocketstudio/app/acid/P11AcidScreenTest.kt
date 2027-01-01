package com.pocketstudio.app.acid

import android.graphics.Bitmap
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.learn.LocalSpots
import com.pocketstudio.app.learn.SpotRegistry
import com.pocketstudio.app.tuto.TutoAcidLine
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.AcidStep
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot P-11: what the 303's screen says and shows. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-xhdpi")
class P11AcidScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val spots = SpotRegistry()
    private var acid by mutableStateOf(AcidPattern(length = 16))

    @After
    fun clean() {
        TutoHints.active = false
        TutoHints.acid = null
        TutoAcidLine.write = null
        TutoAcidLine.erase = emptySet()
    }

    private fun idle(ms: Long) = repeat((ms / 40).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(40)); compose.mainClock.advanceTimeBy(40); compose.waitForIdle()
    }

    private fun show(simple: Boolean = false, playing: Boolean = false, recording: Boolean = false, selected: Int = 0, stepsPerBar: Int = 16) {
        compose.setContent {
            CompositionLocalProvider(LocalSpots provides spots) { PocketStudioTheme {
                AcidScreen(
                    acid, playing = playing, currentStep = -1, selected = selected, stepsPerBar = stepsPerBar, recording = recording, simple = simple,
                    actions = AcidActions(setSound = { i, v -> acid = acid.copy(sound = acid.sound.with(i, v)) }),
                )
            } }
        }
        idle(300)
    }

    private fun nodes(): List<SemanticsNode> {
        fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap(::all)
        return all(compose.onRoot(useUnmergedTree = true).fetchSemanticsNode())
    }

    private fun texts(): List<String> = nodes().flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }
    private fun under(tag: String): List<String> {
        fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap(::all)
        return all(compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()).flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }
    }
    private fun says(words: String) = texts().any { words in it }

    /** V2-174: « Je lis sous les cases ce que veulent dire « ↑ » et « ↑↑ ». » */
    @Test
    fun theArrowsAreExplainedInTheSimpleMode() {
        show(simple = true)
        assertTrue("« ↑ » and « ↑↑ » are not explained: ${texts().filter { "case" in it }}", says("↑ = ") && says("↑↑ = ") && says("↓ = "))
    }

    /** V2-174, outside the Mode simple. */
    @Test
    fun theDoubleArrowIsExplainedToo() {
        show()
        assertTrue("« ↑↑ » is not explained", says("↑ = ") && says("↑↑ = "))
    }

    private fun nodes(tag: String) = nodes().any { it.config.getOrNull(SemanticsProperties.TestTag) == tag }

    private fun distance(a: Int, b: Int) = listOf(16, 8, 0).sumOf { kotlin.math.abs(((a shr it) and 255) - ((b shr it) and 255)) }
}
