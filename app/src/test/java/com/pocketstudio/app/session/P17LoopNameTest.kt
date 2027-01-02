package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-17, V2-397: « Chaque bouton « Boucle » a un nom qui dit ce qu'il boucle. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P17LoopNameTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val p = Project(drums = DrumPattern(steps = 16).toggle(0, 0), song = listOf(SongPart(0, 4), SongPart(1, 4))).let { it.copySceneTo(1).copy(song = it.song) }.sanitized()

    private fun name(loop: IntRange?): String {
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(p, timelineRows(p), loop = loop), TimelineActions(), barDp = 40.dp) } }
        val node = compose.onNodeWithTag("timeline_loop").fetchSemanticsNode().config
        return node.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString(" ")
    }

    @Test
    fun offItSaysItLoopsAPart() = assertEquals("Boucler une partie du morceau", name(null))

    @Test
    fun onItSaysWhichPartItLoops() = assertEquals("Boucle sur " + partSaid(p, 1), name(1..1))

    @Test
    fun onItSaysWhichPartsItLoops() = assertEquals("Boucle de ${partSaid(p, 0)} à ${partSaid(p, 1)}", name(0..1))
}
