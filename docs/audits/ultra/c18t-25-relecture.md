# Relecture neuve : lot C18T-25

relu : c3810c67ae95c0727d877035c08e2d4a0cc15518

## Relecture à la porte du paquet 50

Lecture seule, tête c3810c67ae, contre la tête du paquet 78bd264476. Aucun test ni compilation joué, aucune capture regardée.

- Fusion : refaite à blanc ; seule différence, le retrait des marqueurs de conflit. Les 14 langues ont les mêmes 4 clés du lot, JSON valides, aucune clé perdue ni en double.
- Code : dans `Scenes.kt`, le paquet et le lot changent des zones différentes, les deux travaux sont là. Les fonctions appelées existent ; `accentPieces`, supprimée, n'est plus appelée.
- Depuis l'ancienne relecture (de14dd9e), hors fusion : seul son texte a été ajouté. « fichiers » cite en trop `I18n.kt` et `PadLiveScreen.kt`, absents du diff (sans effet).
- Dépôt public : ni secret, ni audio, ni nom interdit, ni lien symbolique ; les noms de fichiers des tests sont fictifs.
- Gêne : « Fill à la fin » est grisé à tort quand deux parties ont la même racine de nom, ou pas de nom.
- Gêne : une chanson posée plus loin revient à 0 si on retire tout ce qui précède, et y reste si on ajoute devant ; une voix en avance est ramenée à 0.
- Gêne : le message d'« Énergie sur tout » nomme seulement la pièce ouverte ; la montée après une partie coupée repart du début de boucle.
- Détail : le bouton propose encore le niveau relu 2 ; un second fondu à cheval sur la mesure 256 dit « 16 courbes » ; mots approximatifs pour « fondu » en it, pl, tr, ar.

## Relecture d'avant l'absorption
relu alors sur de14dd9e

Relecteur neuf, en lecture seule, sans lancer de test. Code lu à `2f982b56` ; depuis, seul le rapport du lot a été ajouté, relu à `de14dd9e`. Une première relecture, à `96706739`, avait trouvé 1 grave (l'énergie posée depuis une ligne repliée ne changeait que la première pièce) : **corrigé** par `2f982b56`, preuve `C18t25WholeEnergyTest#theEnergyOfAPieceGoesToTheWholePartInOneTouch`.

Ancien test remplacé : `PartIntentsTest#theEnergyOfAPartGoesToAllItsPieces` exigeait le défaut V1-058 ; `theEnergyOfAPartStaysOnThatPiece` prend sa place en citant la phrase d'acceptation.

## Les 15 défauts : tous tenus
1. C18-morceau-01 : `fade` et `withEnding` comptent leurs points dans l'unité de la courbe.
2. C18-morceau-02 : même correction dans `buildUpBefore`, avec un saut sur le « 1 » de la partie.
3. C18-morceau-03 : sur une seule mesure, la courbe passe en un point par temps et le reste sonne pareil.
4. C18-morceau-07 : les mesures ajoutées reprennent les pistes coupées et les choix de la partie d'avant.
5. C18-morceau-05 : le fill placé juste après la partie est reconnu, bouton grisé et modèle inchangé (reste : constat 1).
6. C18-morceau-04 : « Fin » et « Fin N » reconnues, bouton grisé et modèle inchangé.
7. C18-remix-138 : le départ porte aussi le remix, pour le fill comme pour la coupe.
8. V1-058 : le niveau ne va qu'à la pièce touchée.
9. C18-remix-137 : la chanson suit sa partie quand on allonge, ajoute ou retire avant elle (cas limite : constat 2).
10. C18-remix-135 : une prise partie jusqu'à deux temps avant le « 1 » suit sa partie (cas limite : constat 3).
11. C18-remix-118 : toutes les prises gardées bougent, chacune depuis sa place.
12. V1-020 : la confirmation est amenée à l'écran une image après son ouverture.
13. C18-morceau-06 : le nom est raccourci pour garder son numéro, et la section le reconnaît encore.
14. C18-morceau-08 : tenu depuis la fiche ; depuis le menu de la ligne du temps, le message garde deux raisons (`RhythmViewModel.kt` interdit au lot, écrit dans les décisions).
15. C18-langues-19 : « OK » sur une ligne, c'est le champ qui cède la place.

## Constats
1. gêne, `PartIntents.kt:258-259` (`endsOnFill`) : la racine de nom confond deux parties distinctes. Scènes A et B sans nom, un fill à la fin de B, le début de B retiré : « Fill à la fin » est grisé sur A. Même chose avec « Drop 1 » suivi d'un « Drop 2 » d'une mesure qui porte un fill.
2. gêne, `Arrangement.kt:66` : Intro + Drop, chanson posée au Drop. Je retire l'Intro (la chanson passe à 0), puis j'ajoute une partie devant : la chanson reste à 0.
3. détail, `Arrangement.kt:50 et 58` : une voix partie 4 pas en avance sur un Refrain devenu première partie est ramenée à 0, donc 4 pas trop tard par rapport à lui.
4. détail, `PartSheet.kt:182 et 298` : après « Énergie N sur tout », le message nomme la seule pièce ouverte, et la variante « + » créée au niveau 4 n'est pas nommée.
5. détail, `PartSheet.kt:159-162` : après la seconde moitié d'une partie coupée, les mesures de montée repartent du début de la boucle ou du passage.
6. détail, `PartSheet.kt:241 et 402` : sur une pièce qui garde un son au niveau 1, le bouton propose « Énergie 2 sur tout ».
7. détail, `PartSheet.kt:197-199` : sur une partie à cheval sur la mesure 256, un second fondu répond « les 16 courbes sont prises ».
8. détail, `i18n/{it,pl,tr,ar}/c18t_25.json` : deux mots pour « fondu » dans un même fichier ; sens approximatif en turc et en polonais. Variables bonnes dans les 14 langues.

Vérifié sans défaut : annulation en une étape, changement de mesure, points et sauts des courbes, fusion de `PadLiveScreen.kt`, confidentialité, liste des fichiers.

Rapport du lot : fidèle au code et aux constats. Une précision : `I18n.kt`, cité dans sa ligne « fichiers: », n'est pas touché par les commits du lot ; le changement vient de la déclaration des zones de texte (`9a6e447f`).

Non vérifié par le relecteur, qui n'a rien lancé : les résultats de tests du rapport, le caractère « hérité » des rouges restants et les captures.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
