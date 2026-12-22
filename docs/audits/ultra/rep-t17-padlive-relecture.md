# REP-T17-PADLIVE : relecture neuve, dernier passage

relu : 8d7989577927bca582d557f3b8b839fcbdefb5ca

Ce passage : tout ce qui a changé depuis `2d73565c`, hors fusion `d8b24424`. Relu par lecture du code seule : aucun test ni Gradle lancé, rien regardé sur l'écran. Les résultats de tests du rapport sont repris, non rejoués.
Chemins courts : `padlive/` = `app/src/main/java/com/pocketstudio/app/padlive/`, `T/` = `app/src/test/java/com/pocketstudio/app/padlive/`.

## Passages précédents, en bref
Passages : `3a1e7168`, `3ff4bc33`, `71468d38`, puis `06ea3a94` (non commité).
- Grave (T17-28), « Partager » disparu après un pack : **corrigé** dans le code (`8a1ac97a`), test `theOldPerfKeepsItsShareUnderMore`.
- Gênes (T17-28), nouvelle perf prise pour l'ancienne, « Annuler » du pack qui défait la perf : réglées, test `aNewPerfEndsThePacksUndo`.
- Détails inchangés, le premier et le dernier dits dans le rapport : prise renommée non citée (T17-46) ; perf ancienne couverte par un pack, seul « Partager » revient ; la ligne de la nouvelle perf prend la place de « Annuler » ; boutons du défi testés dans un seul cas.
- La ligne des deux prises clignotait pendant que « Plus » se replie : réglé par `629b149c`. Le choix se fait sur la place finale, « Plus » replié ; vérifié dans le code.
- `06ea3a94`, « Filtre » tenu bougeait les pads par sa barre : réglé par `9c6d5e2d` pour la barre, qui ne prend plus de place ; vérifié dans le code. Reste le constat 1 ci-dessous.
- `06ea3a94`, le test des mots ne regardait pas si la ligne était affichée : réglé par `c655a464` (`isPlaced`), vérifié.

## Constats neufs
1. **Gêne**, `padlive/PadLiveScreen.kt:986` et `:1106-1107`. Au-delà de 150 % de texte, « Filtre » tenu peut encore bouger les pads, cette fois par ses mots. Au repos, « grave ↔ aigu » est rapetissé pour tenir ; tenu, « 42 % » s'écrit en grand. Le bouton grandit dès que « en sortie » et « Roulement » sont rapetissés aussi. Calcul avec la police de l'appli, en français à 360 dp de large : à partir de 150 % environ, et près de 8 dp à 200 %. Calculé, pas mesuré à l'écran. Ce changement de mots est d'avant ce lot. Le test s'arrête à 150 %, en français ; le rapport ne dit pas cette limite.
2. **Détail**, `padlive/PadLiveScreen.kt:1109-1117`. À partir de 120 % de texte environ, la barre, dessinée dans la marge du bas, touche le cadre orange de 2 dp, qui en couvre environ 1 dp sur 3. Elle reste lisible et n'est pas coupée par l'arrondi. Le rapport dit n'avoir regardé le bouton tenu qu'en taille normale.
3. **Détail**, `T/RepT17PadliveStillPadsTest.kt:123-145`. Le repli de « Plus » n'est testé qu'à 360 × 780 en 130 %, où la ligne ne s'affiche jamais. Un téléphone où elle revient n'est pas testé ; à la lecture, les pads y grandissent bien.

## Vérifié et trouvé bon
- Acceptation : `Lot6PadKeptBandTest` n'a pas été touché. La ligne n'est placée que si une note ne coûte pas plus aux pads avec elle que sans elle ; le choix ne dépend pas de la note, donc rien ne saute à son arrivée. `noteCost` suit bien les tailles de `PadsGrid`.
- Limite dite et juste : sur un écran court, une note prend encore sa place aux pads, comme avant ce lot. La phrase d'acceptation n'y est donc pas tenue, avec ou sans la ligne.
- `RepT17PadliveStillPadsTest` compare les 16 pads à l'identique et vérifie que « Perf gardée » est là ; 20 tailles, puis 3 tailles dans les 14 langues, comme le rapport le dit. Le test du filtre fait bien 168 tailles, mais demande seulement que la barre soit vue au moins une fois.
- `HeldEffect` : la barre garde la largeur du bouton et ne recouvre pas les mots. « Montée » en profite aussi. Dans `PartyMode.kt`, aucun bouton n'a de barre : rien n'y change.
- Téléphone couché et défi ouvert : même place qu'avant pour la ligne et la rangée du bas.
- Fichiers : seuls ceux de la fiche, les tests `RepT17Padlive*` et les documents du lot ont changé, hors fusion.
- Rapport et décision : conformes au code, avec le prix (la ligne absente sur plusieurs téléphones courants, T17-55 seulement en partie tenu), sauf la limite du constat 1.

Verdict : 0 bloquant, 0 grave
