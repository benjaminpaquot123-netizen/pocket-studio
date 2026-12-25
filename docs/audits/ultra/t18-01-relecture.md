relu : 34dcb280467d028f75efbc6229a7a74e962f8fad
# Relecture neuve du lot T18-01

Relecture en trois passes : `9edabfe11..4cb947dd9`, puis la suite `4cb947dd9..486b1e6b6` (deux commits), dossier `app/`, avec le code voisin ; enfin `1491c853d`, qui n'ajoute que le rapport et les décisions du lot (code inchangé, vérifié), et `34dcb2804`, qui ne corrige que le rapport. Tout vient de la lecture : aucun test ni écran n'a été joué par le relecteur. Chemins abrégés depuis `app/src/main/java/com/pocketstudio/app/`.

## Ce qui tient

- V1-085 : le texte de la note survit à un toucher à côté, et aussi à une rotation ; il n'est vidé qu'à l'enregistrement.
- V2-081 : « Jeter la prise » demande d'abord ; la prise reste tant qu'on n'a pas confirmé.
- V2-136 : la prise jouée et la perf ● REC se réécoutent au retour dans Pad Live, y compris après l'ouverture d'un autre projet, tant que l'appli tourne et que le morceau n'a pas changé.
- V2-016 : avec la barre du haut, « Annuler » est à gauche, loin de ▶. Le test touche vraiment l'ancienne place de ▶.
- V1-030 : avec la barre du haut, « Annuler » ne partage plus la largeur de « Fermer ».
- V2-084 et V2-126 : tiennent à la lecture. La colonne des effets défile, et un effet tenu est toujours relâché.
- Durée de « Perf gardée » : calculée sur les seules parties écrites par la prise, aussi en mode ajout.
- Prise « Enregistrer ce que je joue » : quitter Pad Live pendant le placement la rend une fois, au bon projet, et l'écran le dit.
- Fichiers : aucun fichier d'appli hors de la liste permise. L'ancien test adapté cite V2-126. D'après le journal git, chaque correction a son commit « rouge » avant le « vert ».

Points vérifiés dans la suite du lot :
- Collecte immédiate (`Unconfined`) : `Done` est noté avant que `Ready` ne le remplace. Les sorties de Pad Live lues dans `ui/AppRoot.kt` partent d'un toucher, du bouton retour ou d'un `LaunchedEffect`, où la collecte n'est pas mise en attente.
- Morceau noté : il est déjà complet quand la prise passe à `Done`. L'écriture des pads qui suit touche les pistes audio, pas les parties.
- Prise suivante : la perf d'avant est oubliée dès que la nouvelle est armée ou enregistrée, puis remplacée.
- Annulation ou morceau modifié : le morceau ne correspond plus, la perf n'est plus proposée. ↶ referme aussi la ligne en cours.
- Rotation : une perf encore affichée est notée de nouveau ; une perf fermée par ✕ ne revient pas.
- Mauvais projet : le rangement suit l'identifiant du projet, et le morceau doit être le même. Le projet se lit avant l'affichage, donc un morceau vide de passage ne fait pas oublier la perf.
- Projet supprimé : son entrée reste en mémoire jusqu'à la fermeture de l'appli. Elle ne contient que la description des parties, aucun son.
- Tests : rien d'affaibli. Les trois nouveaux cas visent chacun leur constat, et le retrait de la carte `low` n'enlève aucun contrôle.

## Constats

### Levés depuis la première passe

1. (était grave) ✕ de « Perf gardée » sans effet après un retour dans Pad Live. **Levé** : `forget` change maintenant un compteur que l'écran lit (`padlive/PadLiveScreen.kt:1638-1661`). Test : `closedOncePadLiveIsOpenedAgainItGoesAtOnce`, à l'arrêt.
2. (était grave) Perf ● REC perdue en ouvrant un autre projet. **Levé** : `KeptPerf` ne vit plus dans le magasin de l'activité. Test : `theLastPerfCanBeHeardAgainAfterAnotherProject`, qui vide les modèles et relit le projet du disque.
3. (était gêne) Sortir pendant une perf ● REC en cours. **Levé** pour les sorties de Pad Live qui finissent la prise ; reste le cas du constat 7. Test : `aPerfEndedByLeavingCanBeHeardAgain`.
6. (était détail) Carte `low` inutile dans `T1801PadSizeTest`. **Levé** pour la carte ; le reste est ci-dessous.

