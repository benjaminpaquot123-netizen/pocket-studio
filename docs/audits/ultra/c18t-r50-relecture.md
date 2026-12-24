# ROUGES-50 : relecture neuve

relu : a92b24993e11a1c6f88e394acfc93ac94c0d3709

Relecteur neuf (n'a pas écrit le lot), en lecture seule : `git diff 4b11f8c02d..a92b2499`, six commits, avec le rapport `c18t-r50-rapport.md` et `PAQUET-50.md` § 5.

## Constats (0 bloquant, 0 grave, 0 moyen, 6 mineurs)
1. **Mineur.** Live, onglet Notes, 360 × 640 à 130 % (`LiveNotes.kt:163-168`, `LiveScreen.kt:712`). Si le panneau descend à son minimum de 200 dp, il reste, par calcul, environ 34 dp aux réglages au-dessus des touches (88 dp), alors qu'une ligne en prend 48 : le bas de la ligne visible est coupé et fondu. Pendant l'enregistrement d'une case, la phrase rouge « Retouche-la pour arrêter » est en dernier, donc cachée tant qu'on ne fait pas défiler. Les touches, elles, restent entières. Le rapport le dit en partie (« une seule ligne de réglages visible »).
2. **Mineur.** Glisser d'une touche à la suivante ne joue pas la suivante : chaque touche a son propre geste (`ScaleKeys.kt` et `SynthScreen.kt`, `detectTapGestures`) et sa note s'arrête quand le doigt en sort. Déjà le cas avant le lot. Les deux tests neufs (`C18t04LiveKeysTest.kt:156-192`) ne glissent que de haut en bas, dans une même touche : ils prouvent que la note tient et que rien ne défile, pas un glissé de touche en touche. « Glisser sur les touches joue toujours » (rapport) est à lire ainsi.
3. **Mineur.** Les mêmes tests n'essaient pas le Do du haut (72), et passent sans rien dire une touche absente en « Gamme » (`?: continue`). En « Clavier », les sept touches blanches sont bien exigées par le test des noms. Les noms de la vue « Gamme » n'ont pas de test à 130 % ; par calcul, ils tiennent dans 88 dp.
4. **Mineur.** « Kit ▾ » (`KitAndPadSheets.kt:177-181`) : deux packs peuvent se lire pareil dans un projet neuf aussi, pas seulement dans un ancien. Exemple : « Un kit au nom extraordinairement » donne « Un kit au nom… », comme l'ancien nom coupé de « Un kit au nom vraiment long ». Aucune tuile n'est alors marquée. Choix prudent (jamais la mauvaise tuile tant que les deux packs sont là), mais « À savoir » ne parle que des anciens projets.
5. **Mineur.** Arabe, `ar/plurals.json`, « Transposée de %s demi-tons.|two » : le chiffre est gardé devant le duel (« +2 نصفي درجة »), alors que les autres formes du duel n'écrivent pas le chiffre. Compréhensible, un peu maladroit ; à faire relire par une personne dont c'est la langue.
6. **Mineur.** Rapport : « Cinq phrases […] passent par `trCount` » ; ce sont quatre phrases à cinq endroits (celle du fondu sert deux fois, `PartSheet.kt`). Les « quatre clés neuves » sont justes.

## Vérifié, par lecture
- Notes : hauteurs jamais négatives ni infinies (bornes à 0, cas sans hauteur limite traité) ; les réglages défilent, pas les touches ; `LiveScreen.kt` non touché, donc la grille du lot 38 (V1-100) garde sa place.
- Kit : ancien nom coupé à 18 lettres (`kit.take(18)` d'avant le lot 66) et nom neuf reconnus tous deux ; un nom déjà fini par « … » n'est pas coupé deux fois. Sept tests neufs, comme écrit ; ils visent bien le défaut. Les deux textes attendus changés suivent le lot 66.
- Pluriels : ordre des arguments de `trCount` juste aux cinq endroits, y compris l'heure puis le nombre de « Coupé jusqu'à » ; quatre clés neuves dans les 14 langues ; formes polonaises et arabes présentes, variables gardées (le duel arabe sans chiffre est voulu) ; aucune ancienne traduction changée ni retirée. `CountWordsTest` non modifié.
- Reste rouge annoncé, `StemBoardRouter.kt:416` : exact, c'est un numéro de pad et le fichier est interdit au lot.
- `C18t25PartSheetTest` : garde « pas de 16 courbes » au-delà de 1024 mesures (neuf parties de 128) et ajoute que rien ne change ; la limite dite « 1024 » est tenue par `C18t69PartSheetTest.kt:185`.
- `WhereUsedBadgeTest` : suit le texte de `WorkshopScreen.kt:318` ; une seule attente changée.
- Pads coupés : même icône, même couleur, même description, même taille et place, même repère de test ; `MuteSoloEverywhereTest` non modifié.
- Aucun fichier interdit touché, aucun fichier dans deux commits, aucun texte de docs mêlé au code ; ni secret, ni audio, ni nom de modèle ; aucun test sauté.

## Pas vérifié
Aucun test joué, aucune compilation, aucun journal lu : les nombres de tests du rapport ne sont pas contrôlés. Captures non regardées. Hauteurs du constat 1 calculées, non mesurées. Reprise par cherry-pick non essayée. Traductions non relues par des personnes dont c'est la langue. Rien sur un vrai téléphone.

## Septième commit
relu : 132af54a502326fe6b61d9ae0b6fb9d859a26e2a (autre relecteur neuf, ce seul commit, par lecture)

1. Mineur, rapport : la phrase y était encore « Non pris » : réglé.
2. Mineur, `StemBoardRouter.kt:416` : la phrase échappe à la règle parce que « : » suit le numéro. Honnête : c'est un numéro de pad, un pluriel serait faux. Choix écrit au rapport.
3. Mineur, style : un peu plus haché que l'ancienne phrase ; la phrase sœur au pluriel (l. 417) garde l'ancienne tournure. Laissé.

Vérifié : clé identique au caractère près dans le code et les 14 catalogues, traductions et variables intactes, aucune trace de l'ancienne phrase hors des docs, `C18t03EnvoisTest` non affaibli, `CountWordsTest` non modifié, rien d'autre dans le commit. Pas vérifié par le relecteur : les tests eux-mêmes.

Verdict : 0 bloquant, 0 grave
