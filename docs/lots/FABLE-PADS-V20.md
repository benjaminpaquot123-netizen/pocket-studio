# FABLE-PADS-V20 : les pads, une bonne fois, et des tests fiables

Constat : BenStudio Test v19, « Tout tester », téléphone neuf (première installation), son passé par la
voiture. Le robot reste 4 minutes sur les pads, recommence 4 minutes de pads après la relance ; aucun autre
test vu.

## 1 et 3. Pourquoi 4 minutes sur les pads (cause exacte)

1. Sur une première installation, le premier contrôle qui ouvre le Pad Live (LOT-AIDE-2) fait de « Live » le
   projet ouvert, et le premier morceau, jamais touché, part à la corbeille : il ne reste plus aucun morceau.
2. Ce contrôle ouvrait le « ? » du Pad Live. Son aide est une boîte dans sa propre fenêtre : le « retour » du
   robot (les gestionnaires de l'activité) ne la ferme pas, il ferme le Pad Live dessous. On arrive à l'accueil.
3. À l'accueil, « Continuer » rouvre le dernier projet : « Live », donc le Pad Live (voulu dans l'appli). Le
   robot, lui, attendait le studio (`auStudioPro`, 30 s), à trois endroits : la fin de la recette, la remise
   d'avant le test suivant, puis le test lui-même. Le studio ne pouvait pas venir.
4. Cela se répète sur les tests 3 à 7 : environ 4 minutes, toutes « sur les pads ». Aucun bug de l'appli :
   le robot ne savait pas sortir de là.

Correction (robot seulement, rien dans l'appli) :
- `EssaiEclair.auStudioPro` : Pad Live fermé par sa flèche ; si le projet ouvert est celui du Pad Live, le robot
  ouvre un morceau depuis « Mes projets » (le dernier vu, sinon le premier, sinon il en crée un comme
  « Nouveau ») et le note dans le carnet. Nouveaux accès `Appli.projetLive/projetId/chansons/creerChanson`.
- Le « ? » du Pad Live est vu, plus ouvert (le robot ne sait pas fermer cette fenêtre).
- Toutes les recettes Pad Live (v19, tour 10 : `mo11`, `curieux_padlive_retour`, `confirme_padlive_defi`)
  attendent le titre 30 s, vérifient, referment, et vérifient que le Pad Live est parti.
- Remise d'avant test : 60 s au plus (150 s avant). Un test qui dépasse son temps est coupé par le chien de
  garde de l'étape, noté, et le suivant part du studio.

## 2. Jamais deux fois la même partie de suite

Cause : après une relance, `Carnet.remaining` rendait d'abord les tests ratés par le robot ou coupés, donc les
mêmes pads ; et deux contrôles Pad Live se suivaient (AIDE-2 puis L22).
Correction : les tests jamais commencés d'abord, ceux à rejouer ensuite, la clôture en dernier ; L22 déplacé :
les premiers contrôles changent d'écran à chaque fois.

## 4. Son par la voiture ou un casque

`SortieSon` lit où part la musique (Android 13 et plus : la sortie réelle ; avant : ce qui est branché).
Bluetooth, Android Auto, USB, HDMI : « pas mesurable ici : le son passe par la voiture (sortie : …) » ;
casque : « … par un casque ». L'aller-retour (latence, les deux étapes) et toutes les étapes du micro passent
en gris avec cette raison, sans mesure, jamais rouge.

## 5. Haut de rapport.md

« ## En bref », cinq lignes sous le titre de « Tout tester » : tests prévus et joués, verts (orange = à
surveiller), vrais bugs de l'appli (nommés, 8 au plus), mis de côté (robot, voiture ou casque, non
concluant), quoi faire ensuite.

## 6. Test instable « autre projet sous le pli » : tenté, cause non prouvée

Non reproduit ici : 0 rouge sur 150 passages dans une même JVM sous trois boucles de charge, 0 sur 20 et sur
une vingtaine de JVM neuves avant cela (téléphone et tablette). C'est plus que les 30 demandés, mais sans
rouge local la vraie cause n'est pas prouvée, donc aucun code changé et aucune attente allongée.
Ce qu'on sait (CI 993, 1014, 1026, 1029 ; eq/fix-p4d, eq/fix-cv19b) : le modèle a les 2 projets 12 ms avant
que « Mes projets » se compose avec 1, et rien ne se recompose jusqu'au premier toucher. Pistes, non prouvées :
un état lu avant son écriture et jamais relu (le collecteur du flux repris sur un fil d'entrée-sortie pendant
la trame du fil principal) ; une trame demandée pendant que l'horloge de Compose de la règle de test est en
pause ; un envoi `Main.immediate` jamais vidé. Suite proposée : dans la CI seulement, faire écrire par le test
(à l'échec) l'état du flux, le nombre de recompositions de la liste et les trames en attente, puis décider.

## 7. Version

`versionCode = 20`, titre « BenStudio Test v20 ». Le rapport prend la version de l'APK.
Reste hors de mes fichiers : `app/src/main/assets/changelog.txt` commence encore par « BenStudio Test v19 »
(et `V19BenTestTest.versionAndChangelog` le vérifie) : au chef de l'écrire.

## Tests

- `FablePadsV20Test` (faux téléphone : première installation, Pad Live qui prend la place du morceau, relance) :
  rouge avant, vert après ; `PassageTest`, `V17BenTestTest`, `V18BenTestTest` mis à jour (ordre de reprise).
- `SortieSonTest`, `EcouteMicroTest.inTheCarEveryMicrophoneStepIsGreyAndSaysWhy`,
  `ToutTesterTest.inTheCarTheRoundTripIsNotMeasuredAndNeverRed` : rouge avant, vert après.
- `RapportEnBrefTest` : rouge avant, vert après.
- `MenusV19Test`, `V19BenTestTest` : v20.
- Non joué sur appareil (pas d'émulateur possible ici : pas de KVM).

## Relecture neuve

Un sous-agent qui n'a pas écrit le code a relu tout le lot. Ni plantage, ni boucle, ni mauvais fil. Trois points,
corrigés (rouge puis vert) :
- le test d'ouverture, coupé ou raté par le robot, passait derrière tous les autres à la relance : il reste premier ;
- « En bref » s'affichait aussi sur les rapports du micro, des scénarios et des guides : seulement « Tout tester » ;
  et il ne promet plus de rejouer un raté du robot déjà rejoué une fois ;
- avant Android 13, un Bluetooth appairé mais muet mettait les mesures en gris : le haut-parleur est mesuré.

Reste noté, sans gravité : le pire chemin de la remise (ouvrir un morceau depuis « Mes projets ») peut dépasser
ses 60 s ; la remise est alors notée et le test suivant part quand même.
Suite complète du robot : 311 tests verts avant ces trois corrections, classes touchées vertes après.