### Encore ouverts

4. Gêne : une seule prise laissée est gardée pour toute l'appli.
   - Où : `padlive/PlayedTake.kt:532-541`.
   - Scénario : je laisse une prise non placée dans le projet A, puis une autre dans B : celle de A disparaît sans message. Si je ne rouvre jamais A, sa prise reste en mémoire (jusqu'à environ 23 Mo). Elle est perdue si l'appli est tuée.
   - Certitude : sûr par lecture ; cas peu courant.
5. Détail : deux placements très rapprochés.
   - Où : `padlive/PlayedTake.kt:105`, `:404`, `:435`, `:454`, `:485`, `:501`.
   - Scénario : la fin du premier placement remet `placing` à vide ; quitter à cet instant ne protège plus la seconde prise.
   - Certitude : seulement plausible, fenêtre très courte.
6. Détail : V2-084 n'est mesurée qu'à 130 % et sans « Perf gardée » à l'écran.
   - Où : `app/src/test/java/com/pocketstudio/app/T1801PadSizeTest.kt`.
   - Certitude : sûr par lecture.
7. Détail, vu à la seconde passe : perf commencée dans Pad Live et finie dans la page Live.
   - Où : `ui/AppRoot.kt:5004` (« Briques » ouvre le Live sans finir la perf), `padlive/PadLiveRoute.kt:114-118`.
   - Scénario : ● REC tourne, j'ouvre les Briques, je finis la perf là, je reviens dans Pad Live : pas de « Perf gardée ». La perf est écrite dans le morceau.
   - Pourquoi : la prise n'est notée que pendant que Pad Live est affiché.
   - Certitude : plausible, chemin lu mais non joué.

## Le rapport et les décisions

Comparés au code, au journal git et aux tests.

- Justes : les sha rouges et verts, la fusion de textes seuls, les noms de tests, les 20 tests T1801, les anciens tests changés et leur phrase, « aucun texte neuf » (chaque texte ajouté existait déjà), les deux graves de la première passe et leur réparation. Les décisions décrivent bien le code. Les restes reprennent les constats 4, 5, 6 et 7.
- Le rapport dit lui-même ses rouges et ce qui n'a pas été rejoué.

8. (était détail) « Chaque test neuf échoue sur son commit rouge » était trop large. **Levé** par `34dcb2804` : le rapport nomme les quatre tests neufs qui sont des gardes, verts dès le départ à la lecture, et `aPerfClosedOrUndoneDoesNotComeBack` n'est plus cité comme preuve de V2-136.
9. (était détail) La limite de mesure de V2-084 (constat 6) manquait dans les restes. **Levé** par `34dcb2804` : elle y est.
10. Détail : le tableau dit « gêne », les lignes `corrige:` disent « moyen ». L'outil de pré-vol impose les mots de ces lignes ; rien de faux, deux échelles.

## Non contrôlé

- Résultats annoncés par le rapport (nombres de tests, garde transverse, self-test, hauteurs des pads en dp, rouges dits hérités) : repris de l'auteur, non rejoués ici.
- Aucun test rejoué, ni avant ni après correction ; aucune capture regardée.
- Le nouveau test de sortie appelle les mêmes fonctions que l'appli, mais ne touche pas la vraie flèche ← ni le geste retour du téléphone.
- « Annuler » dans le Live, la Timeline et les pads en plein écran (`ui/AppRoot.kt:4931`) : il y reste à droite, au pied. Chevauchement avec un « Fermer » non mesuré.
- « ▶ le morceau » monté sur la ligne du nom (écran étroit et grand texte) : chevauchement avec « Annuler » non mesuré.
- TalkBack sur un vrai téléphone, texte à 200 %, toucher réel des effets dans la colonne qui défile.
- Changement de projet très rapide pendant qu'une prise jouée finit d'être récoltée : perte possible, déjà présente avant ce lot.

Verdict : 0 bloquant, 0 grave
