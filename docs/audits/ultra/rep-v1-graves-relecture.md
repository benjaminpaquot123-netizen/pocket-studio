# Relecture neuve du lot REP-V1-GRAVES

relu : 6412a8fdc46496caa0a1c433dc3852c491167fe9

Relecteur neuf (sous-agent, lecture seule, aucun test lancé par lui). Il a reçu les phrases d'acceptation et la liste des fichiers. Ses trouvailles sont recopiées ici par l'équipe, sans changer leur gravité ni le verdict.

## Vérifié

- Seuls des fichiers permis sont touchés, aucun texte neuf, aucun test sauté ; l'ancien test LP-16 est remplacé et cité.
- V1-002 : le refus lit l'état du moment ; si la vidéo finit ou échoue pendant un geste, la fermeture redevient possible ; la fermeture programmée reste intacte. La correction de `Windows.kt` est sans effet de bord vu sur les autres panneaux.
- V1-001 : une brique sans passage affiche « prêt » et un toucher lance la chanson entière, affichage et moteur d'accord. Une ligne sans brique reste « vide » et ouvre le menu.
- Format des projets inchangé ; « Toute la chanson ici » est une seule modification, donc un seul ↶.
- Aucune affirmation fausse trouvée dans le rapport.

## Trouvailles

1. **Grave, ouvert, antérieur au lot, « bloqué » au rapport** : `LiveRemixCells.kt` (`clear`, `withoutBrickFor`) puis `Scenes.kt` (`syncScenes`). Projet à une brique A avec une chanson ; un passage mis dans la ligne B, encore sans brique ; appui long, « Toute la chanson ici » : la brique est retirée, la case affiche « vide » et ne joue pas. V1-003 n'est pas tenue dans ce cas, qui est un chemin courant. Rien n'est perdu, ↶ rend le passage. Le blocage est exact : la réparation contredit la dernière assertion de `LiveRemixCellTest#aSecondPieceSentToTheLiveIsInBrickBWithItsOwnName`, fichier non permis. Suite : un lot qui ouvre `LiveRemixCellTest.kt`.
2. Mineur, créé par le lot, lu dans la bibliothèque et pas constaté : `VideoSheet.kt:118`, retour par geste (Android 14 et plus) pendant la création. Le panneau pourrait rester légèrement rétréci jusqu'au geste suivant ; « Annuler » reste visible et répond. Le test du retour ne joue pas la progression du geste. À regarder sur téléphone.
3. Mineur, antérieur : si la création démarre pendant l'animation de fermeture (une fraction de seconde), le panneau peut encore se retrouver caché sans être fermé.
4. Mineur, déclaré au rapport : `RecetteReprise.kt:41` demande encore de constater que les cases vides restent « vide » ; à corriger avant la prochaine BenStudio Test. Commentaires périmés dans `LiveScreen.kt` (431, 1279).
5. Mineur : `RepV1RemixCellTest#aCellEmptiedOnPurposeStaysEmpty` porte sur la batterie, c'est une garde et non une preuve ; aucun test neuf ne couvre le cas du point 1.

## Pas pu vérifier

Les résultats de tests annoncés, le rendu à l'écran, le téléphone, et le corps de chaque fermeture de panneau (dont `KnobHint`).

Verdict : 0 bloquant, 1 grave
