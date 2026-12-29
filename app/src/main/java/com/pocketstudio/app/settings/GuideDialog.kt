package com.pocketstudio.app.settings

import com.pocketstudio.ui.pressScale
import com.pocketstudio.ui.ScaledDialog

import com.pocketstudio.model.i18n.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.pocketstudio.ui.Neon

/** One page of the first-steps guide. */
class GuidePage(val title: String, val lines: List<String>)

/** The first-steps guide, in the interface's language. */
val GUIDE_PAGES: List<GuidePage> get() = listOf(
    GuidePage(
        tr("Bienvenue dans BenStudio"),
        listOf(
            tr("Fais de la musique avec ton appareil : des rythmes, une basse Acid 303, un synthé, et même le remix de tes morceaux préférés."),
            tr("Tout est sauvegardé tout seul, à chaque geste."),
        ),
    ),
    GuidePage(
        tr("Les commandes du morceau"),
        listOf(
            tr("📁 Le nom du morceau : touche-le pour ouvrir, créer ou partager tes morceaux."),
            tr("↶ ↷ Annuler et rétablir, juste au-dessus des onglets ; écran couché ou tablette : tout en haut. On peut toujours revenir en arrière."),
            tr("● Enregistrer : ce que tu joues (clavier, pads, clavier MIDI) s'écrit en rythme."),
            tr("« ▶ le morceau », à côté de ↶ ↷, joue tout le morceau. « ▶ cette partie », tout en haut, joue en boucle la partie ouverte."),
            tr("Touche le tempo pour le changer, garde le doigt sur le nom du morceau pour le renommer."),
        ),
    ),
    GuidePage(
        tr("Les espaces"),
        listOf(
            tr("En bas de l'écran, ou à gauche quand l'écran est couché :"),
            tr("Structure : les parties du morceau sur la ligne du temps ; deux touches sur un bloc l'ouvrent."),
            tr("Sons : la batterie, l'Acid 303, la voix et chaque piste d'instrument, en puces en haut."),
            tr("Mix : les volumes côte à côte, les effets, les courbes et le partage."),
            tr("Live : jouer les parties en direct, avec les pads et les effets."),
            tr("Plus : tes morceaux, l'aide, les réglages, le clavier MIDI."),
            tr("Le Mode simple (Réglages) n'en garde que cinq : Mon morceau, Rythme, Clavier, Mix, Partager."),
        ),
    ),
    GuidePage(
        tr("Trois gestes à connaître"),
        listOf(
            tr("Appui long sur un pas ou une note : plus fort ou plus doux."),
            tr("Sur un potard : glisse vers le haut ou le bas ; deux touchers le remettent à zéro."),
            tr("Une erreur ? ↶ répare tout, autant de fois que tu veux."),
        ),
    ),
    GuidePage(
        tr("Et ensuite ?"),
        listOf(
            tr("Pour commencer : touche ▶, puis les pads dans Sons › Batterie."),
            tr("Pour partager : ⤴, juste au-dessus des onglets ; écran couché ou tablette : tout en haut."),
            tr("Cette visite se retrouve dans Plus › Aide."),
        ),
    ),
)

/**
 * Audit (textes): the first steps of the Mode simple, which has neither Structure, Sons nor
 * Plus: the same pages with its five tabs (SimpleTab, Mix included: T17-116) and its ⋮ menu.
 */
val GUIDE_PAGES_SIMPLE: List<GuidePage> get() = GUIDE_PAGES.let { full ->
    listOf(
        full[0], full[1],
        GuidePage(
            tr("Les espaces"),
            listOf(
                tr("En bas de l'écran, ou à gauche quand l'écran est couché :"),
                tr("Mon morceau : les parties du morceau, dans l'ordre ; touche-en une pour l'ouvrir."),
                tr("Rythme : la batterie, case par case."),
                tr("Clavier : joue et enregistre ta mélodie, toujours dans la gamme."),
                tr("Mix, pour régler le volume de chaque piste."),
                tr("Partager : vérifier le morceau, puis le partager en fichier ou en vidéo."),
                tr("⋮, juste au-dessus des onglets (tout en haut si l'écran est couché) : tes morceaux, le Live, le Remix, les réglages et l'aide."),
            ),
        ),
        full[3],
        GuidePage(
            tr("Et ensuite ?"),
            listOf(
                tr("Pour commencer : touche ▶, puis les cases dans Rythme."),
                tr("Pour partager : l'onglet Partager."),
                tr("Cette visite se retrouve dans ⋮ › Aide."),
            ),
        ),
    )
}

/** The first steps of the Mode simple ([simple]) or of the full app. */
fun guidePages(simple: Boolean): List<GuidePage> = if (simple) GUIDE_PAGES_SIMPLE else GUIDE_PAGES

/** A guide of a few [pages] (the first steps by default), "Passer" at any time, [done] on the last page ([onDone], closing by default). */
@Composable
fun GuideDialog(onClose: () -> Unit, pages: List<GuidePage> = GUIDE_PAGES, tag: String = "guide", done: String = tr("C'est parti !"), onDone: () -> Unit = onClose) {
    var page by rememberSaveable(tag) { mutableIntStateOf(0) }
    val p = pages[page.coerceIn(0, pages.lastIndex)]
    val last = page >= pages.lastIndex
    // A tap beside it does not close it for good (Retour does); its text scrolls, its buttons stay.
    ScaledDialog(onDismissRequest = onClose, properties = androidx.compose.ui.window.DialogProperties(dismissOnClickOutside = false)) {
        Card(colors = CardDefaults.cardColors(containerColor = Neon.Surface), shape = RoundedCornerShape(14.dp), modifier = Modifier.testTag(tag)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(p.title, style = MaterialTheme.typography.titleLarge, color = Neon.Cyan)
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(androidx.compose.foundation.rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    p.lines.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                    pages.indices.forEach { i ->
                        Box(Modifier.size(8.dp).clip(CircleShape).background(if (i == page) Neon.Cyan else Neon.Outline))
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    // The last page has nothing left to skip: no empty button (TalkBack read « Bouton »).
                    if (!last) TextButton(onClick = onClose, modifier = Modifier.testTag("guide_skip")) { Text(tr("Passer")) }
                    Box(Modifier.weight(1f))
                    if (page > 0) TextButton(onClick = { page-- }) { Text(tr("Retour")) }
                    Button(onClick = { if (last) onDone() else page++ }, modifier = Modifier.pressScale().testTag("guide_next")) {
                        Text(if (last) done else tr("Suivant"))
                    }
                }
            }
        }
    }
}
