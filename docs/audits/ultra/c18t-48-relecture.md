relu : 8e4bdf4abb400071be0f242f1c72ce4bbb7cdc20

# Relecture neuve du lot C18T-48

Relecteur neuf (sous-agent), sur le lot entier (`9fe2751e..dfea53d4`, 23 fichiers, tous permis par la fiche). Lecture seule : aucun test rejoué, aucune capture ni téléphone ; tailles, téléphone couché, grande police et lecture d'écran jugés sur le code. Tout est déduit du code, sauf mention « prouvé ».

Constats, laissés tels quels et transmis au chef :

1. Moyen, prouvé : le lot ajoute une clé orpheline (ancienne aide de la grille dans les 14 `ultra2z5.json`, hors fiche). `I18nCatalogTest#noTranslationIsLeftUnused` reste rouge, comme avant avec 7 clés héritées. À retirer par le chef avant la CI du paquet.
2. Mineur, `PianoRoll.kt` (menu d'une note) : avec plusieurs notes choisies, « Copier » et « Supprimer » disent « ces 3 notes », mais « Force » ne règle que la note tenue, sans le dire.
3. Mineur, `AcidScreen.kt:296-300` : en Mode simple, la lecture d'écran annonce « Plus fort » même sur un pas déjà accentué, que le geste adoucit.
4. Mineur, `AcidScreen.kt:156-161, 297-300` : hors tuto, l'appui long fait défiler vers la carte du pas, comme le toucher simple.
5. Mineur, `PianoRoll.kt:467-475` : tuto quitté puis relancé à la même étape pendant « Clavier », « Sélectionner » peut rester.
6. Mineur, `PianoRoll.kt:1110` : le menu d'une note est lié au nom de la piste ; deux pistes de même nom le garderaient (très rare).
7. Mineur, `SynthScreen.kt:779-787` : le verrou éteint n'est dit que sous la disposition « Gamme » ; la phrase sous la grille est inexacte dans cette même disposition.

Vérifié sans défaut trouvé : curseur « Force », écritures d'état, piste gelée, assistant de l'Acid, bornes de `Acid.kt`, 14 langues, tests cités par le rapport.

Les 11 défauts, à la lecture : tous réparés (V1-089, V1-005, V1-016, V1-025, V1-092, V1-026, V1-134, C18-notes-08, 09, 10, 11). V1-089 : l'outil est gardé, mais en « Dessiner » toucher une note l'enlève toujours (choix T16-05). V1-134 : signes jusqu'à 5 sp en grandes lettres.

## Relecture neuve de la fusion de C18T-10 (2026-12-24)

Relu : `68c6c553` = `25a7464d8d` (C18T-48) + `8069dbc63a` (C18T-10, qui contient C18T-01). Lecture seule, sans test ni compilation.

**La fusion elle-même**
- Rejouée (`git merge-tree`) : même arbre exactement (`daf0cb6d`). Aucun conflit, aucune résolution à la main, rien de perdu.
- Chaque fichier de la fusion est identique à celui d'un des deux parents : aucun fichier n'est un mélange. PianoRoll, SynthScreen et AcidScreen viennent de C18T-48 ; TutoController, TutoPanel et I18n.kt viennent de C18T-10.
- Le seul risque est donc entre fichiers : un côté qui se sert de ce que l'autre a changé.

**Cohérence entre les deux côtés**
- Les fonctions partagées que j'ai cherchées existent toujours (`synthKnobName`, `tutoMotifDone`, `switchScene`…). Aucun test apporté par C18T-10 n'appelle les fonctions modifiées par C18T-48 que j'ai cherchées (collage, prises, accords, chaîne pro).
- Le tuto : C18T-48 n'enlève qu'un texte, l'ancienne aide de la grille, que le tuto ne cite pas. Aucun bouton cité par le tuto n'a été trouvé renommé. Sur l'Acid 303, la page ne bouge pas quand le tuto attend une case (`AcidScreen.kt`, `gridActions`).

**Langues**
- 3184 fichiers JSON valides, 14 langues, aucune clé perdue ni en double dans un fichier, aucun texte vide, jetons `%` corrects. Les nouveaux catalogues sont présents dans les 14 langues.

**Propreté** : aucun marqueur de conflit, lien symbolique, fichier audio ou secret.

**Défauts**
1. Moyen, hérité et déjà connu (les deux rapports le disent) : `I18nCatalogTest.kt:171` (`noTranslationIsLeftUnused`) doit rester rouge. Compte refait par script : 9 clés inutilisées, soit 7 anciennes, « Ride (cymbale) » (`model.json`, C18T-01) et l'ancienne aide de la grille (`ultra2z5.json`, C18T-48). Rien de visible pour l'utilisateur, mais la CI du paquet sera rouge tant que `scripts/i18n/purge-orphans.py` n'est pas passé.
2. Mineur, vient de C18T-10 et non de la fusion : le même geste a deux noms, « Copier sur les mesures suivantes » dans la grille de batterie du tuto (`TutoPanel.kt`, vers 499), « Copier » dans le piano roll (`PianoRoll.kt:2221`). Chaque écran reste juste avec lui-même ; un débutant peut croire à deux fonctions.

**Pas vérifié** : aucun test, compilation, self-test, garde transverse ni CI ; donc pas de preuve que la fusion compile. Le code de C18T-48 n'est lu qu'en partie (déjà relu dans son lot). Qualité des traductions, rendu à l'écran et vrai téléphone non regardés.

`relu` passe de dfea53d4fd à 8e4bdf4abb : code relu à 68c6c55380 ; ensuite, seuls le rapport et les dossiers des sièges ont changé.

Verdict : 0 bloquant, 0 grave
