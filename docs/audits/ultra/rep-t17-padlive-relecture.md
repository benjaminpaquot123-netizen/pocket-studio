# REP-T17-PADLIVE : relecture neuve, dernier passage

relu : 71468d38d5390ab8ffdbdbe5b75a609c9cd759ea

Passages précédents : `3a1e7168`, `3ff4bc33` ; depuis ce dernier, seul le rapport du lot a changé. Relu par lecture du code seule : aucun test ni Gradle lancé, rien rejoué sur l'écran.
Chemins courts : `padlive/` = `app/src/main/java/com/pocketstudio/app/padlive/`.

## État des premiers constats
1. **Grave** (T17-28), « Partager » disparu : **corrigé** dans le code. « Plus » suit maintenant la ligne « Perf gardée », et non l’état de la perf. Test neuf : `theOldPerfKeepsItsShareUnderMore`.
2. **Gêne, nouvelle perf prise pour l'ancienne : corrigé dans le code.** Test neuf : `aNewPerfEndsThePacksUndo`.
3. **Gêne, « Annuler » du pack ou du pad vidé défait la perf : corrigé dans le code.** L'offre se retire dès que la perf est gardée ; même test.
4. **Détail (T17-46), prise renommée non citée : inchangé**, dit dans le rapport.
5. **Détail, hindi : corrigé.** Le nom de l'onglet est entre guillemets du hindi.
6. **Détail, boutons du défi testés dans un seul cas : inchangé**, dit dans le rapport.

## Constats du second passage (inchangés)
7. **Détail** (T17-28), `padlive/PadLiveScreen.kt:318-322`. Perf ancienne couverte par un pack ou un pad vidé : seul « Partager » revient, sous « Plus ». « Écouter » et ✕ ne reviennent pas dans Pad Live avant la perf suivante. La perf reste dans le morceau.
8. **Détail** (T17-28), même endroit. Quand la nouvelle perf retire « Annuler », sa ligne (Écouter, Partager) prend la même place aussitôt. Le doigt vient de toucher « Fin », en haut : risque faible, et le rapport dit ce choix.

## Dernier passage : le rapport du lot (aucun constat neuf)
- `PadChallengeTest#theFirstChallengesAreUnderTheThumbAndStartOnTheKick` et `#theKickLeadsWhereverItIs` existent. Le premier prouve le défi 1 sur le seul kick (pad du bas) et le défi 2 sur son voisin ; le second, le kick d'abord où qu'il soit. Preuve dans le modèle, comme le rapport le dit.
- `PadLiveChallengeTest#theRhythmIsHeardWithItsPadsLitThenPlayedBackAndScored` existe et joue bien le défi 1 : écouté, pad allumé, rejoué, noté trois étoiles, défi suivant. Il passe par le contrôleur, pas par l'écran.
- Les fichiers hors de la liste, contre l'intégration `3412c571`, sont exactement 27. Tous viennent de `eq/rep-t17-prises` (`4f0a536e`) et y sont identiques ; ce lot n'est pas encore dans l'intégration : l'ordre d'entrée annoncé est juste.

## Vérifié et trouvé bon
- Les corrections, cas par cas : pack choisi pendant la perf, perf ancienne déjà là, deuxième perf de suite, écran rouvert ou tourné. Aucune perte ni boucle d'effets trouvée ; un pack encore en chargement garde son offre.
- Prise mise dans une brique pendant ces 12 s : la « Pose du son » retire l’offre, « Annuler » ne la défait pas.
- Fusion `5117d4b0` : aucun des fichiers du lot n'a changé entre `4f958d86` et la tête ; les fichiers Pad Live de l'intégration sont ceux de `50591ca0`, déjà contenus ; rien de l'intégration n'est perdu. Côté appli elle n'apporte que `GuideNav.kt` et deux tests, sans lien avec le lot.
- Historique : `f5b54f60` ne contient que les tests et précède `8a1ac97a` ; les commits cités sont contenus dans la tête.
- Rapport : conforme au code. Ses résultats de tests sont repris tels quels, non rejoués ici.

Verdict : 0 bloquant, 0 grave
