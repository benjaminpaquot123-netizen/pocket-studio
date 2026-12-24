# Relecture neuve : lot C18T-17

relu : 111f4c1cfb253c26a30cd38bfbaead7a07e2fbe3

## Relecture à la porte du paquet 50

- Fusion : le second parent est bien la tête de l'intégration (78bd264476), rien n'est ajouté après. Refaite à blanc : seuls des fichiers de textes étaient en conflit ; aucune clé perdue, aucun texte vidé ; les 91 zones sont là une fois chacune dans les 14 langues.
- Code relu contre la tête actuelle : l'intégration n'a touché aucun fichier de l'écran Live que le lot modifie. Rien de défait, rien en double.
- Depuis l'ancienne relecture (3c05dfe72d), hors fusion : seul le fichier de relecture a changé. La liste des fichiers correspond exactement au diff.
- Aucune clé neuve ; les mots courts (« Remettre », « Verrou », « Régler ») existent dans les 14 langues.
- Changer de piste pendant un geste relâche l'ancienne piste sans toucher la nouvelle ; aucun travail ajouté au thread audio.
- Gêne : sur un petit téléphone ou couché, faire défiler en partant d'un bouton « Tenu » allume son effet ; verrou mis, il reste allumé jusqu'à un nouvel appui ou « Tout remettre » (écrit dans le rapport).
- Détail : le défilement de la page « Répéter » n'a pas de test.
- Détail : le titre « L'effet » reste coupé en allemand à 360 dp, hors des fichiers du lot.
- Aucun secret, aucun audio, aucun lien symbolique dans le diff. Aucun test joué par cette relecture : tout est jugé à la lecture.

## Relecture d'avant l'absorption
relu alors sur 3c05dfe72d49a1198e7c4c80cab007daae518c13

## Ce que j'ai lu
La fiche ; le code de `LiveFx.kt` et `LiveXy.kt` depuis `eq/paquet-47` ad557a3e0, puis le delta depuis 1af1dab4 ; les trois classes `C18t17LiveTest`, `C18t17CoupesTest`, `C18t17SensTest` ; le code appelé (`AcidXy`, `XyPad`, `FitText`, `LiveFxState`, l'en-tête du panneau dans `LiveScreen.kt`, `setSend` et `setInsertParam`) ; le rapport et les décisions du lot. Lecture seule : aucun test lancé. Le commit des zones de textes, d'un autre lot, n'est pas relu.

## Constat par défaut
1. C18-live-111 : tenu pour Filtre DJ, Acide, Espace, Son cassé et Wobble ; pas pour « Couleur » d'une piste, hors des fichiers permis (R4).
2. C18-live-127 : tenu, rangées de 48 dp au moins, défilement si la place manque, dernière rangée atteinte dans le test ; effet de bord R2.
3. C18-live-29 : tenu, la colonne est retournée et la clé du geste suit le sens d'écriture.
4. C18-langues-15 : tenu, `FitText` sur deux lignes rétrécit au lieu de couper.
5. C18-langues-06 : tenu, `FitText`, et le seuil « étroit » suit la taille du texte.
6. C18-live-112 : tenu, `key(column.channel)` retire l'ancien pavé ; le geste s'arrête et ne passe pas à l'autre piste.
7. C18-live-128 : tenu, le premier pas part du vrai repos (0,5 et 0,3).
8. V1-254 : tenu, les trois mots existent dans les 14 langues.
9. C18-live-35 : tenu, `reset` ne passe plus par le lâcher, donc ne verrouille plus.
10. C18-live-34 : tenu, une attente finie ne revient qu'avec un nouvel appui.
11. C18-live-30 : tenu, le bouton retiré se range sous sa propre piste, que le déverrouillage libère.

## Remarques
- R1, moyen, `LiveFx.kt` `HoldsPage` : réglée. La hauteur est calculée en pixels entiers, arrondie vers le bas, avec les mêmes écarts arrondis que la mise en page. Refait à la main pour huit densités de 1,5 à 4, de 0 à 230 dp : jamais de défilement tant que les boutons dépassent 48 dp. Le test balaie au pixel près les panneaux de 260 à 310 dp en densité 2,625, celle où l'arrondi gênait le plus souvent avec 2,75.
- R2, moyen, `ScrolledIfNeeded` avec `LatchButton` : reste, écrite dans le rapport et la décision. Sur petit téléphone, défiler en partant d'un bouton allume son effet ; verrou mis, il reste allumé jusqu'à un nouvel appui ou « Tout remettre ». La page d'une piste faisait déjà ainsi.
- R3, mineur, `TrackFx`, mode SPACE : réglée, le choix (envois à zéro) est écrit dans la décision.
- R4, mineur, `mixer/QuickFx.kt` `XyPad` : reste, hors des fichiers permis, dit dans le rapport.
- R5, mineur, `C18t17LiveTest.kt` : réglée pour « Tenu » (petit téléphone et couché). Le défilement de « Répéter » reste sans test.
- R6, mineur, titre « L'effet » dans `LiveScreen.kt` : reste, hors des fichiers permis ; le rapport le dit coupé en allemand à 360 dp.

## Rapport et décisions
Conformes au code lu : commits rouges et verts présents dans la branche, code de l'appli inchangé depuis 0e56977b, limites R2, R4 et R6 annoncées.

## Pas pu vérifier
- Les nombres de tests, le self-test, la garde et les captures : repris du rapport, rien n'a été rejoué ici.
- Le rouge du test d'arrondi avant sa correction : seul l'ordre des commits a été vu.
- Le comportement sur un vrai téléphone.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
