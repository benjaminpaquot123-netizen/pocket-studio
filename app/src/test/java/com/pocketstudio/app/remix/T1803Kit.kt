package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import kotlin.coroutines.EmptyCoroutineContext

/** Lot T18-03: the cut screen on the room a short phone leaves it under the app's bars, and what is seen of it. */
internal object T1803Kit {
    /** The rooms of a short phone, « width x height x text »: 130 % and very large, as docs/audits/ultra/t18-03-rapport.md says. */
    val ROOMS = listOf(Triple(360, 450, 1.3f), Triple(411, 450, 1.3f), Triple(360, 430, 2f), Triple(411, 430, 2f))

    @Composable
    fun Screen(actions: StemBoardActions, model: CutModel, heightDp: Int, scale: Float, widthDp: Int) {
        val d = LocalDensity.current
        val ui = StemBoardUi(
            model.setId, "Chanson A", model.frames, 120.0, 0.0,
            StemPeakSource { StemPeaks.of(model.frames, 1) { _, n -> FloatArray(n) { 0.3f } } }, peaksContext = EmptyCoroutineContext,
        )
        CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
            PocketStudioTheme {
                Box(Modifier.size(widthDp.dp, heightDp.dp).testTag("frame")) { CutScreen(ui, actions, onClose = {}, model = model) }
            }
        }
    }

    /** What is wrong with the node tagged [tag] as the screen stands, null when it is wholly in view: no scroll is made. */
    fun hidden(compose: ComposeContentTestRule, tag: String): String? {
        val n = compose.onAllNodes(SemanticsMatcher(tag) { it.config.getOrNull(SemanticsProperties.TestTag) == tag }, useUnmergedTree = true)
            .fetchSemanticsNodes().firstOrNull() ?: return "$tag is not there"
        val b = n.boundsInRoot
        return if (b.width >= n.size.width - 1f && b.height >= n.size.height - 1f && n.size.height > 0) null
        else "$tag shows ${b.width} x ${b.height} of ${n.size}"
    }
}
