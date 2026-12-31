relu : e15cff8aee473a908aaaa60142a558bf99e0bc5f

# Relecture neuve : REP-RESTES-FIL
Relu : 6d4371b4fb627ce51eb23f3bdbfc73e52b38474d

Lecture seule : je n'ai lancé aucun test ni aucune compilation, rien écouté, regardé aucun écran. Les résultats de tests cités par le rapport du lot ne sont donc pas vérifiés.

## Vérifié
J'ai lu les 9 commits de code, leurs appelants, l'historique d'annulation, la partie du moteur qui arrête la lecture, et les tests du lot.
- **Scène entendue (`heardScene`)** : elle est écrite avant que la fin soit armée et remise à vide à l'arrêt. Une partie déplacée ou supprimée la recale. Un indice hors limites retombe sur la partie montrée.
- **Partie choisie en attente** : la choisir lâche la fin du passage unique ; aucune fin périmée ne reste.
- **« Annuler » qui montre une autre partie que celle entendue** : la fin suit la longueur de la partie entendue. Le calcul va avec celui du moteur, qui compte depuis le début de la scène.
- **La veille qui s'annule elle-même** : la nouvelle est lancée et l'ancienne finit à son attente suivante. Le contrôle sur `sceneSwaps()` évite de réarmer une fin déjà passée.
- **Arrêt, relance, départ MIDI, prise de notes** : tous lâchent la fin. « Arrêter » pendant une prise n'arme rien, comme voulu (C18-rythme-401).
- **Tempo remis (451)** : l'historique n'a pas de plafond, donc la comparaison de profondeur tient. L'étape retirée ne laisse rien à rétablir, et ce qui a changé sans étape est gardé.
- **Bannière du tempo (314)** : contrôlée après « Annuler » et après « Rétablir ».
- **Boucle partie seule (316)** : `_loopArmedBySelf` est posé avant l'écriture dans le projet sur les deux chemins (`RvmPlayedPart.kt:64-65`, `RvmScenes.kt:47-49`). Une boucle mise à la main reste gardée.
- **Départ (405)** : le premier départ est gardé quand plusieurs parties sont demandées à la suite ; quatre tests, dont un témoin.
- **Version avec seize courbes (429)** : seul l'excédent part, jamais une courbe de la version reprise.
- **Mélodie sur la première piste (V2-056)** : le changement se limite à compter aussi la première piste, aux mêmes conditions.
- **Feuille des versions (V2-066)** : la phrase existait déjà dans les traductions. « Annuler » agit pendant une prise si rien d'autre n'a changé ; sinon la feuille le dit.
- **Anciens tests recalés** : `L22PadLiveTempoTest` et `C18t20LiveRetourTest` citent bien les phrases de C18-rythme-314 et C18-rythme-79, présentes dans leurs rapports. Un test neuf garde le retour à 120. Je n'y vois pas de rouge maquillé.
- **Fichiers** : les commits de code restent dans la liste. `EN-COURS.md` et la fiche du lot viennent de l'intégration fusionnée.
- **Rapport et décisions** : exacts sur ce que le code permet de vérifier. La cause donnée pour `Cma89RecordStaysPutTest` se confirme en partie : la ligne ajoutée sous condition est bien là (`PartHeader.kt:134-136`) ; je n'ai pas mesuré les 36 px.

## Constats
1. **Détail, nouveau** : `RvmWholeSong.kt`, `followSinglePass` (vers 107-127). Pendant le passage unique : « Recommencer », puis ●, puis « Arrêter » pendant la prise, puis fin de la prise sans couper la musique. Je n'ai rien trouvé qui réarme la fin après la prise : la partie continuerait en boucle alors que « Arrêter » est affiché, jusqu'à ■ ou un nouveau choix. Déduit de la lecture, non rejoué. Avant le lot, « Recommencer » n'était pas suivi du tout pendant ce passage.
2. **Détail, nouveau, choix écrit dans les décisions** : `RvmPlaySong.kt:19-24`. Départ choisi sur une partie, autre partie demandée, morceau modifié, puis demande reprise : le départ revient à la mesure 1 et le premier choix est perdu.
3. **Détail, nouveau, annoncé dans le rapport** : `SongVersions.kt`, fin de `withSongCurvesOf` (vers 247-252). Seize courbes prises, on ramène une version qui en a d'autres : la dernière courbe dessinée hors de la version disparaît sans un mot. ↶ la rend.
4. **Détail, nouveau, annoncé dans le rapport** : `SongVersionsSheet.kt:212`. Pendant une prise, la phrase conseille ↶, qui ne fait rien tant que la prise tourne (`RhythmViewModel.kt:2827`). Il marche dès qu'elle est finie.
5. **Détail, déjà là avant le lot** : `RvmScenes.kt:51-52`. Sans morceau, pendant le passage unique, toucher une autre partie lâche la fin : la nouvelle partie boucle alors que « Arrêter » est choisi.

Pas vert, selon le rapport du lot : `Cma89RecordStaysPutTest` (point 11 de la fiche, laissé, cause hors liste), `ArchitectureRulesTest#oneSoundBrowser` et `CountWordsTest` (hérités). Le pré-vol y est aussi noté RECALÉ, à cause des lots de base empilés.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### rep-restes-fil : relecture de la fusion posée sur p-33

Tête lue : `e15cff8aee` (parents `a51409a32b`, `1688420ac4`).

Lu et vu :
- Fusion sans conflit résolu à la main (remerge-diff vide). Chaque fichier de code changé des deux côtés est identique soit au lot, soit à la pile : aucun fichier mélangé. Apport net : 21 fichiers.
- Après la relecture d'origine (`6d4371b4fb`), un seul commit de texte.
- Code lu en entier : SongVersionsSheet, RvmDrumBars, RvmHistory, RvmListenChoice, RvmPlaySong, RvmRecordNotes, RvmTempoSet, RvmWholeSong, SimpleMelody, SongVersions.
- Interaction avec `ProjectSession.kt` de la pile (verrou `changing` autour de chaque changement) : `sheetTempo` (`RvmTempoSet.kt:66-88`) garde le même ordre d'appels ; le verrou se reprend dans le même fil, pas de blocage vu.
- Interaction avec `RvmStage.kt:249` (`songEnded` dit maintenant que les boucles des pads s'arrêtent) : la fin d'un seul passage (`RvmWholeSong.kt`, `endAloneAfterOnePass`) y passe ; il n'écrase pas un message neuf.
- Ligne « fichiers: » du rapport : vraie. Les deux tests `padlive/C18t20LiveRetourTest.kt` et `L22PadLiveTempoTest.kt` y sont, mais la pile les contient déjà à l'identique.
- JSON valides, les 2 textes ajoutés présents dans les 14 langues ; aucun lien symbolique, audio, secret ni titre de chanson.

Constats :
- mineur, doute non prouvé, déjà sur l'origine : `RvmListenChoice.kt:24`, `loopWas` n'est mis à jour que par `keepLoopChoice`. Si un autre projet s'ouvre dans le même ViewModel, la première comparaison pourrait partir de l'ancien projet. Effet au pire : un départ mal choisi une fois.

Pas vérifié : aucun test joué par moi, aucune compilation ; où l'ouverture d'un projet fixe `_loopPart` hors de `RhythmViewModel.kt:1174`.

Verdict : 0 bloquant, 0 grave
