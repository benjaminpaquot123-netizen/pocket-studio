# Lot RETOUR-V18 : note de suivi (2026-12-04, branche eq/retour-v18)

Source : rapport BenStudio Test v18 (`docs/rapports/v18/rapport.md`, lignes 31 et 35 ; F131 rouge sur le téléphone).

| Défaut | État | Correction | Preuve (rouge puis vert) |
|---|---|---|---|
| R1 F131 : un Retour ferme d'abord la feuille du tempo | tenté (vert en test) | `ui/TempoSheet.kt` : un `BackHandler` dans la feuille. Il est enregistré après celui de la timeline (`AppRoot`, `showTimeline && !showLive`), donc il passe en premier : la feuille se ferme, rien d'autre. Le second Retour fait le geste habituel. `AppRoot.kt` n'a pas été touché. | `T/ui/TempoSheetBackFirstTest` : rouge 7336793a (« one Retour left the tempo sheet on screen »), vert a74e412c. `Tour10CoquilleBackTest` et `TempoSheetNarrowWholeTest` restent verts. |
| R2 MISC-23 : « pas de Recette en Simple » mesure vraiment | tenté (vert en test) | Cause : avec ↶ au pouce, « Plus » quitte la barre du haut (`top_more`) pour la barre du pouce (`thumb_more`). La recette cherche `tab_Plus`, `top_more` puis `thumb_more` (`ScenariosTour10.kt`, constante `PLUS`). | `T/bentest/Tour10BenTestTest.misc23OpensSimplesPlusThroughTheThumbBarAndMeasures` : rouge 0e956c63 (« non mesuré : ni tab_Plus ni top_more à l'écran »), vert c7b58acd. Recette absente = vert, présente = rouge, `thumb_more` touché. |
| R3 mo5 : « partout Partager » trouve le vrai bouton | tenté (vert en test) | Même cause (`thumb_share`). La constante `PARTAGER` = `unde=top_share,thumb_share` est utilisée par les 7 recettes Partager de `ScenariosTour10.kt` (mo5, curieux_partager_ferme, motive_grand_partage, moyen_retour_partage, moyen_mots_partage, confirme_partage_jouer, pro_retour_chaine), par P-g15 (`ScenariosV15.kt`) et par l'étape Partager de `ToutTester.kt`. | `Tour10BenTestTest.mo5FindsTheRealShareButtonAndReadsTheWords` : rouge 0e956c63 (« « top_share » introuvable »), vert c7b58acd. Le mot est vérifié (« Renvoyer l'export » = rouge), et plus aucune recette ne touche `top_share` ni `top_more` seul. |
| R4 non mesuré ≠ « réussie » | **bloqué** | La colonne « ✅ réussie » et le verdict « N réussies » viennent de `Rapport.kt` (`bilan`, `markdown`, `ENDS` privé), hors de la liste. Dans `Carnet.kt`, une nouvelle fin d'étape rendrait l'étape inachevée pour `Passage.recover` (rejouée), et une fin ECHEC la compterait « ratée ». Il faut ouvrir `Rapport.kt` : quand le dernier feu de l'étape est GRIS, écrire « ⚪ non concluant » et la sortir des réussies. | — |
| R5 un test ciblé par défaut | fait | R1 : `TempoSheetBackFirstTest`. R2 et R3 : rejoués par les tests unitaires de BenStudio Test. | Toute la suite `com.pocketstudio.bentest.*` est verte (33 classes, 0 échec). |

## À savoir pour le chef
- **MISC-23 contre G15** : en Simple, la page Plus montre Recette (`AppSpaces.simplePlusEntries`, voulu par DECISIONS 2026-11-11 G15, et EN-COURS dit « G15, reste tel quel »). Maintenant que le contrôle mesure, MISC-23 sera **rouge** sur le téléphone. Il faut trancher : retirer Recette du Simple, ou changer la phrase de MISC-23.
- **Autres feuilles au-dessus de la timeline** : le robot envoie Retour au dispatcher de l'activité (`Robot.retour`), pas à la fenêtre de la feuille. Toute feuille sans son propre `BackHandler` (ShareSheet, PartSheet, TrackSheet, SongVersionsSheet, etc.) a donc le même défaut que F131. C'est le cas de `moyen_retour_partage` et `pro_retour_chaine` (Partager puis Retour). La règle « partout » se fait en un seul endroit, `ui-components/Windows.kt` (`ScaledBottomSheet`), ou bien dans `AppRoot` (le `BackHandler` de la timeline, hors `backOn`). Les deux sont hors de la liste.
- Captures : aucun écran n'a changé visuellement (un `BackHandler` sans rendu, des recettes du robot). Il n'y a donc pas de capture à refaire.

## Constat et relecture
- Self-test `scripts/bench/selftest.sh` vert sur c7b58acd + note : 382 verts, 0 rouge, 0 en quarantaine.
- Relecture neuve (sous-agent) : rien de grave. Points mineurs, laissés tels quels :
  - le `BackHandler` de la feuille reste actif pendant qu'elle glisse vers le bas : un second Retour rappelle `onClose`, qui se contente de passer un drapeau à faux, donc sans effet (ça se rangerait avec `enabled = state.targetValue != Hidden`) ;
  - après une rotation, l'ordre des `BackHandler` n'a pas été vérifié pour les appels `UnderTopBar` de la timeline (`AppRoot` 2882 et 2922) ;
  - `Scenarios.aide()` touche encore `tab_Plus` directement (il est hors du diff, ça marche tant que `tab_Plus` est là en Pro).
