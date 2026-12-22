# Lot REP-AIDE : décisions

- 2026-12-22 : T12-75, une étiquette d'aide se pose à 10 px au plus de son bouton ; quand il n'y a pas la place, elle va plus loin, au plus près possible (120 px au plus dans les tests ; 180 px avec une police à 130 %), et un trait jaune la relie à son bouton (raison : sur un écran plein, en néerlandais, tout ne tient pas collé ; retour arrière : `beside`, `further` et `links` dans `Spotlight.kt`).
- 2026-12-22 : T17-80, le cadre jaune se pose avec son étiquette : pas de place pour le mot, pas de cadre (retour arrière : `help_frame_` dans `Spotlight.kt`).
- 2026-12-22 : T17-80, une étiquette prend autant de lignes que ses mots en demandent, texte centré, jamais coupée par « … » (raison : plus étroite, elle reste à côté d'un petit bouton ; retour arrière : `maxLines` sur le `Text` de `help_label_` dans `Spotlight.kt`).
- 2026-12-22 : T12-75, les étiquettes sont placées dans six ordres au plus, la plus mal lotie servie d'abord, et le meilleur essai est gardé (raison : couché, l'étiquette du Guide prenait la seule place de « Plus » ; retour arrière : `ORDERS` à 1 dans `Spotlight.kt`).
- 2026-12-22 : T12-75, une étiquette ne se pose sur le bout d'une barre large que si rien d'autre ne va (raison : l'icône et les mots de la barre du Guide commencent là ; retour arrière : `ends` dans `Spotlight.kt`).
- 2026-12-22 : DIALOG-139 et SEA-59, l'aide « Volume visé » là où on exporte a son propre texte, qui ne cite que les cibles proposées et dit « boucle » quand on n'exporte que la boucle ; celle du Mix garde toutes les cibles (retour arrière : `exportTarget` dans `ScreenHelp.kt`).
- 2026-12-22 : REV-L1193, « Voir le réglage » devient « Ouvrir l'écran du réglage » et « Tout à zéro » devient « Tout remettre à normal » (retour arrière : `GuidePanel.kt` et `SimpleMix.kt`).
- 2026-12-22 : REV-L1193, ce bouton du Mix simple peut prendre deux lignes (raison : à une police de 200 %, il était coupé en six langues ; retour arrière : `Pill` dans `SimpleMix.kt`).
- 2026-12-22 : T17-127, l'aide du Remix cite les deux noms du bouton, celui de la chanson et celui de la bibliothèque, pris dans les textes affichés (raison : le nom change selon l'écran ; retour arrière : `Glossary.kt`).
- 2026-12-22 : L-C4, fermer une aide arrête son exemple selon ce qui joue au moment du toucher, pas au dernier dessin (retour arrière : `LocalHelpStop` dans `Help.kt`).
- 2026-12-22 : L-C11, une aide ouverte relit son texte quand le mode change (retour arrière : `LocalHelpNow` dans `Help.kt`).
- 2026-12-22 : AIDE-CRETE, la crête s'écrit « crête … dBTP » partout, « TP » disparaît (retour arrière : `loudnessDetailsText` dans `MasterLoudness.kt`).
- 2026-12-22 : T17-80, quand une étiquette n'a plus de place (police à 130 %), tout l'écran est fouillé, pour elle et pour celles qu'elle déplace (raison : le Guide perdait son étiquette ; retour arrière : `missing` dans `Spotlight.kt`).
