# Lot T11-TUTO (tour 11) : rapport du correcteur

Branche `eq/lot-t11-tuto`, base 37984f4fd. Chaque défaut : commit « rouge » (test ciblé qui échoue), puis « vert ».
Statut « tenté » : rien n'est « corrigé » avant le constat d'un testeur neuf.

| Défaut | Phrase d'acceptation | Rouge | Vert | Statut |
|---|---|---|---|---|
| B1 | Quand toutes les notes pointillées sont posées, l'étape est validée. | 56ba8312 | 8f4c700f | tenté |
| B2 | Toucher une étape non faite m'emmène sur sa piste, sa partie et sa mesure (Partager se ferme). | be158905 | ccecb791 | tenté |
| G1 | Les accords à toucher restent visibles au-dessus de la carte du tuto. | 979d203d | d43e9fe0 | tenté |
| G2 (a) | La grille et les boutons ne bougent pas pendant que je touche (bandeau du piano roll). | 6a7a69f4 | 09346250 | tenté |
| G2 (b) | Idem (le panneau ne se rouvre plus à chaque étape après « Je le fais »). | ab92d769 | 12432b1c | retiré (voir plus bas) |
| G7 | En arrivant sur l'étape, je vois au moins une rangée de la grille. | f75845b5 | 974317a8 | retiré (voir plus bas) |
| Montre-moi (remplissage) | Montre-moi allume autant de cases que l'étape en demande. | e63853d5 | d9485ae0 | tenté |
| Montre-moi « Réussi » | Pendant la démo, rien ne dit « Réussi ». | 6614b766 | e26bcd81 | tenté |
| Compteur d'étapes | Le compteur dit sur quelle moitié d'une étape en deux temps on est. | 95b0b018 | 8e43a4fb | tenté |
| P055 | Après « Plus tard », l'étape prête ne dit plus que le kit du style est chargé. | 96b00927 | c158faa1 | tenté (en partie) |

## Limites et hors liste

- B2 : l'étape choisie amène l'écran sur sa piste et sa note pointillée suivante (Partager se ferme) ; « sa partie »
  n'est pas choisie à part : c'est la partie où se trouve la note.
- Montre-moi : en disco, les mots disent 4 cases alors que l'étape fait un roulement ; c'est dans `J/disco.json`, hors de la liste : à un prochain lot.
- P055 : la puce « Perso » elle-même est dans `A/rhythm/KitAndPadSheets.kt`, hors de la liste ; seul le texte du tuto est corrigé.
- G2 : le défilement de la page autour du piano roll est dans `A/synth/SynthScreen.kt`, interdit ; seuls le bandeau et
  le panneau sont traités.
- G2 (b) et G7 retirés : la suite *Tuto* complète a montré 82 rouges neufs (base 37984f4fd : 0). G2 (b) (le pli gardé
  d'une étape à l'autre) cassait le parcours où chaque étape s'ouvre pour être lue (TutoTest, TutoBigFontTest,
  Tour9…) ; G7 (« Y aller » ôté du panneau serré) ôtait « Je le fais » que ces parcours touchent. Les deux demandent
  de trancher le comportement voulu (pli tenu ou non, bouton gardé ou non) : à un prochain lot, avec ces tests.
  Cause de G7 trouvée : après « Chapitres », le panneau restait « déplié à la demande » (`cellLetOpen`).
- Tests adaptés : `TutoJourneyTest` (au-dessus du piano roll, le panneau arrive serré comme au-dessus des cases, G1 :
  le parcours le déplie avant de lire), `TutoLot4ControllerTest` (B2 : choisir une étape montre d'abord sa place).
- Relecture neuve, notés sans correction : (1) les notes « en trop » (B1) se comptent sur toute la piste, pas partie par
  partie comme la validation ; (3) le compteur « 1/2 » peut passer à « 2/2 » si un bouton « Copier » apparaît en cours
  d'étape. Mineurs, à un prochain lot.
- G1 : le panneau au-dessus du piano roll garde la place des rangées plus celle de la ligne et du champ de mesure
  (130 dp), et se serre en une rangée ; testé à 360 dp, 130 %, pt-BR, comme le siège Bd.

## Vérifications de fin

Sur 61ba0dd3 :
- `./gradlew :app:testDebugUnitTest --tests '*Tuto*'` (et `*T11*`) : 932 tests, 0 rouge.
- `scripts/bench/selftest.sh` : vert (382 verts, 0 rouge, 0 en quarantaine, 166 sautés).
- `scripts/bench/tuto-sweep.sh` : 0 ligne de validation (0 chapitre bloqué), 14 graves contre 16 sur la base 37984f4fd,
  aucun grave neuf (tous « grille cachée » en techno, déjà présents : G7, retiré ici).
- Relecture neuve faite (points 1 et 3 notés plus haut).
