# Lot REMIX-R (branche eq/l33-remix2, base 57488d98)

## LP-01 : bloqué (fichiers hors liste)
« Quand j'envoie un 2e bout au Live depuis Découper, il arrive dans la case B annoncée de sa colonne, avec son propre nom. »
- Rejeu (test non commité, hors liste) : le 2e bout est bien écrit à la scène 1, mais `LiveRemixCells.place`
  n'agrandit pas les scènes du projet jusqu'à elle (le `grownTo` de `LiveCells.kt` est privé) : `cellHasContent`
  répond faux, la grille montre « vide » et `launchPad` refuse la case.
- Le nom : `StemBoardRouter.route` passe `StemRouting.stemFrench(sel.stem)` comme nom, les deux bouts s'appellent « Voix ».
- Correction proposée : `LiveRemixCells.place` fait grandir les scènes jusqu'à `scene` ; `StemBoardRouter` donne à chaque
  bout son propre nom (« Voix 2 », ou le nom du bout). Fichiers : `LiveRemixCells.kt`, `StemBoardRouter.kt` (hors liste).
  `CutScreen.kt` et `LiveScreen.kt` n'ont rien à changer.

## CMA-17 : tenté (rouge aa538bbb, vert fed68657)
« Sur Remix, la page utilise tout l'écran, sans fenêtre de 4 lignes à faire défiler. »
- Sur une page courte (moins de 300 dp × taille du texte), la rangée du pouce de F53-C (« Choisir une chanson »,
  « Découper ce que je veux ») défile avec la page, à sa fin ; sur une page normale elle reste fixée en bas.
- Test : `RemixFullPageTest` (pt-BR, 200 %, page de 400 dp : la page défile dans toute sa hauteur, les deux boutons
  atteignables). Capture regardée (non commitée) : fin de page, boutons entiers.

## CMA-19 : tenté (rouge 06f591de)
« Quand je sépare une chanson de 40 s, j'attends quelques minutes avec une seule barre et le temps restant. »
- Une seule barre, qui ne recule jamais : lecture 0-5 %, modèle 5-95 %, tempo et tonalité au-delà (`SeparationBar`).
  Avant, il y avait trois barres à la suite, dont deux sans fin.
- Le temps restant suit la part du modèle : « encore quelques minutes », puis « encore environ N min » ou
  « encore moins d'une minute » (temps écoulé depuis le départ du modèle, `Separating.startedAt`).
- Trois textes nouveaux dans `f53.json`, pour les 14 langues. Moteur de séparation inchangé.
- Test : `RemixOneBarTest`.

## DIALOG-134 : bloqué (fichiers hors liste)
« Quand l'avertissement « la fin sera coupée » s'affiche, je le ferme du pouce. »
- La fenêtre du siège (« La canción pasa 0:38 del final… », avec « Alargar el tema ») n'est pas `SongImportSheet`. C'est
  `NoticeDialog` (`ui/AppRoot.kt`), ouverte par `RhythmViewModel.sayRemixPastEnd` après « Mettre dans mon projet ».
- Son « Compris » est hors du pouce. `SongImportSheet` dit déjà la même chose avant l'import (note F53) et ne peut ni
  déplacer ni retirer cette fenêtre.
- Correction proposée, au choix :
  - poser les boutons de `NoticeDialog` sous le pouce (AppRoot.kt) ;
  - ou ne pas rouvrir l'avis après un import où la feuille l'a déjà dit (RhythmViewModel.kt).
