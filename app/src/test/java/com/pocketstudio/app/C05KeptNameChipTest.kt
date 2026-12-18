package com.pocketstudio.app

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.instrumentTracks
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** DIALOG-82: a sound kept under a name of its own shows that name on its track's chip. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C05KeptNameChipTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun done() = h.finish()

    private fun idle(ms: Long = 300) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
        compose.mainClock.advanceTimeBy(ms)
        compose.waitForIdle()
    }

    private fun chipWords(id: Int): String =
        compose.onNodeWithTag("track_$id").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text }

    @Test
    fun aKeptSoundsNameShowsOnItsChip() {
        h.start()
        val vm = h.vm
        val t = vm.project.value.instrumentTracks.first { it.name == "Basse" }
        if (t.engine == InstrumentTrack.ENGINE_PLAITS) vm.keepPlaitsSound(t.id, "Ma grosse basse") else vm.keepSynthSound(t.id, "Ma grosse basse")
        idle()
        assertEquals("kept", "Ma grosse basse", vm.keptSynthName(t.id) ?: vm.keptPlaitsName(t.id))
        compose.onNodeWithTag("tab_Sons").performClick()
        idle()
        val words = chipWords(t.id)
        assertTrue("chip: $words", words.contains("Ma grosse basse"))
    }
}
