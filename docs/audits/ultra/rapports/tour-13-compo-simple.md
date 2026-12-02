# Tour 13 : compositeur simple, vague 2 (Dubstep 3 min)

**Code testé : eb0e3a25b.** Le siège a joué la tête 34f31469, qui est le commit des sièges posé sur eb0e3a25b (aucun changement de l'appli).
Siège : débutant motivé, Mode simple, français. Traces : `docs/audits/ultra/sieges/tour-13-compo-simple/lotA/a/`. Self-test du banc : 320 verts, 0 rouge, 104 sautés.

## Déroulé
Le siège est parti de zéro et a fait un Dubstep de 104 mesures à 140 BPM, soit environ 2 min 58 s, en 123 gestes. Premier son au geste 10, premier partage au geste 122, un seul retour en arrière.
La forme jouée, dans l'ordre : Intro 2 (8 mesures), Intro (8), Montée (4), Montée 2 (4), Drop (8), Drop 2 (8), Couplet (16), Montée (4), Montée 2 (4), Drop 3 (16 + 8), Intro (8), Fin (8, énergie 2, fondu).
Il a écouté chaque partie (▶ « cette partie »), réglé un mix simple, enregistré, rouvert le projet puis exporté en WAV.
Ses trois promesses sont tenues :
- t13-Aa-1 : « 2:58 » à l'écran 117, WAV de 178,3 s ;
- t13-Aa-2 : projet rouvert identique (écran 121) ;
- t13-Aa-3 : fichier présent dans Musique/BenStudio (écran 127).

## Oracle
| Critère | Résultat |
|---|---|
| Export de 3 min ± 10 s | ✓ 178,3 s |
| Projet rouvert identique | ✓ (project.json avant et après ne diffèrent que par la clé `guide`) |
| Écoute en direct sans silence, saut, craquement ni saturation imprévus | ✓ 0 alerte sur 185 s, mais voir « Limites du banc » : seules les 65 premières secondes suivent vraiment la forme |
| Crête | ✓ −1,19 dBTP, aucune saturation |

## Limites du banc
1. **L'export du siège n'est pas le morceau.** Sa durée est juste (178,3 s), mais le WAV est un son de remplacement (≈ 393 Hz, niveau constant). Le vrai son vient de `scripts/real-projects.sh` sur une copie du projet.
2. **L'écoute en direct ne suit la forme que sur 65 s.** `real-projects.sh` fixe le direct à 60 s et ne prépare les changements de partie que jusque-là. `ps_live --seconds 185` sur le même `.pslive` donne 0 alerte (CPU p99 27 %, aucune allocation), mais les changements s'arrêtent à 8 vers 65 s et la scène boucle ensuite. Le morceau complet n'est donc écouté en vrai que par le rendu hors ligne (même moteur, mêmes commandes).
3. **Écran blanc pendant l'export** (geste 126, route `dialogue:?`), et un chevauchement signalé sur le voile de la fiche (geste 37). Ce sont des incidents du banc, pas des défauts retenus.

## Connus (revu, toujours là)
Revus, toujours là : pas de durée 3 min au départ, Dubstep caché, pas de Couplet, morceau trop découpé, fiche qui bouge, Toutes les 4, Retirer, nombre de parties, ▶ 8 mesures.

## Défauts nouveaux
0 bloquant, 0 grave, 2 gênes.

### N1 (gêne, texte faux) : deux nombres de parties différents
- **Constat :** Mes projets affiche « 24 parties », Partager affiche « 9 parties (avec les reprises : 24) » pour le même morceau (geste 116, écran 117, revu à l'écran 122).
- **Acceptation :** « Mes projets et Partager disent le même nombre de parties pour un même morceau. »
- **Rejeu :** Mode simple, faire un morceau qui reprend des parties (Intro, Montée…), ouvrir Mes projets, lire la carte, puis ouvrir Partager.
- **Capture :** `sieges/tour-13-compo-simple/lotA/a/screen-117.png` (Mes projets) ; `screen-122.png` (Partager).
- **Fichiers probables :** `A/projects/ProjectsScreen.kt` (carte de Mes projets), `A/projects/ProjectsViewModel.kt`, `A/export/ShareSongUi.kt`.

### N2 (gêne, sans aide) : pas de preuve que le fichier est fait
- **Constat :** après Partager → WAV, l'écran ne montre rien qui dise que le fichier existe ni où il est (geste 123, écran 128). Le siège a dû aller le chercher dans Musique/BenStudio pour tenir sa promesse t13-Aa-3.
- **Acceptation :** « Après l'export, je vois sans chercher que mon fichier est prêt, son nom et le dossier où il est. »
- **Rejeu :** Mode simple, ouvrir un morceau, Partager, choisir WAV, attendre la fin.
- **Capture :** `sieges/tour-13-compo-simple/lotA/a/screen-128.png`.
- **Fichiers probables :** `A/export/ShareSheet.kt`, `A/export/ExportService.kt`.

## Hésitations
- Écran 126 : écran blanc pendant l'export (incident du banc, voir plus haut).
- Écran 105 : ▶ « le morceau » repart de la position courante, pas du début.
- Écran 109 : ▶ « cette partie » boucle, sans le dire.

## Audio (vrai rendu, même moteur que le téléphone)
- **Mesures :** 178,3 s ; −10,2 LUFS intégré ; crête vraie −1,19 dBTP ; plage dynamique (LRA) 7,7 LU ; corrélation 0,58 (la mono perd 1,4 dB).
- **Courbe court terme (LUFS) :** intro −12 à −10 ; Montée qui part de −24 vers 28 s et remonte jusqu'à −12,5 ; Drop −8 ; Couplet −13 ; seconde Montée de −24 à −12 ; Drop 3 −8,3 à −8,7 de 112 à 160 s ; fin en fondu de 163 à 168 s puis silence jusqu'à 178 s.
- **Avis à l'oreille (d'après les mesures) :** la forme s'entend bien. Les montées creusent puis remontent, les drops tapent fort (−8) et le couplet laisse respirer (5 dB plus bas). Le mix est équilibré, sans saturation.
- **Deux réserves :**
  - Le Drop 3 dure 24 mesures au même niveau, ce qui fait un peu long.
  - Il reste environ 10 s de silence après le fondu de fin. Ce n'est pas un défaut de lecture, mais le morceau « finit » vers 2:48.
- **Écart d'affichage :** Partager affiche « Volume : −7,5, le volume habituel de ton style », mais le rendu mesure −10,2 LUFS. Le limiteur a appliqué 8,4 dB de gain et a perdu 3 dB pour tenir la crête. À vérifier côté `A/mixer/MasterLoudness.kt` et `A/export/` : l'affichage dit-il la cible ou la mesure ?
- **MP3 :** page Artifact privée « Dubstep 3 min, vague 2 » (hors dépôt).
