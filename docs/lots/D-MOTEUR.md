# Lot D (moteur) : compte rendu (2026-12-08, branche eq/lot-d-moteur)

## Périmètre
La fiche a été réécrite par le chef en cours de lot (décision de Benjamin) : D1 (latence) et D2 (trous audio) sont retirés du lot, seul D3 reste.
Le travail D1/D2 déjà commencé est annulé par un commit de retour arrière (ad0078e0, qui annule 922a7d61), sans amend ni force-push.

## D3 : la fiche de partie dit « Fait »
- Phrase d'acceptation : après Variation, Remplissage ou Break, la fiche affiche « Fait » au moins 2 s.
- Rouge : d36c96c5 ; vert : aeaf19d8 (`app/src/main/java/com/pocketstudio/app/session/PartSheet.kt`).
- Cause : la fiche se refermait, ou son « Fait » s'effaçait, dès que le changement de taille de la partie la recomposait. Désormais « Fait » est gardé avec la partie suivante qui le porte, et la fiche reste ouverte après son propre changement.
- Test : `app/src/test/java/com/pocketstudio/app/session/LotDPartSheetSaysDoneTest.kt` (variation, remplissage, break).

## À savoir (hors liste, non touché)
- `SessionScreen.kt` : sur une rangée repliée (`SectionRow`, deux parties d'une même scène), la fiche se perd encore après Remplissage ou Break. C'est un autre chemin, hors des fichiers du lot.
- `ScenariosV15.kt:41` : la recette CS-5 attend l'ancien comportement (lot C2).

## Relecture neuve (sous-agent, diff d36c96c5..aeaf19d8)
- Rien de grave.
- Corrigé : un ancien « Fait » revenait quand on déplaçait la partie puis la remettait à sa place. Rouge : test `doneIsNotSaidAgainAfterAMoveAwayAndBack` ; vert : `PartSheet.kt` oublie la phrase quand la partie change de place.
- Laissé tel quel :
  - les autres choix qui ajoutent une partie (Ajouter une fin, Couplet) gardent eux aussi la fiche ouverte avec « Fait ». C'est le même besoin, et aucun test ancien n'attendait la fermeture ;
  - « Fait » reste affiché jusqu'au geste suivant : il n'y a pas de minuterie, ce qui respecte « au moins 2 s » ;
  - le test Variation passait déjà avant la correction (il garde contre une régression) ; les tests Remplissage et Break, eux, prouvent la correction.
