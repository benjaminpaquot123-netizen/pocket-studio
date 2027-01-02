# FIX-PADLIVE : le robot reste coincé sur le Pad Live

Constat : BenStudio Test v19 (Xiaomi, Android 17, « Contrôler puis découvrir »). LOT-AIDE-2 rate
« padlive_title n'apparaît pas » (l'accueil encore là), puis le Pad Live s'ouvre et reste ouvert ; ensuite
une quarantaine de rouges en cascade (project_wizard, projects, part_open_0 introuvables), avec les tags du
studio lus « sous » le Pad Live.

## Cause exacte

1. Le Pad Live met plus de 3 s à s'ouvrir au premier lancement (moteur et pads chargés par
   `openPadLiveHome`). La recette attend `padlive_title` 3 s (`attenteMs`), abandonne, et sa fin
   (`auStudio`) touche « Continuer » sur l'accueil. Le Pad Live arrive juste après, par-dessus le studio.
2. Le Pad Live est dessiné dans la même fenêtre que le studio (`AppRoot`, Box `zIndex 3f`). Le studio ne
   cache sa sémantique que derrière l'accueil ou la bienvenue (`studioCovered`), pas derrière le Pad Live :
   ses tags (`space_bar`, `tab_Mix`, `top_projects`…) restent dans l'arbre. `InAppDriver` les lit comme
   visibles, et son garde-fou « touché sous une autre fenêtre » ne voit que les autres fenêtres.
3. La remise d'avant chaque test ne joue qu'après un échec, et elle se croit au studio dès qu'elle lit
   `space_bar` : elle ne ferme jamais le Pad Live. Le test suivant touche des tags que personne ne reçoit.
4. Rien ne casse la cascade : la même cible introuvable test après test ne déclenche pas de vraie remise à zéro.

## Correction

- `InAppDriver` : quand un écran plein (`padlive`) est dans une fenêtre, les nœuds de cette fenêtre hors de cet
  écran ne sont plus lus (comme pour un doigt).
- `Remise.avantEtape` : avant **chaque** test (raté ou non), un écran plein laissé ouvert (Pad Live) est fermé
  (« ← » puis « retour ») ; après trois tests ratés de suite sur la même cible, remise à zéro complète
  (« retour » jusqu'à l'accueil, puis le studio).
- Recettes : `vu=tag@ms` attend plus longtemps ; LOT-AIDE-2 et L22 attendent le Pad Live 30 s et le referment
  à la fin ; la fin de toute recette ferme un Pad Live encore ouvert.

## Tests

- `FixPadLiveTest` (faux téléphone : Pad Live en retard, studio lu dessous) : rouge avant, vert après.
- `InAppDriverTest.theStudioUnderPadLiveIsNotReadAsOnScreen` (Robolectric) : rouge avant, vert après.
- Non joué sur appareil.

## Relecture neuve

- Après un Pad Live refermé par le robot (même après un succès), on revient au studio : sa flèche mène à l'accueil.
- Une seule remise à zéro par cascade ; les cibles se lisent seulement dans les messages d'échec connus.
- Tests ajoutés : `aLatePadLiveClosedByTheRobotLeavesTheStudioInFront`, `aCascadeResetsOnlyOnce`.
- Reste (non bloquant) : le faux téléphone ne passe pas par le filtre d'`InAppDriver` (couvert à part par
  `InAppDriverTest`).
- Non joué sur appareil.
