# Classement des défauts : BenStudio Test v25 + tour 12

Les mêmes défauts que `BASE.md`, rangés par priorité, puis regroupés en lots possibles (une zone = un lot, un fichier = un seul lot).

Règle de priorité : gravité d'abord (bloquant > grave > moyen > gêne), puis nombre de scénarios touchés, puis facilité (petit changement, preuve simple). Rien n'est réparé ici.

## 1. Priorités (v25)

| rang | id | gravité | catégorie | scénarios touchés | facilité | qui | pourquoi à ce rang |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | V25-01 | bloquant | robot-banc | 99 | moyenne | robot | Déjà connu, lot R. Tant qu'il reste, 99 recettes sur 112 ne disent rien : tout le reste du classement en dépend. |
| 2 | V25-02 | grave | robot-banc | 84 | facile (une ligne, `B/Carnet.kt` l. 248) | robot | Faux vert : le carnet dit « réussi » pour ce qui n'a pas été mesuré. Benjamin lit le carnet. |
| 3 | V25-03 | grave | son-moteur | 3 (2 styles) | difficile (mesurer avant de toucher) | appli | Seul défaut de son mesuré : risque de trous audio quand Structure est à l'écran pendant la lecture. |
| 4 | V25-05 | grave | tuto | 3 | moyenne | à trancher | Le texte du chapitre 2 parle d'une carte qui ne vient pas. |
| 5 | V25-06 | grave | guide | 1 | moyenne | à trancher | Étape Acid du guide jamais atteinte ; peut-être le robot. |
| 6 | V25-04 | moyen | robot-banc | 3 | facile | robot | La garde CPU transforme 3 recettes sans rapport en « échoué » ; à corriger avec V25-03 en tête pour ne pas cacher le vrai défaut. |
| 7 | V25-08 | moyen | interface-écran | 1 (chaque passage) | facile | à trancher | Deux touchers pour fermer la bienvenue. |
| 8 | V25-07 | gêne | robot-banc | 1 | facile | robot | Grande police jamais réglée. |

## 2. Lots possibles

### Lot R : robot du banc (zone `B/`, bentest) — 4 défauts

- Défauts : V25-01 (déjà ouvert au lot R), V25-02, V25-04, V25-07.
- Fichiers : `B/Remise.kt`, `B/InAppDriver.kt`, `B/RecetteReprise.kt`, `B/Carnet.kt`, `B/Garde.kt`, `B/Feux.kt`.
- Conseil : ajouter V25-02, V25-04 et V25-07 au lot R s'il est encore ouvert (mêmes fichiers bentest, un seul lot à la fois sur cette zone). Sinon, lot banc suivant.
- Test de fin : un rejeu BenStudio Test où les recettes après TUTOA-61 sont jugées, et où le compte « réussi » du carnet égale le compte « passé » du rapport.

### Lot son : charge CPU en lecture sur Structure (zone moteur `C/` + ligne du temps) — 1 défaut

