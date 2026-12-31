package com.pocketstudio.bentest

import android.app.Activity
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme

/**
 * C2-D6 (v23): « Partie x/y · Test n / total », the whole run's place, always in sight. Over the studio it is a
 * view added to the studio's own window ([attacher], as [Banniere]: no permission), drawn only in the status
 * bar's band, where the robot never touches; it takes no touch (they reach the studio) and its words are hidden
 * from the robot's eyes (it reads the studio's screen, not the pill). On the controls screen it is [Vue] itself.
 */
object Pastille {
    /** Test [numero] of [total], cut in parts of [partie] tests; null when nothing is counted. */
    fun texte(numero: Int, total: Int, partie: Int = Robot.PARTIE): String? {
        if (numero <= 0 || total <= 0) return null
        val p = if (partie > 0) partie else total
        return "Partie ${(numero - 1) / p + 1}/${(total + p - 1) / p} · Test $numero / $total"
    }

    /** The checklist's control [n] (from 1) of part [index] (from 0), the parts' sizes [tailles]: numbered over all of them. */
    fun recette(index: Int, tailles: List<Int>, n: Int): String =
        "Partie ${index + 1}/${tailles.size} · Test ${tailles.take(index).sum() + n} / ${tailles.sum()}"

    /** What the robot's run shows: only while it works and counts; only « Tout tester » is cut in parts. */
    fun duRobot(e: Robot.Etat): String? = when {
        !e.running -> null
        // Lot BENTEST-NEUF: a pack is the « part ».
        e.paquet != null -> if (e.numero > 0 && e.total > 0) "Paquet ${e.paquet} · Test ${e.numero} / ${e.total}" else null
        else -> texte(e.numero, e.total, if (e.passage == Robot.TOUT) Robot.PARTIE else 0)
    }

    /** [activity]'s window gets the pill (once), at the top, in the status bar's band. */
    fun attacher(activity: Activity) {
        val root = activity.findViewById<ViewGroup>(android.R.id.content) ?: return
        if (root.findViewWithTag<android.view.View>(VUE_TAG) != null) return
        val view = ComposeView(activity).apply {
            tag = VUE_TAG
            setContent { PocketStudioTheme { SurLeStudio() } }
        }
        root.addView(view, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP))
    }

    const val VUE_TAG = "bentest_pastille_vue"
    const val TAG = "bentest_pastille"

    @Composable
    private fun SurLeStudio() {
        val etat by Robot.etat.collectAsStateWithLifecycle()
        val t = duRobot(etat) ?: return
        // The status bar's band only: the studio's own bars and buttons start below it.
        Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars), contentAlignment = Alignment.Center) { Vue(t) }
    }

    /** The pill: small, dark, readable; its words are not in the semantics (the robot looks for the studio's). */
    @Composable
    fun Vue(texte: String, modifier: Modifier = Modifier) {
        Text(
            texte, color = Neon.TextPrimary, fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1,
            modifier = modifier.background(Neon.Surface.copy(alpha = 0.92f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 2.dp)
                .clearAndSetSemantics { testTag = TAG },
        )
    }
}
