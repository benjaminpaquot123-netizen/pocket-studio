package com.pocketstudio.app.session

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StemClip
import com.pocketstudio.model.remixStemSpans
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-45: what the timeline draws and says (its menu, a fade, its clock, its headers). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h780dp-xxhdpi")
class C18t45TimelineLooksTest {
    @get:Rule val compose = createComposeRule()

    private val project = mutableStateOf(Project())

    private fun show(rows: (Project) -> List<TimelineRow>, songStep: () -> Int = { -1 }, fontScale: Float = 1f, playing: Boolean = false, tall: Int = 780, embedded: Boolean = true) =
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                    val p = project.value
                    Box(Modifier.height(tall.dp)) {
                        TimelineScreen(TimelineUi(p, rows(p), playing = playing, songIndex = if (playing) 0 else -1, songStep = songStep), TimelineActions(), barDp = 40.dp, embedded = embedded, expand = {})
                    }
                }
            }
        }

    private fun words(n: SemanticsNode): List<String> = n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.children.flatMap(::words)

    private fun words(tag: String): String = words(compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()).joinToString(" ")

    private fun drums(vararg parts: SongPart) = Project(tempoBpm = 120.0, drums = DrumPattern(), song = parts.toList()).sanitized()

    private val drumRow = listOf(TimelineRow(SongPart.DRUMS, "Batterie", Color.Red))

    private fun openMenu() {
        compose.onNodeWithTag("timeline_grid").performTouchInput { longClick(Offset(60f, 60f)) }
        compose.waitForIdle()
    }

    // ---- V1-047: « tous les instruments passent à la partie choisie, ou le menu annonce « batterie seule ». »

    @Test
    fun theMenuSaysOnlyThisTrackChangesPart() {
        project.value = drums(SongPart(0, 2), SongPart(0, 2))
        show({ drumRow })
        openMenu()
        val item = words("tl_scene")
        assertTrue(item, "Changer de partie…" in item && "Batterie seulement" in item)
    }

    // ---- V1-157: « « Couper la partie » est gris : une ligne dessous dit pourquoi et quoi faire. »

    private fun whyNoCut(p: Project): String {
        project.value = p
        show({ drumRow })
        openMenu()
        return words("tl_split")
    }

    @Test
    fun aPartPlayedOnceSaysWhyItIsNotCut() {
        val said = whyNoCut(drums(SongPart(0, 1), SongPart(0, 2)))
        assertTrue(said, "une seule fois" in said && "Ajoute" in said)
    }

    @Test
    fun aPartOfOneBarSaysWhyItIsNotCut() {
        val said = whyNoCut(drums(SongPart(0, 1, bars = 1), SongPart(0, 2)))
        assertTrue(said, "une mesure" in said)
    }

    @Test
    fun aFullSongSaysWhyNoPartIsCut() {
        val said = whyNoCut(drums(*Array(SongPart.MAX_PARTS) { SongPart(0, 2) }))
        assertTrue(said, "retires-en une" in said)
    }

    @Test
    fun aPartThatCutsSaysNothingMore() {
        val said = whyNoCut(drums(SongPart(0, 2), SongPart(0, 2)))
        assertTrue(said, said.startsWith("Couper la partie à la mesure") && said.trim().last().isDigit())
    }

    // ---- V1-173: « Je règle un fondu : la ligne du temps le dessine sur le bloc, au début ou à la fin. »

    private fun song(fadeIn: Double, fadeOut: Double): Project {
        val base = Remix(setId = "s", name = "Chanson", songBpm = 120.0, seconds = 64.0, placed = true)
        // Six bars and a half from the song's start (120: a bar lasts 2 s, 40 dp).
        return Project(tempoBpm = 120.0, song = listOf(SongPart(0, 8)), remix = base.withStem(1) { it.copy(clips = listOf(StemClip(0.0, 0.0, 10.0, fadeIn, fadeOut))) }).sanitized()
    }

    /** The columns (in dp) of the bass's block a change of fade draws differently. */
    private fun changed(p: Project): List<Int> {
        project.value = song(0.0, 0.0)
        show({ listOf(TimelineRow(Remix.stemKey(1), "Basse", Color.Blue, spans = it.remixStemSpans(1, 64.0))) })
        compose.waitForIdle()
        val before = compose.onNodeWithTag("timeline_grid").captureToImage().asAndroidBitmap()
        project.value = p
        compose.waitForIdle()
        val after = compose.onNodeWithTag("timeline_grid").captureToImage().asAndroidBitmap()
        assertEquals(before.width, after.width)
        val h = minOf(before.height, 56 * 3)
        return (0 until before.width).filter { x -> (0 until h).any { y -> before.getPixel(x, y) != after.getPixel(x, y) } }.map { it / 3 }.distinct()
    }

    @Test
    fun aFadeInIsDrawnAtTheStart() {
        val x = changed(song(2.0, 0.0))
        assertTrue("$x", x.isNotEmpty() && x.first() < 5 && x.last() <= 42 && x.size > 20)
    }

    @Test
    fun aFadeOutIsDrawnAtTheEnd() {
        // The block ends at 10 s: 200 dp; its fade of 2 s starts at 160.
        val x = changed(song(0.0, 2.0))
        assertTrue("$x", x.isNotEmpty() && x.first() >= 158 && x.last() in 194..202 && x.size > 20)
    }

    // ---- V1-228: « Une partie tourne en boucle : le temps affiché ne dépasse jamais la durée. »

    @Test
    fun theClockNeverPassesTheLength() {
        project.value = drums(SongPart(0, 1, bars = 1))
        val step = mutableIntStateOf(0)
        show({ drumRow }, songStep = { step.intValue }, playing = true, embedded = false)
        listOf(0, 15, 16, 20, 320).forEach { s ->
            step.intValue = s
            compose.waitForIdle()
            val said = words("timeline_clock")
            val m = Regex("(\\d+):(\\d\\d) / (\\d+):(\\d\\d)").find(said)!!.groupValues.drop(1).map { it.toInt() }
            assertTrue("$said at $s", m[0] * 60 + m[1] < m[2] * 60 + m[3])
            assertTrue("$said at $s", Regex("mes\\. 1\\.").containsMatchIn(said))
        }
    }

    // ---- V1-182: « Chanson dépliée, je reconnais chaque haut-parleur. »

    private fun speakers(scale: Float) {
        project.value = song(0.0, 0.0)
        show(::timelineRows, fontScale = scale, tall = 420)
        val rows = timelineRows(project.value)
        assertTrue("${rows.size}", rows.count { Remix.stemOfKey(it.key) != null } == 4)
        val low = rows.flatMap { r -> listOf("timeline_mute_${r.key}", "timeline_solo_${r.key}") }.mapNotNull { tag ->
            val b = runCatching { compose.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot() }.getOrNull() ?: return@mapNotNull null
            tag to (b.bottom - b.top)
        }
        assertTrue("$low", low.size >= 10)
        assertTrue("$low", low.all { it.second >= 24.dp })
    }

    @Test fun everySpeakerIsReadable() = speakers(1f)

    @Test fun everySpeakerIsReadableAt130() = speakers(1.3f)
}