- Défaut : V25-03.
- Fichiers : `C/Engine.cpp`, `C/Mixer.cpp`, `C/Effects.cpp`, `C/Sequencer.h` (à mesurer d'abord) ; `A/session/TimelineScreen.kt` si la mesure montre que le dessin de l'écran vole du temps au son.
- Première étape : `scripts/live-bench.sh` sur techno et acid_techno, avec le pire bloc et l'écart entre blocs ; rouge si pire bloc > 70 %.
- Trop petit pour un lot plein : à remplir avec les défauts son du tour 12.

### Lot tuto (zone tuto, un seul lot à la fois) — 1 défaut

- Défaut : V25-05.
- Fichiers : `A/tuto/TutoPanel.kt`, `A/tuto/TutoController.kt`.
- À remplir avec les défauts tuto du tour 12.

### Lot guide (zone guide) — 1 défaut

- Défaut : V25-06.
- Fichiers : `A/guide/GuidePanel.kt`, `A/guide/GuideViewModel.kt`, `A/guide/GuideChecks.kt`.
- À remplir avec les défauts guide du tour 12.

### Lot accueil (zone onboarding) — 1 défaut

- Défaut : V25-08.
- Fichier : `A/onboarding/Welcome.kt`.
- À joindre au lot interface-écran du tour 12 qui touche l'accueil, ou à faire en lot de fin de liste (moins de 15 défauts ouverts).

## 3. Ordre conseillé

1. Lot R (robot) : sans lui, le prochain BenStudio Test ne mesure toujours que 13 recettes sur 112.
2. Après le lot R, rejouer BenStudio Test (voir `NON-MESURES.md` § 4) avant d'ouvrir des lots appli sur la seule base v25 : 99 recettes peuvent encore révéler des défauts.
3. Lots appli dans l'ordre son, tuto, guide, accueil, remplis avec le tour 12.

## Tour 12, moitié A : priorités et lots

Source : `BASE.md` § Tour 12, moitié A (50 défauts : 0 bloquant, 0 grave, 16 moyens, 34 gênes). La moitié B n'était pas arrivée à 18:10 (heure belge) : tri fini sans elle ; ses défauts s'ajouteront aux mêmes lots.

### Priorités des moyens (les gênes suivent, rangées par lot)

| rang | id | catégorie | sièges | facilité | pourquoi |
| --- | --- | --- | --- | --- | --- |
| 1 | T12-18 | guide | 2 (Ac, Ba) | moyenne | La barre du guide cache des boutons ou la grille : touche deux langues et la police 130 %. |
| 2 | T12-01 | export | 2 (Aa, Cb) | moyenne | Quitter pendant un partage perd le partage ou ment (« Stopped » alors que ça exporte). |
| 3 | T12-09 | tuto | 1 (Ca) | facile | Le tuto se tait après une étape : il faut deviner la suite. |
| 4 | T12-10 | tuto | 1 (Ca) | moyenne | 15 gestes en plus pour les notes douces. |
| 5 | T12-06 | tuto | 1 (Ab) | facile | Consigne en retard d'une étape, curseur caché. |
| 6 | T12-37 | sauvegarde-projet | 1 (Bb) | moyenne | Enregistrement qui tourne en cachette après un retour. |
| 7 | T12-38 | sauvegarde-projet | 1 (Bb) | facile | Annuler efface une prise avec un message flou. |
| 8 | T12-19 | guide | 1 (Ac) | facile | « La suite » fait défiler le mauvais bloc. |
| 9 | T12-20 | guide | 1 (Ac) | moyenne | Le guide demande de toucher ce qui n'est pas là. |
| 10 | T12-07 | tuto | 1 (Ab) | moyenne | L'indice ne montre pas la note. |
| 11 | T12-08 | tuto | 1 (Ab) | facile | Carte repliée vide de sens. |
| 12 | T12-33 | interface-écran | 1 (Bc) | facile | Panneau du son qui se replie seul (tablette). |
| 13 | T12-02 | export | 1 (Aa) | moyenne | Annuler n'annule pas (`banc?: temps`, à trancher). |
| 14 | T12-22 | interface-écran | 1 (Ba) | moyenne | Bandeau sur la barre du haut (`banc?: temps`, à trancher). |
| 15 | T12-46 | robot-banc | lot C | facile | Test instable hors registre : le chef l'inscrit à `INSTABLES.md`. |
| 16 | T12-47 | robot-banc | 2 (Bc, Ca) | facile | La garde de sortie de siège ne voit pas les commandes shell : mesure à fiabiliser avant le tour suivant. |

Gênes les plus partagées : T12-25 (noms français, 4 sièges), T12-26 (textes faux, 6 sièges), T12-13 (tuto muet après une erreur, 2 sièges), T12-49 (exports lents au banc, 3 sièges).

### Lots proposés (v25 + tour 12, moitié A)

| lot | zone et fichiers | défauts | nombre | état |
| --- | --- | --- | --- | --- |
| R (robot du banc) | `B/` bentest (voir § 2) | V25-01, 02, 04, 07 | 4 | ouvert (lot R) ; ne pas y mêler `T/human/` |
| banc des sièges | `T/human/HumanTester.kt`, `scripts/human-tester.sh`, sortie de siège, horloge du banc | T12-46 (registre), 47, 48, 49, 50 | 5 | en fin de liste ; T12-49 se tranche d'abord (banc ou export) |
| export | `A/export/ShareSongUi.kt`, `ShareSong.kt`, `ShareSheet.kt`, `ExportService.kt`, `ExportOptions.kt`, `ExportCheck.kt`, `MyExports.kt` | T12-01, 02, 41, 42, 43, 44, 45 | 7 | plein ; T12-03 (⤴ dans `A/ui/TopBar.kt`) va au lot coquille |
| tuto | `A/tuto/TutoPanel.kt`, `TutoController.kt`, `TutoReadability.kt`, `TutoResume.kt`, `A/rhythm/RhythmScreen.kt` (notes douces) | V25-05, T12-06 à 16 | 12 | plein ; un seul lot tuto à la fois, après le balayage du robot |
| guide | `A/guide/GuidePanel.kt`, `GuideNav.kt`, `GuideGlow.kt`, `GuideViewModel.kt`, `GuideChecks.kt`, `A/ui/DoneBar.kt` | V25-06, T12-04, 18, 19, 20, 21 | 6 | plein ; T12-18 touche aussi `A/ui/AppRoot.kt` : à coordonner avec le lot coquille |
| coquille et écrans | `A/ui/AppRoot.kt`, `TopBar.kt`, `AppSpaces.kt`, `Spaces.kt`, `TempoSheet.kt`, `NameField.kt`, `UnderTopBar.kt`, `A/onboarding/Welcome.kt`, `A/session/PartSheet.kt`, feuille de tonalité | V25-08, T12-03, 17, 22, 23, 27, 29, 30, 36 | 9 | plein |
| synthé, sons, mix, voix | `A/synth/SynthScreen.kt`, `PianoRoll.kt`, `A/library/SoundShelfBrowser.kt`, `A/mixer/MixerScreen.kt`, `SimpleMix.kt`, panoramique, `A/record/RecordBar.kt`, `Takes.kt`, `A/audiotracks/AudioTracksScreen.kt` | T12-28, 31, 32, 33, 34, 35, 37, 38, 40 | 9 | plein ; T12-37/38 touchent la sauvegarde : test rouge obligatoire |
| langues | `I/<langue>/`, `M/SoundLibrary.kt`, générateur de `M/StyleRecipes.kt`, `A/ui/Plurals.kt`, aide (`A/help/`) | T12-24, 25, 26, 39 | 4 | à remplir avec la moitié B (langues es, it, etc.) |
| son | `C/` moteur, `A/mixer/MasterLoudness.kt`, `A/export/Loudness.kt` | V25-03, T12-05 | 2 | trop petit ; T12-05 se tranche d'abord (banc ou appli) |

Fichiers partagés à surveiller (un fichier = un seul lot) : `A/synth/SynthScreen.kt` (lot synthé ; T12-25 « Doublure » se corrige par les textes, pas dans ce fichier), `A/ui/AppRoot.kt` (lot coquille ; T12-18 y passe par le lot coquille), `A/export/Loudness.kt` (lot son, pas lot export).

### Ordre conseillé (mis à jour)

1. Lot R, puis rejeu BenStudio Test (inchangé).
2. Le chef inscrit T12-46 à `INSTABLES.md` (une ligne) et ouvre son lot banc.
3. Lots appli pleins, sur des zones qui ne se touchent pas : guide et export d'abord (moyens partagés par 2 sièges), puis tuto, coquille, synthé-sons-mix-voix.
4. Langues quand la moitié B est triée ; son et banc des sièges en fin de liste.
