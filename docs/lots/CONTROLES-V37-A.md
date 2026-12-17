# CONTROLES-V37-A — rapport (bloqué, hors liste)

Branche `eq/controles-v37-a`, base `de46b32a`. Rien n'est entré dans le banc : ce lot est **bloqué**.

## Pourquoi bloqué

Une recette `t10_rec_<ID>` n'est jouée que si son id est dans `RecetteReprise.CONTROLES`
(`RecetteRobot.LISTE = RecetteReprise.CONTROLES.filter { it.id in RECETTES }`). Les lignes
`Recette.Controle` vivent dans `app/src/benTest/java/com/pocketstudio/bentest/RecetteReprise.kt`,
pas dans `Recette.kt` (qui n'a que la classe et le carnet). Trois tests hors liste figent aussi le compte :

- `RobotH3Test.kt:210` : `assertEquals(100, RecetteRobot.RECETTES.size)` ;
- `RecettesV26Test.kt:128` : `assertEquals(100, RecetteRobot.RECETTES.size)` ;
- `LotHBenTestTest.kt:111` : toute clé de `RECETTES` doit être dans `RecetteReprise.CONTROLES`.

Ajouter les 4 recettes dans `RecetteRobot.kt` seul casse ces trois tests ; une liste à part casse
`combien() == LISTE.size` et `RECETTES.size == LISTE.size`. Aucune voie par les seuls fichiers permis.

## Fiche à réécrire : fichiers à ajouter

1. `app/src/benTest/java/com/pocketstudio/bentest/RecetteReprise.kt` : 4 lignes `Recette.Controle`
   (id, lot, zone, gravité « bloquant », geste, phrase d'acceptation ci-dessous) ;
2. `app/src/test/java/com/pocketstudio/bentest/RobotH3Test.kt:210` et
   `app/src/test/java/com/pocketstudio/bentest/RecettesV26Test.kt:128` : 100 → 104.

## Recettes prêtes (à coller dans `RECETTES`, `RecetteRobot.kt`)

Tags lus dans le code de l'appli (`PadLivePages.kt`, `Challenge.kt`, `PartHeader.kt`, tuto, 303).

| id | lot / zone | geste | oracle précis |
|---|---|---|---|
| LP-26 | L09 · Accueil et projets | page B choisie, puis Défi | page A sélectionnée (`coche`), pas de « Il faut des pads », points du rythme visibles |
| TUTOB-22 | F01 · Coquille | tuto acid techno, étape acide, Montre-moi | `acid_title` et `acid_step_0` visibles, puis `tuto_step_done` |
| DIALOG-36 | L04 · Morceau, parties | menu de l'en-tête, partie C | titre de l'en-tête commence par « C » |
| LP-24 | L07 · Pads live | Défi, exemple, bouton jaune, Fini sans taper | pas de « raté » en 3 s, bouton Fini toujours là ; après un pad, Fini donne le bilan |

```kotlin
"LP-26" to "$PAD_LIVE;tap=padlive_page_B;coche=padlive_page_B;tap=padlive_challenge_open;vu=padlive_challenge_go@30000;paslit=Il faut des pads;coche=padlive_page_A;pascoche=padlive_page_B;vu=padlive_challenge_dots;$PAD_LIVE_FIN",
"TUTOB-22" to "choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000;tap=tuto_style_acid_techno;vu=tuto_panel@60000;tap=tuto_chapters;tap=tuto_chapter_<n acide>;unde=tuto_mark,tuto_next;tap=tuto_show;vu=acid_title@10000;vu=acid_step_0@10000;vu=tuto_step_done@15000",
"DIALOG-36" to "scen=style:techno;tap=part_header_pick;vu=part_pick_2@5000;texte=part_pick_mark_2~^C$;tap=part_pick_2;pasvu=part_header_menu@3000;texte=part_header_title~^C",
"LP-24" to "$PAD_LIVE;tap=padlive_challenge_open;vu=padlive_challenge_go@30000;tap=padlive_challenge_go;vu=padlive_challenge_finish@15000;pasvu=padlive_challenge_missed@3000;vu=padlive_challenge_finish;tap=padlive_pad_1;pause=500;tap=padlive_challenge_finish;vuexp=^padlive_challenge_(missed|stars|again)$@5000;$PAD_LIVE_FIN",
```

À vérifier en écrivant (pas fait, faute de pouvoir jouer au banc) : le numéro du chapitre acide du
tuto acid techno (`tuto_chapter_<n>`) ; que `coche` lise bien `selected` des onglets de page ; le
moment exact où le bouton jaune (`padlive_challenge_go`) mène à l'essai (après l'exemple joué).

Au banc Robolectric : LP-26 et LP-24 iront dans `HORS_ROBOLECTRIC` (raison PADLIVE, « the Pad Live
screen needs the engine's live session, absent here »), TUTOB-22 sans doute aussi (raison TUTO).
DIALOG-36 doit être jouable.

## Ce qui n'est pas vert

Rien n'est écrit dans le banc ; aucun des 4 contrôles n'a tourné. La colonne « scénario bentest
existant » du tsv reste vide (elle nommerait un scénario qui n'existe pas encore).
