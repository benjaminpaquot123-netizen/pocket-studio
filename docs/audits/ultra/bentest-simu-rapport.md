# BENTEST-SIMU : rapport du vérificateur (phase B)

Code testé : `00036cb73a60aaea275fac53bd5f8d6e33ba812b` (eq/bentest-neuf), fusionné sans changement dans eq/bentest-simu (b1bb5f53), le 2026-12-29.

**Comment c'est vu.** Tout ce qui suit est joué sous **Robolectric** (l'écran de BenStudio Test simulé sur l'ordinateur, vrais touchers, 360 × 640). **Rien n'a été essayé sur un téléphone, ni sur un émulateur** (pas de `/dev/kvm` ici). Le robot de l'appli ne peut pas travailler sous Robolectric (BenStudio n'y démarre pas) : il est remplacé par un faux robot qui rend les mêmes verdicts dans les mêmes fichiers.

Tests : `SimuPiloteTest` (l'outil, 9 sur 9 verts) et `SimuBenjaminTest` (12 parcours : 10 verts, 2 rouges).

## Verdict : ROUGE, deux défauts

### D1. Un double toucher répond à deux contrôles (grave)
- Test : `SimuBenjaminTest.p5_aDoubleTouchAnswersOneControl`.
- Pas : ouvrir le paquet 1, laisser le robot finir, toucher deux fois vite « ✅ Ça marche » à la première question.
- Vu : deux réponses écrites (`t10_rec_sea_72` et `t10_rec_tutob_31`) ; l'écran est à la question 3 sur 12. La question 2 est notée ✅ sans avoir été lue, et rien ne permet d'y revenir, sauf refaire tout le paquet.
- Attendu : une seule réponse, l'écran à la question 2.
- Piste : rien ne garde les boutons de `Question` (`BenTestActivity.kt:358-379`) ni `Robot.repondre` (`Robot.kt:172`).

### D2. Des consignes ne se font pas telles qu'écrites
Test : `SimuBenjaminTest.p6_everyNamedButtonExistsInTheApp` (14 constats). « 3.6 » = sixième question du paquet 3 dans ce parcours.

| Consigne | Vu | Attendu |
|---|---|---|
| LP-62 (3.6) « Je trouve un bouton « Importer un MIDI » » | aucun texte de ce nom dans l'appli ; les vrais : « Un fichier MIDI (.mid) » (`TranscribeCard.kt:76`) et « Importer des notes » (`MidiScreen.kt:178`). Suivie à la lettre, elle donne un faux ❌ | le vrai nom, et où il est |
| CMA-37 (6.21) et 2.25 « Va dans « Piano roll, synthé, enregistrement » » ; 2.6 « Va dans « Export et partage » » | ce sont des noms de zones de la recette, aucun bouton ne s'appelle ainsi | le vrai chemin |
| CMA-75 (3.17), CMA-37 (6.21) « Va dans … et regarde », alors qu'il faut faire glisser | le geste à faire n'est pas dans « Le geste ». **Ces deux-là sont toujours posées à Benjamin** | dire le geste |
| 1.6, 2.1, 2.6, 2.25, 2.28, 5.7, 6.29 « Va dans « X » et regarde » | consigne vague ; posée seulement si le robot n'a pas pu juger | dire quoi toucher |

Le test cite aussi « Mélodie · Mesure » (6.21) : non vérifié. Une ligne « Basse · mesure 2/8 » existe dans le piano roll, mais c'est celle du tuto (`PianoRoll.kt:2126`) ; hors du tuto, je ne l'ai pas trouvée. À regarder en même temps que CMA-37.

## Les six points

| Point | État | Preuve |
|---|---|---|
| 1. Accueil : paquets et « Générer le rapport » seuls | marche | `p1`, capture entière regardée. En plus, tant qu'ils sont refusés : « Autoriser le micro » et « Autoriser les notifications » (voir O1) |
| 2. 50 au plus, aucun doublon, tout jouable jusqu'au bout | marche, avec le faux robot | `p2` : 6 × 50 + 45 = 345, sans blocage ; attentes et plantages du vrai robot : non vérifié |
| 3. Vert si fini, ❌ comptés, arrêté = pas vert et reprise au même contrôle | marche | `p2`, `p3` (retour, arrêt forcé, robot coupé à 5 sur 50 : rien n'est rejoué). L'arrêt forcé est simulé : le processus n'est pas vraiment tué |
| 4. Rapport : paquets verts et rien d'autre | marche | `p2`, `p4` : fichier zip ouvert, comparé réponse par réponse pour 0, 1, plusieurs verts, vert avec ❌, moitié de paquet : 0 écart. Aucun vert : « Le rapport ne prend que les paquets finis. Finis-en un, puis reviens ici. » Le partage est lancé ; l'arrivée chez l'application choisie : non vérifié |
| 5. Vraie vie | **ne marche pas** pour le double toucher (D1) ; le reste marche | appel ou écran éteint, retour, rotation, grand texte (× 2), 360 dp, mise à jour par-dessus v37.7 avec d'anciens résultats, deuxième envoi identique, projets intacts. Micro refusé : les contrôles se passent. Fenêtre d'accord d'Android, vraie mise à jour d'APK : non vérifié |
| 6. Consignes faisables telles qu'écrites | **ne marche pas** (D2) | les autres noms cités existent dans les textes de l'appli. « Au bon endroit » : non vérifié (demande BenStudio en marche) |

## Observations (pas des défauts bloquants)
- O1. « Autoriser les notifications » n'est pas nommé dans la fiche, qui permet « accords micro ». Avec les deux boutons, deux paquets seulement se voient à l'ouverture sur un petit écran.
- O2. « Passer ces 1 contrôle » (préparation du paquet 6).
- O3. « Coquille (AppRoot) » et « non mesuré » s'affichent sur l'écran de question : mots techniques.
- O4. `scripts/bentest/check-apk.sh:53-55` réclame encore d'anciens repères de l'accueil (`bentest_controler`, `bentest_autres`, `bentest_reste`, `bentest_pourquoi`) : lu, pas lancé ; il refuserait l'APK.
- O5. Chaque ❌ est écrit deux fois dans `rapport.md` (résumé, puis paquet) : voulu par le code (`Paquets.kt:191-196`).

## Captures regardées, entières
Accueil neuf, à moitié, tout vert, après mise à jour, en grand texte ; première question des paquets 1 à 6 ; préparations des paquets 1, 4, 5, 6 et 7 ; robot au travail, robot coupé ; annonce du rapport, « Aucun paquet vert » ; double toucher ; rotation. Rien de coupé ni de superposé ; les écrans de question défilent sur 360 × 640. En grand texte, une question se lit entière, mais les boutons de réponse demandent de défiler (le test les atteint et finit les paquets 1 et 7).
