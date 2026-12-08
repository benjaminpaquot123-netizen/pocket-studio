package com.pocketstudio.app.mixer

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class F13CurveScrollTest {
    @get:Rule
    val compose = createComposeRule()

    private val cutoff = AutoTarget(AutoTarget.VOLUME, 5)
    private val lanes = mutableStateOf(listOf<AutomationLane>())
    private lateinit var scroll: ScrollState

    private fun card(mode: Int, rtl: Boolean = false) {
        lanes.value = listOf(AutomationLane(cutoff, mode = mode))
        compose.setContent {
            scroll = rememberScrollState()
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides
                    if (rtl) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr,
            ) {
            PocketStudioTheme {
                Column(Modifier.height(640.dp).verticalScroll(scroll)) {
                    Spacer(Modifier.height(120.dp))
                    AutomationCard(
                        AutomationUi(lanes.value, 16, songBars = 32, stepsPerBar = 16), List(16) { Channel() }, emptyList(),
                        AutomationActions(
                            setPoint = { i, u, v -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) l.withPoint(u, v, 0) else l } },
                            setSongPoint = { i, u, v -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) l.withSongPoint(u, v) else l } },
                            edit = { i, _, t -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) t(l, Project()) else l } },
                        ),
                    )
                    Spacer(Modifier.height(900.dp))
                }
            }
            }
        }
        compose.waitForIdle()
    }

    private fun drawn() = lanes.value[0].let { if (it.mode == AutomationLane.SONG) it.songValues.count { v -> v != null } else it.valuesFor(0).count { v -> v != null } }

    /**
     * F13, CMA-49 (tour-5 lotF/b #44, on « 18,0 kHz »: « le glissé a redessiné la courbe au lieu de défiler »):
     * a slide straight up from the value scale scrolls the page and leaves the curve as it was.
     */
    private fun slideUpOnTheScale(mode: Int) {
        card(mode)
        compose.onNodeWithTag(if (mode == AutomationLane.SONG) "song_lane_${cutoff.pack()}" else "lane_${cutoff.pack()}").performScrollTo()
        val before = scroll.value
        compose.onNodeWithTag("auto_scale_${cutoff.pack()}").performTouchInput {
            val from = Offset(width * 0.5f, height * 0.9f)
            swipe(from, from - Offset(0f, 120f * density), durationMillis = 300)
        }
        compose.waitForIdle()
        assertEquals("the slide up the scale drew the curve", 0, drawn())
        assertTrue("the page did not scroll: ${scroll.value} vs $before", scroll.value > before)
    }

    @Test
    fun aSlideUpTheScaleOfAPartCurveScrollsThePage() = slideUpOnTheScale(AutomationLane.PER_SCENE)

    @Test
    fun aSlideUpTheScaleOfASongCurveScrollsThePage() = slideUpOnTheScale(AutomationLane.SONG)
}
