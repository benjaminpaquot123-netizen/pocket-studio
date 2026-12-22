package com.pocketstudio.app.audit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.record.NoteTakeUi
import com.pocketstudio.app.record.RecordBar
import com.pocketstudio.app.record.RecordBarActions
import com.pocketstudio.app.record.RecordBarUi
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Searcher round 18, zone « langues »: the count-in bar alone on a small phone (all the height it wants), in French with
 * Android's « large text » (130 %). Red on the frozen commit 3d7ac8d15.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class Cherche18LanguesDecompteTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theCountInBarIsWhole_frenchLargeText() {
        RuntimeEnvironment.setFontScale(1.3f)
        var density = 1f
        compose.setContent {
            density = LocalContext.current.resources.displayMetrics.density
            PocketStudioTheme {
                Box(Modifier.padding(12.dp)) {
                    RecordBar(RecordBarUi(NoteTakeUi(TakeSource.KEYS, TakePhase.COUNT_IN, beatsLeft = 3), "Enregistrer ma mélodie", counter = { null }), RecordBarActions())
                }
            }
        }
        compose.waitForIdle()
        val cut = LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CUT)).filterNot { "edge (" in it.detail }
        assertEquals(emptyList<String>(), cut.map { "« ${it.what} » ${it.detail}" })
    }
}
