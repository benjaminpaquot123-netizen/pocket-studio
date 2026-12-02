# Lot T11-TUTO (tour 11) : rapport du correcteur

Branche `eq/lot-t11-tuto`, base 37984f4fd. Chaque défaut : commit « rouge » (test ciblé qui échoue), puis « vert ».
Statut « tenté » : rien n'est « corrigé » avant le constat d'un testeur neuf.

| Défaut | Phrase d'acceptation | Rouge | Vert | Statut |
|---|---|---|---|---|
| B1 | Quand toutes les notes pointillées sont posées, l'étape est validée. | 56ba8312 | 8f4c700f | tenté |
| B2 | Toucher une étape non faite m'emmène sur sa piste, sa partie et sa mesure (Partager se ferme). | be158905 | ccecb791 | tenté |
| G1 | Les accords à toucher restent visibles au-dessus de la carte du tuto. | 979d203d | d43e9fe0 | tenté |
| G2 (a) | La grille et les boutons ne bougent pas pendant que je touche (bandeau du piano roll). | 6a7a69f4 | 09346250 | tenté |
| G2 (b) | Idem (le panneau ne se rouvre plus à chaque étape après « Je le fais »). | ab92d769 | 12432b1c | tenté |
| G7 | En arrivant sur l'étape, je vois au moins une rangée de la grille. | f75845b5 | 974317a8 | tenté |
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
- G7 : cause : après « Chapitres », le panneau restait « déplié à la demande » (`cellLetOpen`) et couvrait la grille ;
  le retour par les chapitres le remet compact, et « Y aller » disparaît du panneau serré quand la grille est déjà là.
  Un échec « amenée … les chapitres n'est jamais venu » est apparu une fois puis est passé au rejeu (instable, à surveiller).
- G1 : le panneau au-dessus du piano roll garde la place des rangées plus celle de la ligne et du champ de mesure
  (130 dp), et se serre en une rangée ; testé à 360 dp, 130 %, pt-BR, comme le siège Bd.

## Vérifications de fin

Voir le message « fini » au chef (tests *Tuto*, self-test, balayage du robot, relecture neuve).
